package com.campusxchange.api.dto.conversation;

import java.time.LocalDateTime;

public class ConversationSummaryDto {
    private Long conversationId;
    private ParticipantSummary otherParticipant;
    private ListingSummary listing;
    private String tradeStatus;
    private String lastMessagePreview;
    private long unreadCount;
    private LocalDateTime updatedAt;

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }

    public ParticipantSummary getOtherParticipant() {
        return otherParticipant;
    }

    public void setOtherParticipant(ParticipantSummary otherParticipant) {
        this.otherParticipant = otherParticipant;
    }

    public ListingSummary getListing() {
        return listing;
    }

    public void setListing(ListingSummary listing) {
        this.listing = listing;
    }

    public String getTradeStatus() {
        return tradeStatus;
    }

    public void setTradeStatus(String tradeStatus) {
        this.tradeStatus = tradeStatus;
    }

    public String getLastMessagePreview() {
        return lastMessagePreview;
    }

    public void setLastMessagePreview(String lastMessagePreview) {
        this.lastMessagePreview = lastMessagePreview;
    }

    public long getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(long unreadCount) {
        this.unreadCount = unreadCount;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static class ParticipantSummary {
        private Long userId;
        private String firstName;
        private String lastName;
        private String university;
        private Double trustScore;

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

        public String getUniversity() {
            return university;
        }

        public void setUniversity(String university) {
            this.university = university;
        }

        public Double getTrustScore() {
            return trustScore;
        }

        public void setTrustScore(Double trustScore) {
            this.trustScore = trustScore;
        }
    }

    public static class ListingSummary {
        private Long listingId;
        private String title;
        private String type;
        private String status;

        public Long getListingId() {
            return listingId;
        }

        public void setListingId(Long listingId) {
            this.listingId = listingId;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}
