package com.campusxchange.api.repository;

import com.campusxchange.api.model.ListingImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ListingImageRepository extends JpaRepository<ListingImage, Long> {
	List<ListingImage> findByListingIdOrderBySortOrderAscIdAsc(Long listingId);

	Optional<ListingImage> findByIdAndListingId(Long imageId, Long listingId);
}
