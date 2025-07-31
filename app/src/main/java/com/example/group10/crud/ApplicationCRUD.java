package com.example.group10.crud;

import static com.example.group10.config.AppConstants.APPLICATION_ALREADY_EXISTS;
import static com.example.group10.config.AppConstants.APPLICATION_NOT_FOUND;
import static com.example.group10.config.AppConstants.JOB_ID;

import androidx.annotation.NonNull;

import com.example.group10.models.Application;
import com.example.group10.models.ApplicationStatus;
import com.example.group10.services.ApplicationService;
import com.example.group10.util.ResultCallback;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ApplicationCRUD implements IApplicationCRUD {

    private final DatabaseReference databaseReference;

    private static ApplicationCRUD instance;

    public ApplicationCRUD() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference("applications");
    }

    protected DatabaseReference getDatabaseReference() {
        return databaseReference;
    }

    public static ApplicationCRUD getInstance() {
        if (instance == null) {
            instance = new ApplicationCRUD();
        }
        return instance;
    }

    @Override
    public void getApplication(String applicationID, ResultCallback<Application> callback) {
        getDatabaseReference().child(applicationID).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()) {
                    Application application = snapshot.getValue(Application.class);
                    callback.onSuccess(application);
                } else {
                    callback.onFailure(APPLICATION_NOT_FOUND);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void updateApplication(Application application, ResultCallback<Application> callback) {
        getDatabaseReference().child(application.getApplicationId()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    getDatabaseReference().child(application.getApplicationId()).setValue(application)
                            .addOnSuccessListener(aVoid -> callback.onSuccess(application))
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                } else {
                    callback.onFailure(APPLICATION_NOT_FOUND);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void deleteApplication(String applicationID, ResultCallback<Application> callback) {
        getDatabaseReference().child(applicationID).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Application application = snapshot.getValue(Application.class);
                    getDatabaseReference().child(applicationID).removeValue()
                            .addOnSuccessListener(aVoid -> callback.onSuccess(application))
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                } else {
                    callback.onFailure(APPLICATION_NOT_FOUND);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void createApplication(Application application, ResultCallback<Application> callback) {
        String applicationId = application.getApplicationId();

        if (applicationId == null || applicationId.isEmpty()) {
            applicationId = getDatabaseReference().push().getKey();
            application.setApplicationId(applicationId);
        }

        String finalApplicationId = applicationId;

        assert finalApplicationId != null;
        getDatabaseReference().child(finalApplicationId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()) {
                    callback.onFailure(APPLICATION_ALREADY_EXISTS);
                } else {
                    getDatabaseReference().child(finalApplicationId).setValue(application)
                            .addOnSuccessListener(aVoid -> callback.onSuccess(application))
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    public void hasUserApplied(String jobId, String userEmail, ResultCallback<Boolean> callback) {
        getDatabaseReference().orderByChild(JOB_ID).equalTo(jobId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot applicationSnapshot : snapshot.getChildren()) {
                            Application application = applicationSnapshot.getValue(Application.class);
                            if (application != null && userEmail.equals(application.getApplicantEmail())) {
                                callback.onSuccess(true);
                                return;
                            }
                        }
                        callback.onSuccess(false);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onFailure(error.getMessage());
                    }
                });
    }

    public void isUserAccepted(String jobId, String userEmail, ResultCallback<Boolean> callback) {
        getDatabaseReference().orderByChild(JOB_ID).equalTo(jobId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot applicationSnapshot : snapshot.getChildren()) {
                            Application application = applicationSnapshot.getValue(Application.class);
                            if (application != null && userEmail.equals(application.getApplicantEmail())
                                    && application.getStatus() == ApplicationStatus.ACCEPTED) {
                                callback.onSuccess(true);
                                return;
                            }
                        }
                        callback.onSuccess(false);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onFailure(error.getMessage());
                    }
                });
    }

    public void getApplicationsByJobId(String jobId, ResultCallback<List<Application>> callback) {
        getDatabaseReference().orderByChild(JOB_ID).equalTo(jobId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Application> applications = new ArrayList<>();

                        for (DataSnapshot snap : snapshot.getChildren()) {
                            Application app = snap.getValue(Application.class);
                            if (app != null &&
                                    jobId.equals(app.getJobId()) &&
                                    app.getStatus() == ApplicationStatus.APPLIED) {

                                applications.add(app);
                            }
                        }

                        callback.onSuccess(applications);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onFailure(error.getMessage());
                    }
                });
    }

    public void getApplicationsByEmail(String email, ResultCallback<List<Application>> callback) {
        getDatabaseReference().orderByChild("applicantEmail").equalTo(email)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Application> applications = new ArrayList<>();

                        for (DataSnapshot snap : snapshot.getChildren()) {
                            Application app = snap.getValue(Application.class);
                            if (app != null &&
                                    email.equals(app.getApplicantEmail())) {

                                applications.add(app);
                            }
                        }

                        callback.onSuccess(applications);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onFailure(error.getMessage());
                    }
                });
    }
}
