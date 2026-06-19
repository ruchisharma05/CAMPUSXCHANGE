package com.campusxchange.api.controller;

import com.campusxchange.api.dto.review.CreateReviewRequest;
import com.campusxchange.api.dto.review.PendingReviewDto;
import com.campusxchange.api.dto.review.ReviewDto;
import com.campusxchange.api.model.Review;
import com.campusxchange.api.model.TradeOffer;
import com.campusxchange.api.model.User;
import com.campusxchange.api.repository.ReviewRepository;
import com.campusxchange.api.repository.TradeOfferRepository;
import com.campusxchange.api.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final TradeOfferRepository tradeOfferRepository;
    private final UserRepository userRepository;

    public ReviewController(ReviewRepository reviewRepository,
                            TradeOfferRepository tradeOfferRepository,
                            UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.tradeOfferRepository = tradeOfferRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ReviewDto createReview(@Valid @RequestBody CreateReviewRequest request, Authentication authentication) {
        User reviewer = getCurrentUser(authentication);

        TradeOffer tradeOffer = tradeOfferRepository.findById(request.getTradeOfferId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trade offer not found"));

        if (!"COMPLETED".equalsIgnoreCase(tradeOffer.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reviews are allowed only for completed trades");
        }

        if (!isParticipant(tradeOffer, reviewer.getUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not part of this trade");
        }

        Optional<Review> existing = reviewRepository.findByTradeOfferIdAndReviewerUserId(tradeOffer.getId(), reviewer.getUserId());
        if (existing.isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already reviewed this trade");
        }

        User reviewee = resolveCounterparty(tradeOffer, reviewer);

        Review review = new Review();
        review.setTradeOffer(tradeOffer);
        review.setReviewer(reviewer);
        review.setReviewee(reviewee);
        review.setRating(request.getRating());
        review.setComment(request.getComment() != null ? request.getComment().trim() : null);

        Review savedReview = reviewRepository.save(review);
        recomputeTrustScore(reviewee);

        return toDto(savedReview);
    }

    @GetMapping("/user/{id}")
    public List<ReviewDto> getUserReviews(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        return reviewRepository.findByRevieweeUserIdOrderByCreatedAtDesc(id)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/pending")
    public List<PendingReviewDto> getPendingReviews(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        List<TradeOffer> completedTrades = tradeOfferRepository.findByStatusAndProposerUserIdOrStatusAndRecipientUserId(
                "COMPLETED", currentUser.getUserId(), "COMPLETED", currentUser.getUserId());

        List<PendingReviewDto> pending = new ArrayList<>();
        for (TradeOffer tradeOffer : completedTrades) {
            boolean alreadyReviewed = reviewRepository
                    .findByTradeOfferIdAndReviewerUserId(tradeOffer.getId(), currentUser.getUserId())
                    .isPresent();

            if (alreadyReviewed) {
                continue;
            }

            User reviewee = resolveCounterparty(tradeOffer, currentUser);
            PendingReviewDto dto = new PendingReviewDto();
            dto.setTradeOfferId(tradeOffer.getId());
            dto.setRevieweeId(reviewee.getUserId());
            dto.setRevieweeName((reviewee.getFirstName() + " " + reviewee.getLastName()).trim());
            dto.setOfferedListingTitle(tradeOffer.getOfferedListing() != null ? tradeOffer.getOfferedListing().getTitle() : null);
            dto.setRequestedListingTitle(tradeOffer.getRequestedListing() != null ? tradeOffer.getRequestedListing().getTitle() : null);
            dto.setCompletedAt(tradeOffer.getUpdatedAt());
            pending.add(dto);
        }

        return pending;
    }

    private void recomputeTrustScore(User reviewee) {
        Double averageRating = reviewRepository.findAverageRatingForReviewee(reviewee.getUserId());
        reviewee.setTrustScore(averageRating != null ? averageRating : 0.0);
        userRepository.save(reviewee);
    }

    private ReviewDto toDto(Review review) {
        ReviewDto dto = new ReviewDto();
        dto.setId(review.getId());
        dto.setTradeOfferId(review.getTradeOffer() != null ? review.getTradeOffer().getId() : null);
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setCreatedAt(review.getCreatedAt());

        ReviewDto.ReviewerSummary reviewerSummary = new ReviewDto.ReviewerSummary();
        if (review.getReviewer() != null) {
            reviewerSummary.setUserId(review.getReviewer().getUserId());
            reviewerSummary.setFirstName(review.getReviewer().getFirstName());
            reviewerSummary.setLastName(review.getReviewer().getLastName());
        }
        dto.setReviewer(reviewerSummary);

        return dto;
    }

    private User resolveCounterparty(TradeOffer tradeOffer, User currentUser) {
        if (tradeOffer.getProposer() != null && tradeOffer.getProposer().getUserId().equals(currentUser.getUserId())) {
            return tradeOffer.getRecipient();
        }
        return tradeOffer.getProposer();
    }

    private boolean isParticipant(TradeOffer tradeOffer, Long userId) {
        return tradeOffer.getProposer() != null && tradeOffer.getProposer().getUserId().equals(userId)
                || tradeOffer.getRecipient() != null && tradeOffer.getRecipient().getUserId().equals(userId);
    }

    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails userDetails)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}
