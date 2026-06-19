package com.campusxchange.api.dto.listing;

import com.campusxchange.api.model.Listing;

import java.time.LocalDateTime;

public class ListingSummaryDto {
    private Long id;
    private String title;
    private String description;
    private String type;
    private String status;
    private Long categoryId;
    private String categoryName;
    private String estimatedValueTag;
    private LocalDateTime createdAt;
    private ListingOwnerSummaryDto owner;

    public static ListingSummaryDto from(Listing listing) {
        ListingSummaryDto dto = new ListingSummaryDto();
        dto.setId(listing.getId());
        dto.setTitle(listing.getTitle());
        dto.setDescription(listing.getDescription());
        dto.setType(listing.getType());
        dto.setStatus(listing.getStatus());
        dto.setEstimatedValueTag(listing.getEstimatedValueTag());
        dto.setCreatedAt(listing.getCreatedAt());
        if (listing.getCategory() != null) {
            dto.setCategoryId(listing.getCategory().getId());
            dto.setCategoryName(listing.getCategory().getName());
        }
        if (listing.getOwner() != null) {
            dto.setOwner(ListingOwnerSummaryDto.from(listing.getOwner()));
        }
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getEstimatedValueTag() {
        return estimatedValueTag;
    }

    public void setEstimatedValueTag(String estimatedValueTag) {
        this.estimatedValueTag = estimatedValueTag;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public ListingOwnerSummaryDto getOwner() {
        return owner;
    }

    public void setOwner(ListingOwnerSummaryDto owner) {
        this.owner = owner;
    }
}
