package com.example.group10.ui;

import static com.example.group10.config.AppConstants.ALREADY_APPLIED;

import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.group10.R;
import com.example.group10.crud.ApplicationCRUD;
import com.example.group10.crud.JobCRUD;
import com.example.group10.models.Job;
import com.example.group10.models.JobStatus;
import com.example.group10.services.JobService;
import com.example.group10.util.ResultCallback;
import com.google.android.gms.maps.model.LatLng;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class JobDetailActivity extends AppCompatActivity {

    private JobService jobService;
    private Job job;
    private String jobId;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_arrow_back);
        }
        
        // Add click listener for back button
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        
        // Setup fallback back button
        ImageButton fallbackBackButton = findViewById(R.id.backButton);
        fallbackBackButton.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        
        // Show fallback button if toolbar navigation doesn't work
        if (getSupportActionBar() == null || !getSupportActionBar().isShowing()) {
            fallbackBackButton.setVisibility(View.VISIBLE);
        }

        jobService = new JobService(new JobCRUD());

        // Get jobId from intent
        jobId = getIntent().getStringExtra("JOB_ID");
        if (jobId == null || jobId.isEmpty()) {
            showJobNotFound();
            return;
        }

        userEmail = getIntent().getStringExtra(USER_EMAIL_KEY);

        loadJobDetails(jobId);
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
        jobService.getJob(jobId, new ResultCallback<Job>() {
            @Override
            public void onSuccess(Job result) {
                job = result;
                displayJobDetails();
            }

            @Override
            public void onFailure(String errorMessage) {
                showJobNotFound();
            }
        });
    }

    private void displayJobDetails() {
        TextView titleView = findViewById(R.id.jobTitle);
        TextView descView = findViewById(R.id.jobDescription);
        TextView categoryView = findViewById(R.id.jobCategory);
        TextView locationView = findViewById(R.id.jobLocation);
        TextView statusBanner = findViewById(R.id.jobStatusBanner);
        Button applyButton = findViewById(R.id.applyNowButton);

        titleView.setText(job.getTitle());
        descView.setText(job.getDescription());
        categoryView.setText(job.getCategory() != null ? job.getCategory().toString() : "N/A");

        LatLng jobLatLng;
        // Show address if available, otherwise show lat/lng if available
        if (job.getLocation() != null && !job.getLocation().isEmpty()) {
            jobLatLng = job.getLatLng();
            getAddressFromLatLng(jobLatLng, new ResultCallback<String>() {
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

        // Show status banner if job is not hiring
        if (job.getStatus() != JobStatus.HIRING) {
            statusBanner.setVisibility(View.VISIBLE);
            statusBanner.setText("This position is closed");
            applyButton.setEnabled(false);
        } else {
            statusBanner.setVisibility(View.GONE);
            applyButton.setEnabled(true);
        }

        applyButton.setOnClickListener(v -> handleApplyButtonClick(applyButton));
    }

    private void handleApplyButtonClick(Button applyButton) {
        new ApplicationCRUD().hasUserApplied(jobId, userEmail, new ResultCallback<>() {
            @Override
            public void onSuccess(Boolean hasApplied) {
                if (Boolean.TRUE.equals(hasApplied)) {
                    Toast.makeText(JobDetailActivity.this, ALREADY_APPLIED, Toast.LENGTH_LONG).show();
                    applyButton.setEnabled(false);
                } else {
                    Intent intent = new Intent(JobDetailActivity.this, JobApplicationActivity.class);
                    intent.putExtra("JOB_ID", jobId);
                    intent.putExtra(USER_EMAIL_KEY, userEmail);
                    startActivity(intent);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(JobDetailActivity.this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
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
        returnButton.setOnClickListener(v -> finish());
    }
} 