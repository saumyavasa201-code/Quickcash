package com.example.group10.services;

import com.example.group10.crud.ApplicationCRUD;
import com.example.group10.crud.IJobCRUD;
import com.example.group10.crud.JobCRUD;
import com.example.group10.models.Job;
import com.example.group10.models.JobStatus;
import com.example.group10.util.ResultCallback;
import java.util.List;

/**
 * Service class for Job business logic.
 */
public class JobService implements IJobService {
    private final IJobCRUD jobCRUD;

    private static JobService instance;

    public JobService(IJobCRUD jobCRUD) {
        this.jobCRUD = jobCRUD;
    }

    public static JobService getInstance() {
        if (instance == null) {
            instance = new JobService(JobCRUD.getInstance());
        }
        return instance;
    }

    /**
     * Fetch a job by its unique id.
     * @param jobId The job's unique identifier
     * @param callback Callback for result
     */
    @Override
    public void getJob(String jobId, ResultCallback<Job> callback) {
        jobCRUD.getJob(jobId, callback);
    }

    /**
     * Create a new job in the database.
     * @param job The job to create
     * @param callback Callback for result
     */
    @Override
    public void createJob(Job job, ResultCallback<Job> callback) {
        jobCRUD.createJob(job, callback);
    }

    /**
     * Update an existing job in the database.
     * @param job The job to update
     * @param callback Callback for result
     */
    @Override
    public void updateJob(Job job, ResultCallback<Job> callback) {
        jobCRUD.updateJob(job, callback);
    }

    /**
     * Delete a job from the database.
     * @param jobId The job's unique identifier
     * @param callback Callback for result
     */
    @Override
    public void deleteJob(String jobId, ResultCallback<Job> callback) {
        jobCRUD.deleteJob(jobId, callback);
    }

    /**
     * Get jobs by category.
     * @param category The job category to filter by.
     * @param callback Callback for result
     */
    @Override
    public void getJobsByCategory(String category, ResultCallback<List<Job>> callback) {
        jobCRUD.getJobsByCategory(category, callback);
    }

    /**
     * Get jobs by status.
     * @param status The job status to filter by
     * @param callback Callback for result
     */
    @Override
    public void getJobsByStatus(JobStatus status, ResultCallback<List<Job>> callback) {
        jobCRUD.getJobsByStatus(status.name(), callback);
    }

    /**
     * Get only hiring jobs (convenience method).
     * @param callback Callback for result
     */
    @Override
    public void getHiringJobs(ResultCallback<List<Job>> callback) {
        jobCRUD.getJobsByStatus(JobStatus.HIRING.name(), callback);
    }

    /**
     * Fetch all jobs.
     * @param callback Callback for result.
     */
    @Override
    public void getJobs(ResultCallback<Job[]> callback) {
        jobCRUD.getJobs(callback);
    }

    /**
     * Get hiring jobs posted by the currently logged in employer.
     * @param employerEmail The email of the currently logged in employer.
     * @param callback Callback for result.
     */
    @Override
    public void getHiringJobsByEmployer(String employerEmail, ResultCallback<List<Job>> callback) {
        jobCRUD.getHiringJobsByEmployer(employerEmail, callback);
    }

    /**
     * Get all jobs posted by the currently logged in employer.
     * @param employerEmail The email of the currently logged in employer.
     * @param callback Callback for result.
     */
    @Override
    public void getAllJobsByEmployer(String employerEmail, ResultCallback<List<Job>> callback) {
        jobCRUD.getAllJobsByEmployer(employerEmail, callback);
    }
}