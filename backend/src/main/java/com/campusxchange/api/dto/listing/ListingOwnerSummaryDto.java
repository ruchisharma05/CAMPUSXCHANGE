package com.campusxchange.api.dto.listing;

import com.campusxchange.api.model.User;

public class ListingOwnerSummaryDto {
    private Long userId;
    private String firstName;
    private String lastName;
    private String university;
    private Double trustScore;

    public static ListingOwnerSummaryDto from(User user) {
        ListingOwnerSummaryDto dto = new ListingOwnerSummaryDto();
        dto.setUserId(user.getUserId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setUniversity(user.getUniversity());
        dto.setTrustScore(user.getTrustScore());
        return dto;
    }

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
