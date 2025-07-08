package com.example.group10.models;

public class Job {
    private String id;
    private String title;
    private String description;
    private String location;
    private Double latitude;
    private Double longitude;
    private JobCategory category;
    private String employerEmail;
    private JobStatus status;
    private Double wage;
    private  Integer positions;

    //REQUIRED. Firebase will throw errors if this is not present.
    public Job() {
    }

    public Job(String id, String title, String description, String location, Double latitude, Double longitude, JobCategory category, String employerEmail, JobStatus status, Double wage, Integer positions) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.category = category;
        this.employerEmail = employerEmail;
        this.status = status;
        this.wage = wage;
        this.positions = positions;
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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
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

    public JobStatus getStatus() {
        return status;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
    }
    public Double getWage() {
        return wage;
    }
    public void setWage(Double wage) {
        this.wage = wage;
    }
    public Integer getPositions() {
        return positions;
    }
    public void setPositions(Integer positions) {
        this.positions = positions;
    }
}
