package com.campusxchange.api.dto.listing;

import com.campusxchange.api.model.Listing;

import java.time.LocalDateTime;
import java.util.List;

public class ListingDetailDto {
    private Long id;
    private String title;
    private String description;
    private String type;
    private String status;
    private Long categoryId;
    private String categoryName;
    private String condition;
    private String estimatedValueTag;
    private String desiredExchange;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private ListingOwnerSummaryDto owner;
    private List<ListingImageDto> images;

    public static ListingDetailDto from(Listing listing, List<ListingImageDto> images) {
        ListingDetailDto dto = new ListingDetailDto();
        dto.setId(listing.getId());
        dto.setTitle(listing.getTitle());
        dto.setDescription(listing.getDescription());
        dto.setType(listing.getType());
        dto.setStatus(listing.getStatus());
        dto.setCondition(listing.getCondition());
        dto.setEstimatedValueTag(listing.getEstimatedValueTag());
        dto.setDesiredExchange(listing.getDesiredExchange());
        dto.setCreatedAt(listing.getCreatedAt());
        dto.setUpdatedAt(listing.getUpdatedAt());
        if (listing.getCategory() != null) {
            dto.setCategoryId(listing.getCategory().getId());
            dto.setCategoryName(listing.getCategory().getName());
        }
        if (listing.getOwner() != null) {
            dto.setOwner(ListingOwnerSummaryDto.from(listing.getOwner()));
        }
        dto.setImages(images);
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

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getEstimatedValueTag() {
        return estimatedValueTag;
    }

    public void setEstimatedValueTag(String estimatedValueTag) {
        this.estimatedValueTag = estimatedValueTag;
    }

    public String getDesiredExchange() {
        return desiredExchange;
    }

    public void setDesiredExchange(String desiredExchange) {
        this.desiredExchange = desiredExchange;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public ListingOwnerSummaryDto getOwner() {
        return owner;
    }

    public void setOwner(ListingOwnerSummaryDto owner) {
        this.owner = owner;
    }

    public List<ListingImageDto> getImages() {
        return images;
    }

    public void setImages(List<ListingImageDto> images) {
        this.images = images;
    }
}
