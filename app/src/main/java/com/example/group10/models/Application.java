package com.example.group10.models;

import com.google.android.gms.maps.model.LatLng;

public class Application {
    private String applicationId;
    private String jobId;
    private String applicantEmail;
    private String subjectLine;
    private String message;

    //REQUIRED. Firebase will throw errors if this is not present.
    public Application() {

    }

    public Application(String applicationId, String jobId, String applicantEmail, String subjectLine, String message) {
        this.applicationId = applicationId;
        this.jobId = jobId;
        this.applicantEmail = applicantEmail;
        this.subjectLine = subjectLine;
        this.message = message;
    }

    public String getApplicationID() { return applicationId; }

    public void setApplicationId(String applicationId) { this.applicationId = applicationId; }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getApplicantEmail() {
        return applicantEmail;
    }

    public void setApplicantEmail(String applicantEmail) {
        this.applicantEmail = applicantEmail;
    }

    public String getSubjectLine() {
        return subjectLine;
    }

    public void setSubjectLine(String subjectLine) {
        this.subjectLine = subjectLine;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
}
