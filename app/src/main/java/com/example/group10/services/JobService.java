package com.example.group10.services;

import com.example.group10.crud.IJobCRUD;
import com.example.group10.models.Job;
import com.example.group10.util.ResultCallback;

/**
 * Service class for Job business logic.
 */
public class JobService {
    private final IJobCRUD jobCRUD;

    public JobService(IJobCRUD jobCRUD) {
        this.jobCRUD = jobCRUD;
    }

    /**
     * Fetch a job by its unique id.
     * @param jobId The job's unique identifier.
     * @param callback Callback for result.
     */
    public void getJob(String jobId, ResultCallback<Job> callback) {
        jobCRUD.getJob(jobId, callback);
    }
    // TODO: fully implement CURD functions
} 