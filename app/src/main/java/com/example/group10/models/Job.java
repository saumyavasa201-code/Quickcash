package com.example.group10.models;

import com.google.android.gms.maps.model.LatLng;

public class Job {
    private String id;
    private String title;
    private String description;
    private LatLng location;
    private JobCategory category;
    private String employerEmail;
    private String status; // e.g., "open", "closed", "filled"

    //REQUIRED. Firebase will throw errors if this is not present.
    public Job() {
    }

    public Job(String id, String title, String description, LatLng location, JobCategory category, String employerEmail, String status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.location = location;
        this.category = category;
        this.employerEmail = employerEmail;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public LatLng getLocation() {
        return location;
    }

    public void setLocation(LatLng location) {
        this.location = location;
    }

    public JobCategory getCategory() {
        return category;
    }

    public void setCategory(JobCategory category) {
        this.category = category;
    }

    public String getEmployerEmail() {
        return employerEmail;
    }

    public void setEmployerEmail(String employerEmail) {
        this.employerEmail = employerEmail;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
