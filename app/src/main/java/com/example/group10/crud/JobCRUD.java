package com.example.group10.crud;

import com.example.group10.config.AppConstants;
import com.example.group10.models.Job;
import com.example.group10.models.JobStatus;
import com.example.group10.util.ResultCallback;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class JobCRUD implements IJobCRUD {
    private final DatabaseReference databaseReference;

    private static JobCRUD instance;

    public JobCRUD() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference("jobs");
    }

    public static JobCRUD getInstance() {
        if (instance == null) {
            instance = new JobCRUD();
        }
        return instance;
    }

    @Override
    public void getJob(String jobId, ResultCallback<Job> callback) {
        databaseReference.child(jobId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    try {
                        Job job = snapshot.getValue(Job.class);
                        if (job != null) {
                            callback.onSuccess(job);
                        } else {
                            callback.onFailure(AppConstants.JOB_NOT_FOUND);
                        }
                    } catch (Exception e) {
                        callback.onFailure("Error loading job data: " + e.getMessage());
                    }
                } else {
                    callback.onFailure(AppConstants.JOB_NOT_FOUND);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void createJob(Job job, ResultCallback<Job> callback) {
        // Generate a unique ID if not provided
        if (job.getId() == null || job.getId().isEmpty()) {
            String jobId = databaseReference.push().getKey();
            job.setId(jobId);
        }

        databaseReference.child(job.getId()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    callback.onFailure(AppConstants.JOB_ALREADY_EXISTS);
                } else {
                    databaseReference.child(job.getId()).setValue(job)
                            .addOnSuccessListener(aVoid -> callback.onSuccess(job))
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void updateJob(Job job, ResultCallback<Job> callback) {
        databaseReference.child(job.getId()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    databaseReference.child(job.getId()).setValue(job)
                            .addOnSuccessListener(aVoid -> callback.onSuccess(job))
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                } else {
                    callback.onFailure(AppConstants.JOB_NOT_FOUND);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void deleteJob(String jobId, ResultCallback<Job> callback) {
        databaseReference.child(jobId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Job job = snapshot.getValue(Job.class);
                    databaseReference.child(jobId).removeValue()
                            .addOnSuccessListener(aVoid -> callback.onSuccess(job))
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                } else {
                    callback.onFailure(AppConstants.JOB_NOT_FOUND);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void getJobsByCategory(String category, ResultCallback<List<Job>> callback) {
        databaseReference.orderByChild("category").equalTo(category)
            .addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Job> jobs = new ArrayList<>();
                for (DataSnapshot jobSnapshot : snapshot.getChildren()) {
                    Job job = jobSnapshot.getValue(Job.class);
                    if (job != null) {
                        jobs.add(job);
                    }
                }
                callback.onSuccess(jobs);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }
    @Override
    public void getJobs(ResultCallback<Job[]> callback) {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    List<Job> jobs = new ArrayList<>();
                    Iterable<DataSnapshot> snapshots = snapshot.getChildren();
                    for (DataSnapshot dataSnapshot: snapshots) {
                        Job job = dataSnapshot.getValue(Job.class);
                        if (job != null) {
                            jobs.add(job);
                        }
                    }
                    callback.onSuccess(jobs.toArray(new Job[0]));
                } else {
                    callback.onFailure(AppConstants.JOBS_PATH_NOT_FOUND);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void getJobsByStatus(String status, ResultCallback<List<Job>> callback) {
        databaseReference.orderByChild("status").equalTo(status)
            .addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Job> jobs = new ArrayList<>();
                for (DataSnapshot jobSnapshot : snapshot.getChildren()) {
                    Job job = jobSnapshot.getValue(Job.class);
                    if (job != null) {
                        jobs.add(job);
                    }
                }
                callback.onSuccess(jobs);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void getHiringJobsByEmployer(String employerEmail, ResultCallback<List<Job>> callback) {
        getJobsByStatus(JobStatus.HIRING.name(), new ResultCallback<>() {
            @Override
            public void onSuccess(List<Job> hiringJobs) {
                List<Job> filtered = new ArrayList<>();
                for (Job job : hiringJobs) {
                    if (job != null && job.getEmployerEmail() != null && employerEmail.equals(job.getEmployerEmail())) {
                        filtered.add(job);
                    }
                }
                callback.onSuccess(filtered);
            }

            @Override
            public void onFailure(String errorMessage) {
                callback.onFailure(errorMessage);
            }
        });
    }

    @Override
    public void getAllJobsByEmployer(String employerEmail, ResultCallback<List<Job>> callback) {
        getJobs(new ResultCallback<>() {
            @Override
            public void onSuccess(Job[] allJobs) {
                List<Job> filtered = new ArrayList<>();
                for (Job job : allJobs) {
                    if (job != null && job.getEmployerEmail() != null && employerEmail.equals(job.getEmployerEmail())) {
                        filtered.add(job);
                    }
                }
                callback.onSuccess(filtered);
            }

            @Override
            public void onFailure(String errorMessage) {
                callback.onFailure(errorMessage);
            }
        });
    }
}