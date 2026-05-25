package com.example.izhik_rgr;

public class AdaptationRequest {
    public static final String STATUS_NEW = "Новая";
    public static final String STATUS_IN_PROGRESS = "В работе";
    public static final String STATUS_RESOLVED = "Решена";

    private long id;
    private String title;
    private String userCategory;
    private String problemType;
    private String description;
    private String siteUrl;
    private String responsibleEmail;
    private String status;
    private String priority;
    private double latitude;
    private double longitude;
    private String createdAt;

    public AdaptationRequest(
            long id,
            String title,
            String userCategory,
            String problemType,
            String description,
            String siteUrl,
            String responsibleEmail,
            String status,
            String priority,
            double latitude,
            double longitude,
            String createdAt
    ) {
        this.id = id;
        this.title = title;
        this.userCategory = userCategory;
        this.problemType = problemType;
        this.description = description;
        this.siteUrl = siteUrl;
        this.responsibleEmail = responsibleEmail;
        this.status = status;
        this.priority = priority;
        this.latitude = latitude;
        this.longitude = longitude;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getUserCategory() {
        return userCategory;
    }

    public String getProblemType() {
        return problemType;
    }

    public String getDescription() {
        return description;
    }

    public String getSiteUrl() {
        return siteUrl;
    }

    public String getResponsibleEmail() {
        return responsibleEmail;
    }

    public String getStatus() {
        return status;
    }

    public String getPriority() {
        return priority;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public boolean hasCoordinates() {
        return latitude != 0.0d || longitude != 0.0d;
    }
}
