package com.example.group10.ui;

import static com.example.group10.config.AppConstants.APPLICATION_DECLINED;
import static com.example.group10.config.AppConstants.APPLICATION_PENDING;
import static com.example.group10.config.AppConstants.APPLY_NOW_BUTTON;
import static com.example.group10.config.AppConstants.JOB_ID_KEY;
import static com.example.group10.config.AppConstants.MARK_AS_COMPLETE;
import static com.example.group10.config.AppConstants.PAID_BUTTON;
import static com.example.group10.config.AppConstants.PAY_BUTTON;
import static com.example.group10.config.AppConstants.PAY_PENDING;
import static com.example.group10.config.AppConstants.PENDING_BUTTON;
import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;
import static com.example.group10.config.AppConstants.VIEW_APPLICATIONS_BUTTON;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;


import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group10.R;
import com.example.group10.crud.ApplicationCRUD;
import com.example.group10.crud.JobCRUD;
import com.example.group10.models.Job;
import com.example.group10.models.JobStatus;
import com.example.group10.services.JobService;
import com.example.group10.util.ResultCallback;
import com.google.android.gms.maps.model.LatLng;

import java.util.List;
import java.util.Locale;

public class JobDetailActivity extends AppCompatActivity {

    private JobService jobService;
    private Job job;
    private String jobId;
    private String userEmail;
    private boolean isEmployee;
    private boolean applied = false;
    private boolean jobLoaded = false;
    private boolean appliedLoaded = false;

