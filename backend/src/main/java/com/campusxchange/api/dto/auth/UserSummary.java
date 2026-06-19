package com.campusxchange.api.dto.auth;

import com.campusxchange.api.model.User;

public class UserSummary {
    private Long userId;
    private String email;
    private String firstName;
    private String lastName;
    private String university;

    public static UserSummary from(User user) {
        UserSummary summary = new UserSummary();
        summary.setUserId(user.getUserId());
        summary.setEmail(user.getEmail());
        summary.setFirstName(user.getFirstName());
        summary.setLastName(user.getLastName());
        summary.setUniversity(user.getUniversity());
        return summary;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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
}
