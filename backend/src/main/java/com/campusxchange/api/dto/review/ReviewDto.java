package com.campusxchange.api.dto.review;

import java.time.LocalDateTime;

public class ReviewDto {
    private Long id;
    private Long tradeOfferId;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
    private ReviewerSummary reviewer;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTradeOfferId() {
        return tradeOfferId;
    }

    public void setTradeOfferId(Long tradeOfferId) {
        this.tradeOfferId = tradeOfferId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public ReviewerSummary getReviewer() {
        return reviewer;
    }

    public void setReviewer(ReviewerSummary reviewer) {
        this.reviewer = reviewer;
    }

    public static class ReviewerSummary {
        private Long userId;
        private String firstName;
        private String lastName;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getFirstName() {
            return firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }
    }
}
