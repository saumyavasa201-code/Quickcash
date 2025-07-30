package com.example.group10.ui;

import static com.example.group10.config.AppConstants.NO_JOBS_POSTED;
import static com.example.group10.config.AppConstants.NO_JOB_SELECTED;
import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;

import android.content.Intent;
import android.os.Bundle;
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
    private Button viewDetailsButton;
    private Spinner jobSpinner;
    private List<Job> jobList = new ArrayList<>();
    private ArrayAdapter<String> jobAdapter;
    private JobService jobService;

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

        userEmail = getIntent().getStringExtra(USER_EMAIL_KEY);
        viewDetailsButton = findViewById(R.id.viewDetailsButton);
        jobSpinner = findViewById(R.id.jobSpinner);

        jobService = new JobService(new JobCRUD());

        loadJobsIntoSpinner();
        setupNextPageButton();
        setupLogoutButton();
        setupCreateJobNavigation();
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.job_postings_logout);
        loginButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(ReviewApplicationsActivity.this, MainActivity.class);
            ReviewApplicationsActivity.this.startActivity(myIntent);
            finish();
        });
    }

    public void setupCreateJobNavigation() {
        TextView backButton = findViewById(R.id.create_job_button);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(ReviewApplicationsActivity.this, CreateJobPostingActivity.class);
            myIntent.putExtra(USER_EMAIL_KEY, userEmail);
            ReviewApplicationsActivity.this.startActivity(myIntent);
            finish();
        });
    }

    protected void setStatusMessage(String message) {
        TextView statusLabel = findViewById(R.id.statusLabelReviewApplications);
        statusLabel.setText(message.trim());
    }

    private void loadJobsIntoSpinner() {
        jobService.getAllJobsByEmployer(userEmail, new ResultCallback<>() {
            @Override
            public void onSuccess(List<Job> jobs) {
                jobList = jobs;

                if (jobList == null || jobList.isEmpty()) {
                    jobSpinner.setEnabled(false);
                    viewDetailsButton.setEnabled(false);
                    setStatusMessage(NO_JOBS_POSTED);
                    return;
                }

                List<String> jobTitles = new ArrayList<>();
                jobTitles.add("Select a job...");
                for (Job job : jobs) {
                    String statusText = (job.getStatus() != null) ? job.getStatus().name() : "UNKNOWN";
                    String displayText = job.getTitle() + " - " + statusText;
                    jobTitles.add(displayText);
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
        viewDetailsButton.setOnClickListener(v -> {
            int selectedIndex = jobSpinner.getSelectedItemPosition();

            if (selectedIndex == 0) {
                setStatusMessage(NO_JOB_SELECTED);
                return;
            }

            Job selectedJob = jobList.get(selectedIndex - 1);
            moveToNextPage(selectedJob);
        });
    }

    protected void moveToNextPage(Job selectedJob) {
        Intent intent = new Intent(ReviewApplicationsActivity.this, JobDetailActivity.class);
        intent.putExtra("JOB_ID", selectedJob.getId());
        intent.putExtra(USER_EMAIL_KEY, userEmail);
        startActivity(intent);
        finish();
    }
}
