package com.example.group10.crud;

import com.example.group10.models.Job;
import com.example.group10.util.ResultCallback;
import java.util.List;

/**
 * CRUD interface for Job objects.
 */
public interface IJobCRUD {
    /**
     * Fetch a job by its unique id.
     * @param jobId The job's unique identifier.
     * @param callback Callback for result.
     */
    void getJob(String jobId, ResultCallback<Job> callback);

    /**
     * Fetch all jobs.
     * @param callback Callback for result.
     */
    void getJobs(ResultCallback<Job[]> callback);

    /**
     * Create a new job in the database.
     * @param job The job to create.
     * @param callback Callback for result.
     */
    void createJob(Job job, ResultCallback<Job> callback);

    /**
     * Update an existing job in the database.
     * @param job The job to update.
     * @param callback Callback for result.
     */
    void updateJob(Job job, ResultCallback<Job> callback);

    /**
     * Delete a job from the database.
     * @param jobId The job's unique identifier.
     * @param callback Callback for result.
     */
    void deleteJob(String jobId, ResultCallback<Job> callback);

    /**
     * Get jobs by category.
     * @param category The job category to filter by.
     * @param callback Callback for result.
     */
    void getJobsByCategory(String category, ResultCallback<List<Job>> callback);

    /**
     * Get jobs by status (hiring, filled, completed, paid).
     * @param status The job status to filter by.
     * @param callback Callback for result.
     */
    void getJobsByStatus(String status, ResultCallback<List<Job>> callback);

    /**
     * Get hiring jobs posted by the currently logged in employer.
     * @param employerEmail The email of the currently logged in employer.
     * @param callback Callback for result.
     */
    void getHiringJobsByEmployer(String employerEmail, ResultCallback<List<Job>> callback);

    /**
     * Get all jobs posted by the currently logged in employer.
     * @param employerEmail The email of the currently logged in employer.
     * @param callback Callback for result.
     */
    void getAllJobsByEmployer (String employerEmail, ResultCallback<List<Job>> callback);
}