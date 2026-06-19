package com.campusxchange.api.dto.listing;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ListingUpsertRequest {

    @NotBlank
    private String title;

    private String description;

    @NotBlank
    private String type;

    @NotNull
    private Long categoryId;

    private String condition;

    private String estimatedValueTag;

    private String desiredExchange;

    private String status;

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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
