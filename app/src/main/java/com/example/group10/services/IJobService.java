package com.example.group10.services;

import com.example.group10.models.Job;
import com.example.group10.util.ResultCallback;

public interface IJobService {
    void getJob(String jobId, ResultCallback<Job> callback);

    void getJobs(ResultCallback<Job[]> callback);
}