    private String errorPrefix = "Error: ";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_detail);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_job_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.job_detail_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        jobService = new JobService(new JobCRUD());

        userEmail = getIntent().getStringExtra(USER_EMAIL_KEY);
        isEmployee = getIntent().getBooleanExtra("IS_EMPLOYEE", false);

        // Get jobId from intent
        jobId = getIntent().getStringExtra(JOB_ID_KEY);
        if (jobId == null || jobId.isEmpty()) {
            showJobNotFound();
            return;
        }

        setUpBackButton();
        setupLogoutButton();
        loadJobDetails(jobId);

        // Check if user has applied to this job, set up page accordingly
        checkIfUserApplied();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void loadJobDetails(String jobId) {
        jobService.getJob(jobId, new ResultCallback<>() {
            @Override
            public void onSuccess(Job result) {
                job = result;
                jobLoaded = true;
                tryDisplayJobDetails();
            }

            @Override
            public void onFailure(String errorMessage) {
                showJobNotFound();
            }
        });
    }

    private void checkIfUserApplied() {
        new ApplicationCRUD().hasUserApplied(jobId, userEmail, new ResultCallback<>() {
            @Override
            public void onSuccess(Boolean hasApplied) {
                applied = hasApplied;
                appliedLoaded = true;
                tryDisplayJobDetails();
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(JobDetailActivity.this, errorPrefix + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void tryDisplayJobDetails() {
        if (jobLoaded && appliedLoaded) {
            displayJobDetails();
        }
    }

    private void displayJobDetails() {
        TextView titleView = findViewById(R.id.jobTitle);
        TextView descView = findViewById(R.id.jobDescription);
        TextView categoryView = findViewById(R.id.jobCategory);
        TextView locationView = findViewById(R.id.jobLocation);
        Button actionButton = findViewById(R.id.actionButton);

        titleView.setText(job.getTitle());
        descView.setText(job.getDescription());
        categoryView.setText(job.getCategory() != null ? job.getCategory().toString() : "N/A");

        LatLng jobLatLng;
        // Show address if available, otherwise show lat/lng if available
        if (job.getLocation() != null && !job.getLocation().isEmpty()) {
            jobLatLng = job.getLatLng();
            getAddressFromLatLng(jobLatLng, new ResultCallback<>() {
                @Override
                public void onSuccess(String address) {
                    locationView.setText(address);
                }

                @Override
                public void onFailure(String errorMessage) {
                    locationView.setText(jobLatLng.toString());
                }
            });
        } else {
            locationView.setText("N/A");
        }

        if (isEmployee) {
            new ApplicationCRUD().isUserAccepted(jobId, userEmail, new ResultCallback<>() {
                @Override
                public void onSuccess(Boolean isAccepted) {
                    // if the job was completed, but your application was not accepted, display application declined
                    if (Boolean.FALSE.equals(isAccepted) && ((job.getStatus()==JobStatus.COMPLETED) || (job.getStatus()==JobStatus.FILLED) || (job.getStatus()==JobStatus.PAID))) {
                        actionButton.setText(APPLICATION_DECLINED);
                        actionButton.setEnabled(false);
                    } else if (Boolean.TRUE.equals(isAccepted) && !(job.getStatus()==JobStatus.COMPLETED || job.getStatus()==JobStatus.PAID)) {
                        actionButton.setText(MARK_AS_COMPLETE);
                        actionButton.setOnClickListener(v -> handleMarkAsCompleteButtonClick());
                    } else if (Boolean.TRUE.equals(isAccepted) && (job.getStatus()==JobStatus.COMPLETED)) {
                        actionButton.setText(PAY_PENDING);
                        actionButton.setEnabled(false);
                    } else {
                        if (applied) {
                            actionButton.setText(APPLICATION_PENDING);
                            actionButton.setEnabled(false);
                        } else {
                            actionButton.setText(APPLY_NOW_BUTTON);
                            actionButton.setOnClickListener(v -> handleApplyButtonClick());
                        }
                    }
                }

                @Override
                public void onFailure(String errorMessage) {
                    Toast.makeText(JobDetailActivity.this, errorPrefix + errorMessage, Toast.LENGTH_LONG).show();
                }
            });
        } else {
            if (job.getStatus() == JobStatus.PAID) {
                actionButton.setText(PAID_BUTTON);
                actionButton.setEnabled(false);
            } else if (job.getStatus() == JobStatus.FILLED) {
                actionButton.setText(PENDING_BUTTON);
                actionButton.setEnabled(false);
            } else if (job.getStatus() == JobStatus.COMPLETED) {
                actionButton.setText(PAY_BUTTON);
                actionButton.setOnClickListener(v -> handlePayButtonClick());
            } else {
                actionButton.setText(VIEW_APPLICATIONS_BUTTON);
                actionButton.setOnClickListener(v -> handleViewApplicationsButtonClick());
            }
        }
    }

    private void handleMarkAsCompleteButtonClick() {
        new JobCRUD().getJob(jobId, new ResultCallback<>() {
            @Override
            public void onSuccess(Job result) {
                result.setStatus(JobStatus.COMPLETED);
                new JobCRUD().updateJob(result, new ResultCallback<>() {
                    @Override
                    public void onSuccess(Job result) {
                        Toast.makeText(JobDetailActivity.this,
                                "Successfully completed the job!", Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        Toast.makeText(JobDetailActivity.this,
                                "Failed to update job status", Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(JobDetailActivity.this, errorPrefix + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void handleApplyButtonClick() {
        Intent intent = new Intent(JobDetailActivity.this, JobApplicationActivity.class);
        intent.putExtra(JOB_ID_KEY, jobId);
        intent.putExtra(USER_EMAIL_KEY, userEmail);
        startActivity(intent);
    }

    private void handleViewApplicationsButtonClick() {
        Intent intent = new Intent(JobDetailActivity.this, SelectApplicationActivity.class);
        intent.putExtra(JOB_ID_KEY, jobId);
        intent.putExtra(USER_EMAIL_KEY, userEmail);
        startActivity(intent);
    }

    private void handlePayButtonClick() {
        Intent intent = new Intent(JobDetailActivity.this, PayPalLaunchActivity.class);
        intent.putExtra(JOB_ID_KEY, jobId);
        intent.putExtra(USER_EMAIL_KEY, userEmail);
        startActivity(intent);
    }

    private void getAddressFromLatLng(LatLng latLng, ResultCallback<String> callback) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1, new Geocoder.GeocodeListener() {
                @Override
                public void onGeocode(@NonNull List<Address> addresses) {
                    if (!addresses.isEmpty()) {
                        Address address = addresses.get(0);
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i <= address.getMaxAddressLineIndex(); i++) {
                            sb.append(address.getAddressLine(i));
                            if (i != address.getMaxAddressLineIndex()) sb.append(", ");
                        }
                        callback.onSuccess(sb.toString());
                    } else {
                        // Empty result fallback
                        callback.onSuccess(latLng.toString());
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    // Error fallback
                    callback.onSuccess(latLng.toString());
                }
            });
        }
    }

    private void showJobNotFound() {
        setContentView(R.layout.activity_job_not_found);
        Button returnButton = findViewById(R.id.returnToListButton);
        if (isEmployee) {
            returnButton.setOnClickListener(v -> navigateToEmployeeDashboard());
        } else {
            returnButton.setOnClickListener(v -> navigateToEmployerDashboard());
        }
    }

    private void navigateToEmployeeDashboard(){
        Intent intent = new Intent(JobDetailActivity.this, EmployeeDashboardActivity.class);
        intent.putExtra(USER_EMAIL_KEY, userEmail);
        startActivity(intent);
        finish();
    }

    private void navigateToEmployerDashboard(){
        Intent intent = new Intent(JobDetailActivity.this, ReviewApplicationsActivity.class);
        intent.putExtra(USER_EMAIL_KEY, userEmail);
        startActivity(intent);
        finish();
    }

    private void setUpBackButton() {
        Button backButton = findViewById(R.id.backButtonJobDetails);
        if (isEmployee) {
            backButton.setOnClickListener(v -> navigateToEmployeeDashboard());
        } else {
            backButton.setOnClickListener(v -> navigateToEmployerDashboard());
        }
    }

    private void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.details_logout);
        loginButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(JobDetailActivity.this, MainActivity.class);
            JobDetailActivity.this.startActivity(myIntent);
            finish();
        });
    }
}
