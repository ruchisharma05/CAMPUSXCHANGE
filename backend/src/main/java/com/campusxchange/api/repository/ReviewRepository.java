package com.campusxchange.api.repository;

import com.campusxchange.api.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
	Optional<Review> findByTradeOfferIdAndReviewerUserId(Long tradeOfferId, Long reviewerUserId);

	List<Review> findByRevieweeUserIdOrderByCreatedAtDesc(Long revieweeUserId);

	@Query("SELECT AVG(r.rating) FROM Review r WHERE r.reviewee.userId = :userId")
	Double findAverageRatingForReviewee(@Param("userId") Long userId);
}
