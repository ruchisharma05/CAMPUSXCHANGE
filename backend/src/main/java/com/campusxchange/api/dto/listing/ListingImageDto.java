package com.campusxchange.api.dto.listing;

import com.campusxchange.api.model.ListingImage;

public class ListingImageDto {
    private Long id;
    private String imageType;
    private String imageName;
    private Integer sortOrder;
    private String url;

    public static ListingImageDto from(ListingImage image, Long listingId) {
        ListingImageDto dto = new ListingImageDto();
        dto.setId(image.getId());
        dto.setImageType(image.getImageType());
        dto.setImageName(image.getImageName());
        dto.setSortOrder(image.getSortOrder());
        dto.setUrl("/api/listings/" + listingId + "/images/" + image.getId());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getImageType() {
        return imageType;
    }

    public void setImageType(String imageType) {
        this.imageType = imageType;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
