package com.example.group10.ui;

import static com.example.group10.config.AppConstants.NO_JOBS_POSTED;
import static com.example.group10.config.AppConstants.NO_JOB_SELECTED;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group10.R;
import com.example.group10.crud.JobCRUD;
import com.example.group10.models.Job;
import com.example.group10.services.JobService;
import com.example.group10.util.ResultCallback;

import java.util.ArrayList;
import java.util.List;

public class ReviewApplicationsActivity extends AppCompatActivity {

    private String userEmail;
    private Button viewApplicationsButton;
    private Spinner jobSpinner;
    private JobService jobService;
    private List<Job> jobList = new ArrayList<>();
    private ArrayAdapter<String> jobAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_review_applications);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        userEmail = getIntent().getStringExtra("userEmail");

        viewApplicationsButton = findViewById(R.id.viewApplicationsButton);
        jobSpinner = findViewById(R.id.jobSpinner);
        JobCRUD jobCRUD = new JobCRUD();
        jobService = new JobService(jobCRUD);

        loadOpenJobsIntoSpinner();
        setupNextPageButton();
        setupLogoutButton();
        setupBackButton();
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.dashboard_logout_3);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(ReviewApplicationsActivity.this, MainActivity.class);
                ReviewApplicationsActivity.this.startActivity(myIntent);
                finish();
            }
        });
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonReviewApplications);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(ReviewApplicationsActivity.this, EmployerDashboardActivity.class);
            myIntent.putExtra("userEmail", userEmail);
            ReviewApplicationsActivity.this.startActivity(myIntent);
            finish();
        });
    }

    protected void setStatusMessage(String message) {
        TextView statusLabel = findViewById(R.id.statusLabelReviewApplications);
        statusLabel.setText(message.trim());
    }

    private void loadOpenJobsIntoSpinner() {
        jobService.getOpenJobsByEmployer(userEmail, new ResultCallback<>() {
            @Override
            public void onSuccess(List<Job> jobs) {
                jobList = jobs;

                if (jobList == null || jobList.isEmpty()) {
                    jobSpinner.setEnabled(false);
                    viewApplicationsButton.setEnabled(false);
                    setStatusMessage(NO_JOBS_POSTED);
                    return;
                }

                List<String> jobTitles = new ArrayList<>();
                jobTitles.add("Select a job...");
                for (Job job : jobs) {
                    jobTitles.add(job.getTitle());
                }

                jobAdapter = new ArrayAdapter<>(ReviewApplicationsActivity.this,
                        android.R.layout.simple_spinner_item, jobTitles);
                jobAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                jobSpinner.setAdapter(jobAdapter);
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(ReviewApplicationsActivity.this,
                        "Failed to load jobs", Toast.LENGTH_LONG).show();
            }
        });
    }

    public void setupNextPageButton() {
        viewApplicationsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int selectedIndex = jobSpinner.getSelectedItemPosition();

                if (selectedIndex == 0) {
                    setStatusMessage(NO_JOB_SELECTED);
                    return;
                }

                Job selectedJob = jobList.get(selectedIndex - 1);
                moveToNextPage(selectedJob);
            }
        });
    }

    protected void moveToNextPage(Job selectedJob) {
        Intent intent = new Intent(ReviewApplicationsActivity.this, SelectApplicationActivity.class);
        intent.putExtra("selectedJobId", selectedJob.getId());
        intent.putExtra("userEmail", userEmail);
        startActivity(intent);
        finish();
    }
}
