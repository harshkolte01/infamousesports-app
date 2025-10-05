package com.infesports.infamousesports.models;

public class User {
    private String userId;
    private String username;
    private String emailId;
    private String profileUrl;
    private String role; // "gamer" or "admin"
    private long createdAt;

    public User() {
        // Default constructor required for Firestore
    }

    public User(String userId, String username, String emailId, String profileUrl, String role, long createdAt) {
        this.userId = userId;
        this.username = username;
        this.emailId = emailId;
        this.profileUrl = profileUrl;
        this.role = role;
        this.createdAt = createdAt;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public String getProfileUrl() {
        return profileUrl;
    }

    public void setProfileUrl(String profileUrl) {
        this.profileUrl = profileUrl;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
