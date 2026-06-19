package com.campusxchange.api.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "trade_offer")
public class TradeOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proposer_id", referencedColumnName = "user_id")
    private User proposer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id", referencedColumnName = "user_id")
    private User recipient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offered_listing_id", referencedColumnName = "id")
    private Listing offeredListing;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_listing_id", referencedColumnName = "id")
    private Listing requestedListing;

    @Column(name = "message")
    private String message;

    @Column(name = "status", nullable = false)
    private String status = "PENDING";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_offer_id", referencedColumnName = "id")
    private TradeOffer parentOffer;

    @Column(name = "proposer_confirmed")
    private Boolean proposerConfirmed = false;

    @Column(name = "recipient_confirmed")
    private Boolean recipientConfirmed = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getProposer() { return proposer; }
    public void setProposer(User proposer) { this.proposer = proposer; }

    public User getRecipient() { return recipient; }
    public void setRecipient(User recipient) { this.recipient = recipient; }

    public Listing getOfferedListing() { return offeredListing; }
    public void setOfferedListing(Listing offeredListing) { this.offeredListing = offeredListing; }

    public Listing getRequestedListing() { return requestedListing; }
    public void setRequestedListing(Listing requestedListing) { this.requestedListing = requestedListing; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public TradeOffer getParentOffer() { return parentOffer; }
    public void setParentOffer(TradeOffer parentOffer) { this.parentOffer = parentOffer; }

    public Boolean getProposerConfirmed() { return proposerConfirmed; }
    public void setProposerConfirmed(Boolean proposerConfirmed) { this.proposerConfirmed = proposerConfirmed; }

    public Boolean getRecipientConfirmed() { return recipientConfirmed; }
    public void setRecipientConfirmed(Boolean recipientConfirmed) { this.recipientConfirmed = recipientConfirmed; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
