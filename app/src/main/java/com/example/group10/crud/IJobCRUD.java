package com.example.group10.crud;

import com.example.group10.models.Job;
import com.example.group10.util.ResultCallback;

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
    // TODO: fully implement CURD functions
} 