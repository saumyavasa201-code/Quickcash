package com.example.group10.models;

import android.location.Location;

import com.google.android.gms.maps.model.LatLng;

public class Job {
    private String id;
    private String title;
    private String description;
    private double latitude;
    private double longitude;
    private String location;
    private JobCategory category;
    private String employerEmail;
    private JobStatus status;
    private float distanceFromUserKm;

    //REQUIRED. Firebase will throw errors if this is not present.
    public Job() {
    }

    public Job(String id, String title, String description, double latitude, double longitude, String location, JobCategory category, String employerEmail, JobStatus status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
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

    public void setDistanceFromUserKm(float distance) {
        this.distanceFromUserKm = distance;
    }

    public float getDistanceFromUserKm() {
        return this.distanceFromUserKm;
    }

    public float calculateDistanceInKm(LatLng from, LatLng to) {
        float[] results = new float[1];
        Location.distanceBetween(from.latitude, from.longitude, to.latitude, to.longitude, results);
        return results[0] / 1000f; // convert meters to kilometers
    }

    public LatLng getLatLng(){
        return new LatLng(this.getLatitude(), this.getLongitude());
    }

}
