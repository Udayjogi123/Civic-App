package com.ws.e_samadhan;

public class Issue {
    private String title;
    private String description;
    private String photoUrl;
    private double latitude;
    private double longitude;

    public Issue(String title, String description, String photoUrl, double latitude, double longitude) {
        this.title = title;
        this.description = description;
        this.photoUrl = photoUrl;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters (optional if using Gson)
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPhotoUrl() { return photoUrl; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
}
