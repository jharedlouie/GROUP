package model;

public class User {
    private String userId;
    private String username;
    private String password;
    private String fullName;
    private String profileStatus = "";
    private String profilePictureData = "";

    public User(String userId, String username, String password, String fullName) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getProfileStatus() {
        return profileStatus;
    }

    public void setProfileStatus(String profileStatus) {
        this.profileStatus = profileStatus;
    }

    public String getProfilePictureData() {
        return profilePictureData;
    }

    public void setProfilePictureData(String profilePictureData) {
        this.profilePictureData = profilePictureData;
    }

    public String getRole() {
        return "User";
    }

    public String getDashboardTitle() {
        return "User Dashboard";
    }

    public String getProfileSummary() {
        return "ID: " + userId + " | Name: " + fullName;
    }
}