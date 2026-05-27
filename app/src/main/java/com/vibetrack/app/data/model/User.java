package com.vibetrack.app.data.model;
public class User {
    private String uid;
    private String name;
    private String photoUrl;
    private String bio;
    private long createdAt;
    public User() {}
    public User(String uid, String name, String photoUrl, String bio, long createdAt) {
        this.uid = uid;
        this.name = name;
        this.photoUrl = photoUrl;
        this.bio = bio;
        this.createdAt = createdAt;
    }
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
