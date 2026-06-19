package com.campusxchange.api.controller;

import com.campusxchange.api.dto.listing.ListingDetailDto;
import com.campusxchange.api.dto.listing.ListingImageDto;
import com.campusxchange.api.dto.listing.ListingSummaryDto;
import com.campusxchange.api.dto.listing.ListingUpsertRequest;
import com.campusxchange.api.model.Category;
import com.campusxchange.api.model.Listing;
import com.campusxchange.api.model.ListingImage;
import com.campusxchange.api.model.User;
import com.campusxchange.api.repository.CategoryRepository;
import com.campusxchange.api.repository.ListingImageRepository;
import com.campusxchange.api.repository.ListingRepository;
import com.campusxchange.api.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class ListingController {

    private static final Set<String> VALID_TYPES = Set.of("ITEM", "SERVICE", "SKILL");
    private static final Set<String> VALID_STATUSES = Set.of("AVAILABLE", "PENDING_TRADE", "TRADED", "REMOVED");

    private final ListingRepository listingRepository;
    private final ListingImageRepository listingImageRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ListingController(ListingRepository listingRepository,
                             ListingImageRepository listingImageRepository,
                             CategoryRepository categoryRepository,
                             UserRepository userRepository) {
        this.listingRepository = listingRepository;
        this.listingImageRepository = listingImageRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/listings")
    public Page<ListingSummaryDto> getListings(
            @RequestParam(name = "type", required = false) String type,
            @RequestParam(name = "categoryId", required = false) Long categoryId,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "sort", defaultValue = "createdAt,desc") String sort
    ) {
        Pageable pageable = buildPageable(page, size, sort);
        Specification<Listing> spec = buildListingSpecification(type, categoryId, status, keyword, true);
        Page<Listing> result = listingRepository.findAll(spec, pageable);
        return result.map(ListingSummaryDto::from);
    }

    @GetMapping("/listings/mine")
    public Page<ListingSummaryDto> getMyListings(
            Authentication authentication,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "sort", defaultValue = "createdAt,desc") String sort
    ) {
        User currentUser = getCurrentUser(authentication);
        Pageable pageable = buildPageable(page, size, sort);
        Page<Listing> listings = listingRepository.findByOwnerUserIdAndStatusNot(currentUser.getUserId(), "REMOVED", pageable);
        return listings.map(ListingSummaryDto::from);
    }

    @GetMapping("/listings/{id}")
    public ListingDetailDto getListingById(@PathVariable Long id, Authentication authentication) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));

        if ("REMOVED".equalsIgnoreCase(listing.getStatus()) && !canManageListing(listing, authentication)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found");
        }

        List<ListingImageDto> images = listingImageRepository.findByListingIdOrderBySortOrderAscIdAsc(id).stream()
                .map(img -> ListingImageDto.from(img, id))
                .toList();
        return ListingDetailDto.from(listing, images);
    }

    @PostMapping(value = "/listings", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ListingDetailDto createListing(
            @Valid @RequestPart("listing") ListingUpsertRequest request,
            @RequestPart(name = "images", required = false) List<MultipartFile> images,
            Authentication authentication
    ) {
        User currentUser = getCurrentUser(authentication);
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found"));

        String normalizedType = normalizeType(request.getType());
        String normalizedStatus = request.getStatus() == null ? "AVAILABLE" : normalizeStatus(request.getStatus());
        validateImageCount(images);

        Listing listing = new Listing();
        listing.setOwner(currentUser);
        listing.setTitle(request.getTitle().trim());
        listing.setDescription(request.getDescription());
        listing.setType(normalizedType);
        listing.setCategory(category);
        listing.setCondition(request.getCondition());
        listing.setEstimatedValueTag(request.getEstimatedValueTag());
        listing.setDesiredExchange(request.getDesiredExchange());
        listing.setStatus(normalizedStatus);

        Listing saved = listingRepository.save(listing);
        saveImages(saved, images);
        return buildDetail(saved);
    }

        @PutMapping("/listings/{id}")
    public ListingDetailDto updateListing(
            @PathVariable Long id,
            @Valid @RequestBody ListingUpsertRequest request,
            Authentication authentication
    ) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));

        if (!canManageListing(listing, authentication)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner or admin can update this listing");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found"));

        listing.setTitle(request.getTitle().trim());
        listing.setDescription(request.getDescription());
        listing.setType(normalizeType(request.getType()));
        listing.setCategory(category);
        listing.setCondition(request.getCondition());
        listing.setEstimatedValueTag(request.getEstimatedValueTag());
        listing.setDesiredExchange(request.getDesiredExchange());
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            listing.setStatus(normalizeStatus(request.getStatus()));
        }

        Listing saved = listingRepository.save(listing);
        return buildDetail(saved);
    }

    @DeleteMapping("/listings/{id}")
    public ResponseEntity<Void> softDeleteListing(@PathVariable Long id, Authentication authentication) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));

        if (!canManageListing(listing, authentication)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner or admin can delete this listing");
        }

        listing.setStatus("REMOVED");
        listingRepository.save(listing);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/listings/{id}/images/{imageId}")
    public ResponseEntity<byte[]> getListingImage(@PathVariable Long id,
                                                  @PathVariable Long imageId,
                                                  Authentication authentication) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));

        if ("REMOVED".equalsIgnoreCase(listing.getStatus()) && !canManageListing(listing, authentication)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
        }

        ListingImage image = listingImageRepository.findByIdAndListingId(imageId, id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found"));

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (image.getImageType() != null && !image.getImageType().isBlank()) {
            try {
                mediaType = MediaType.parseMediaType(image.getImageType());
            } catch (Exception ignored) {
                mediaType = MediaType.APPLICATION_OCTET_STREAM;
            }
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + sanitizeFileName(image.getImageName()) + "\"")
                .body(image.getImageData());
    }

    @GetMapping("/categories")
    public List<Category> getCategories() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
    }

    private ListingDetailDto buildDetail(Listing listing) {
        List<ListingImageDto> images = listingImageRepository.findByListingIdOrderBySortOrderAscIdAsc(listing.getId()).stream()
                .map(img -> ListingImageDto.from(img, listing.getId()))
                .toList();
        return ListingDetailDto.from(listing, images);
    }

    private void saveImages(Listing listing, List<MultipartFile> images) {
        if (images == null || images.isEmpty()) {
            return;
        }

        int sortOrder = 0;
        for (MultipartFile file : images) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            if (file.getContentType() == null || !file.getContentType().toLowerCase(Locale.ROOT).startsWith("image/")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only image files are allowed");
            }

            try {
                ListingImage image = new ListingImage();
                image.setListing(listing);
                image.setImageData(file.getBytes());
                image.setImageType(file.getContentType());
                image.setImageName(file.getOriginalFilename());
                image.setSortOrder(sortOrder++);
                listingImageRepository.save(image);
            } catch (IOException ex) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read uploaded image");
            }
        }
    }

    private void validateImageCount(List<MultipartFile> images) {
        if (images == null) {
            return;
        }
        long actualFiles = images.stream().filter(Objects::nonNull).filter(f -> !f.isEmpty()).count();
        if (actualFiles > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A listing can have at most 5 images");
        }
    }

    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized"));
    }

    private boolean canManageListing(Listing listing, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return false;
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));

        if (isAdmin) {
            return true;
        }

        return listing.getOwner() != null
                && listing.getOwner().getEmail() != null
                && listing.getOwner().getEmail().equalsIgnoreCase(authentication.getName());
    }

    private String normalizeType(String rawType) {
        String normalized = rawType == null ? "" : rawType.trim().toUpperCase(Locale.ROOT);
        if (!VALID_TYPES.contains(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid listing type");
        }
        return normalized;
    }

    private String normalizeStatus(String rawStatus) {
        String normalized = rawStatus == null ? "" : rawStatus.trim().toUpperCase(Locale.ROOT);
        if (!VALID_STATUSES.contains(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid listing status");
        }
        return normalized;
    }

    private Pageable buildPageable(int page, int size, String sort) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);

        String[] sortTokens = sort.split(",");
        String sortField = sortTokens[0].trim();
        Sort.Direction direction = sortTokens.length > 1 && "asc".equalsIgnoreCase(sortTokens[1].trim())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        return PageRequest.of(safePage, safeSize, Sort.by(direction, sortField));
    }

    private Specification<Listing> buildListingSpecification(String type,
                                                             Long categoryId,
                                                             String status,
                                                             String keyword,
                                                             boolean hideRemovedByDefault) {
        return (root, query, cb) -> {
            query.distinct(true);
            var predicates = cb.conjunction();

            if (type != null && !type.isBlank()) {
                predicates = cb.and(predicates, cb.equal(cb.upper(root.get("type")), type.trim().toUpperCase(Locale.ROOT)));
            }

            if (categoryId != null) {
                predicates = cb.and(predicates, cb.equal(root.get("category").get("id"), categoryId));
            }

            if (status != null && !status.isBlank()) {
                predicates = cb.and(predicates, cb.equal(cb.upper(root.get("status")), status.trim().toUpperCase(Locale.ROOT)));
            } else if (hideRemovedByDefault) {
                predicates = cb.and(predicates, cb.notEqual(cb.upper(root.get("status")), "REMOVED"));
            }

            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
                predicates = cb.and(predicates,
                        cb.or(
                                cb.like(cb.lower(root.get("title")), like),
                                cb.like(cb.lower(root.get("description")), like),
                                cb.like(cb.lower(root.get("desiredExchange")), like)
                        )
                );
            }

            return predicates;
        };
    }

    private String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "listing-image";
        }
        return fileName.replace("\"", "").replace("\n", "").replace("\r", "");
    }
}
