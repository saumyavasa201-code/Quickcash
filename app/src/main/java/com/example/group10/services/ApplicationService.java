package com.example.group10.services;

import com.example.group10.crud.ApplicationCRUD;
import com.example.group10.crud.IApplicationCRUD;
import com.example.group10.models.Application;
import com.example.group10.util.ResultCallback;

import java.util.List;

/**
 * Service class for Application business logic.
 */
public class ApplicationService {
    private final IApplicationCRUD applicationCRUD;

    private static ApplicationService instance;

    public ApplicationService(IApplicationCRUD applicationCRUD) {
        this.applicationCRUD = applicationCRUD;
    }

    public static ApplicationService getInstance() {
        if (instance == null) {
            instance = new ApplicationService(ApplicationCRUD.getInstance());
        }
        return instance;
    }

    /**
     * Fetch an application by its id.
     * @param applicationId The application's unique id
     * @param callback Callback for result
     */
    public void getApplication(String applicationId, ResultCallback<Application> callback) {
        applicationCRUD.getApplication(applicationId, callback);
    }

    /**
     * Create a new application.
     * @param application The application to create
     * @param callback Callback for result
     */
    public void createApplication(Application application, ResultCallback<Application> callback) {
        applicationCRUD.createApplication(application, callback);
    }

    /**
     * Update an existing application.
     * @param application The application with updated values
     * @param callback Callback for result
     */
    public void updateApplication(Application application, ResultCallback<Application> callback) {
        applicationCRUD.updateApplication(application, callback);
    }

    /**
     * Delete an application.
     * @param applicationId The application's unique id
     * @param callback Callback for result
     */
    public void deleteApplication(String applicationId, ResultCallback<Application> callback) {
        applicationCRUD.deleteApplication(applicationId, callback);
    }

    /**
     * Check if a user has already applied to a specific job.
     * @param jobId The job id
     * @param userEmail The user's email
     * @param callback Callback returning true if the user has applied
     */
    public void hasUserApplied(String jobId, String userEmail, ResultCallback<Boolean> callback) {
        applicationCRUD.hasUserApplied(jobId, userEmail, callback);
    }

    /**
     * Check if a user has been accepted for a specific job.
     * @param jobId The job id
     * @param userEmail The user's email
     * @param callback Callback returning true if the user is accepted
     */
    public void isUserAccepted(String jobId, String userEmail, ResultCallback<Boolean> callback) {
        applicationCRUD.isUserAccepted(jobId, userEmail, callback);
    }

    /**
     * Get all applications submitted for a specific job.
     * @param jobId The job id
     * @param callback Callback returning a list of applications
     */
    public void getApplicationsByJobId(String jobId, ResultCallback<List<Application>> callback) {
        applicationCRUD.getApplicationsByJobId(jobId, callback);
    }

    /**
     * Get all applications submitted for a specific job.
     * @param email The job id
     * @param callback Callback returning a list of applications
     */
    public void getApplicationsByEmail(String email, ResultCallback<List<Application>> callback) {
        applicationCRUD.getApplicationsByEmail(email, callback);
    }
}
