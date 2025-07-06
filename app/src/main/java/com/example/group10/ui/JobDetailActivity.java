package com.example.group10.ui;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.group10.R;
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
    private LatLng jobLatLng;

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
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        
        // Setup fallback back button
        ImageButton fallbackBackButton = findViewById(R.id.backButton);
        fallbackBackButton.setOnClickListener(v -> onBackPressed());
        
        // Show fallback button if toolbar navigation doesn't work
        if (getSupportActionBar() == null || !getSupportActionBar().isShowing()) {
            fallbackBackButton.setVisibility(View.VISIBLE);
        }

        jobService = new JobService(new JobCRUD());

        // Get jobId from intent
        jobId = getIntent().getStringExtra("JOB_ID");
        if (jobId == null) {
            showJobNotFound();
            return;
        }

        loadJobDetails(jobId);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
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

        // Show human-readable address if possible
        if (job.getLocation() != null) {
            jobLatLng = new LatLng(job.getLatitude(), job.getLongitude());
            String address = getAddressFromLatLng(jobLatLng);
            locationView.setText(address != null ? address : jobLatLng.toString());
        } else {
            locationView.setText("N/A");
        }

        // Show status banner if job is not open
        if (job.getStatus() != JobStatus.OPEN) {
            statusBanner.setVisibility(View.VISIBLE);
            statusBanner.setText("This position is closed");
            applyButton.setEnabled(false);
        } else {
            statusBanner.setVisibility(View.GONE);
            applyButton.setEnabled(true);
        }

        applyButton.setOnClickListener(v -> {
            if (job.getStatus() == JobStatus.OPEN) {
                Intent intent = new Intent(JobDetailActivity.this, JobApplicationActivity.class);
                intent.putExtra("JOB_ID", jobId);
                startActivity(intent);
            }
        });
    }

    private String getAddressFromLatLng(LatLng latLng) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i <= address.getMaxAddressLineIndex(); i++) {
                    sb.append(address.getAddressLine(i));
                    if (i != address.getMaxAddressLineIndex()) sb.append(", ");
                }
                return sb.toString();
            }
        } catch (IOException e) {
            // log or show a toast
        }
        return null;
    }

    private void showJobNotFound() {
        setContentView(R.layout.activity_job_not_found);
        Button returnButton = findViewById(R.id.returnToListButton);
        returnButton.setOnClickListener(v -> finish());
    }
} 