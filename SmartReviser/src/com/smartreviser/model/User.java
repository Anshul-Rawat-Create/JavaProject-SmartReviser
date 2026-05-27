package com.smartreviser.model;

public class User {
    private String userId;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private String createdAt;
    private int totalScore;
    private int streakDays;

    public User() {}

    public User(String userId, String username, String passwordHash,
                String fullName, String email, String createdAt,
                int totalScore, int streakDays) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.createdAt = createdAt;
        this.totalScore = totalScore;
        this.streakDays = streakDays;
    }

    public String getUserId()            { return userId; }
    public String getUsername()          { return username; }
    public String getPasswordHash()      { return passwordHash; }
    public String getFullName()          { return fullName; }
    public String getEmail()             { return email; }
    public String getCreatedAt()         { return createdAt; }
    public int    getTotalScore()        { return totalScore; }
    public int    getStreakDays()        { return streakDays; }

    public void setUserId(String userId)             { this.userId = userId; }
    public void setUsername(String username)         { this.username = username; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setFullName(String fullName)         { this.fullName = fullName; }
    public void setEmail(String email)               { this.email = email; }
    public void setCreatedAt(String createdAt)       { this.createdAt = createdAt; }
    public void setTotalScore(int totalScore)        { this.totalScore = totalScore; }
    public void setStreakDays(int streakDays)        { this.streakDays = streakDays; }

    @Override
    public String toString() {
        return "User{userId='" + userId + "', username='" + username +
               "', fullName='" + fullName + "', totalScore=" + totalScore +
               ", streakDays=" + streakDays + "}";
    }
}
