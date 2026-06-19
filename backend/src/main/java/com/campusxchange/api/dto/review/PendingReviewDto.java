package com.campusxchange.api.dto.review;

import java.time.LocalDateTime;

public class PendingReviewDto {
    private Long tradeOfferId;
    private Long revieweeId;
    private String revieweeName;
    private String offeredListingTitle;
    private String requestedListingTitle;
    private LocalDateTime completedAt;

    public Long getTradeOfferId() {
        return tradeOfferId;
    }

    public void setTradeOfferId(Long tradeOfferId) {
        this.tradeOfferId = tradeOfferId;
    }

    public Long getRevieweeId() {
        return revieweeId;
    }

    public void setRevieweeId(Long revieweeId) {
        this.revieweeId = revieweeId;
    }

    public String getRevieweeName() {
        return revieweeName;
    }

    public void setRevieweeName(String revieweeName) {
        this.revieweeName = revieweeName;
    }

    public String getOfferedListingTitle() {
        return offeredListingTitle;
    }

    public void setOfferedListingTitle(String offeredListingTitle) {
        this.offeredListingTitle = offeredListingTitle;
    }

    public String getRequestedListingTitle() {
        return requestedListingTitle;
    }

    public void setRequestedListingTitle(String requestedListingTitle) {
        this.requestedListingTitle = requestedListingTitle;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
