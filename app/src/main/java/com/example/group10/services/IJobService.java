package com.example.group10.services;

import com.example.group10.models.Job;
import com.example.group10.models.JobStatus;
import com.example.group10.util.ResultCallback;

import java.util.List;

public interface IJobService {
    void getJob(String jobId, ResultCallback<Job> callback);

    void createJob(Job job, ResultCallback<Job> callback);

    void updateJob(Job job, ResultCallback<Job> callback);

    void deleteJob(String jobId, ResultCallback<Job> callback);

    void getJobsByCategory(String category, ResultCallback<List<Job>> callback);

    void getJobsByStatus(JobStatus status, ResultCallback<List<Job>> callback);

    void getHiringJobs(ResultCallback<List<Job>> callback);

    void getJobs(ResultCallback<Job[]> callback);

    void getHiringJobsByEmployer(String employerEmail, ResultCallback<List<Job>> callback);
    void getAllJobsByEmployer(String employerEmail, ResultCallback<List<Job>> callback);
}
