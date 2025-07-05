package com.example.group10.crud;

import com.example.group10.config.AppConstants;
import com.example.group10.models.Job;
import com.example.group10.util.ResultCallback;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JobCRUD implements IJobCRUD {
    private final DatabaseReference databaseReference;

    public JobCRUD() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference("jobs");
    }

    @Override
    public void getJob(String jobId, ResultCallback<Job> callback) {
        databaseReference.child(jobId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Job job = snapshot.getValue(Job.class);
                    callback.onSuccess(job);
                } else {
                    callback.onFailure("Job not found");
                }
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
    // TODO: fully implement CURD functions
} 