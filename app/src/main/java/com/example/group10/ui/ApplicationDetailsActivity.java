package com.example.group10.ui;

import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group10.R;
import com.example.group10.crud.ApplicationCRUD;
import com.example.group10.crud.JobCRUD;
import com.example.group10.models.Application;
import com.example.group10.models.ApplicationStatus;
import com.example.group10.models.Job;
import com.example.group10.models.JobStatus;
import com.example.group10.services.ApplicationService;
import com.example.group10.services.JobService;
import com.example.group10.util.ResultCallback;

public class ApplicationDetailsActivity extends AppCompatActivity {

    private String userEmail;
    private String selectedJobId;
    private String applicationId;
    private String subjectLine;
    private String applicantEmail;
    private String coverLetter;
    private ApplicationService applicationService;
    private JobService jobService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_application_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        userEmail = getIntent().getStringExtra(USER_EMAIL_KEY);
        selectedJobId = getIntent().getStringExtra("selectedJobId");
        applicationId = getIntent().getStringExtra("applicationId");
        subjectLine = getIntent().getStringExtra("subjectLine");
        coverLetter = getIntent().getStringExtra("coverLetter");
        applicantEmail = getIntent().getStringExtra("applicantEmail");

        applicationService = new ApplicationService(new ApplicationCRUD());
        jobService = new JobService(new JobCRUD());

        setupStatusButtons();
        setupLogoutButton();
        setupBackButton();
        showApplicationDetails();
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.application_details_logout);
        loginButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(ApplicationDetailsActivity.this, MainActivity.class);
            ApplicationDetailsActivity.this.startActivity(myIntent);
            finish();
        });
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonApplicationDetails);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(ApplicationDetailsActivity.this, SelectApplicationActivity.class);
            myIntent.putExtra(USER_EMAIL_KEY, userEmail);
            myIntent.putExtra("JOB_ID", selectedJobId);
            ApplicationDetailsActivity.this.startActivity(myIntent);
            finish();
        });
    }

    public void showApplicationDetails() {
        TextView applicationTitleView = findViewById(R.id.userApplicationReviewText);
        TextView subjectLineView = findViewById(R.id.subjectLineReviewText);
        TextView coverLetterView = findViewById(R.id.coverLetterReviewText);

        applicationTitleView.setText(applicationTitleGenerator(applicantEmail));
        subjectLineView.setText(subjectLine);
        coverLetterView.setText(coverLetter);
    }

    public String applicationTitleGenerator(String email) {
        return "Application sent by " + email;
    }

    public void setupStatusButtons() {
        Button acceptApplicationButton = findViewById(R.id.acceptApplicationButton);
        Button declineApplicationButton = findViewById(R.id.declineApplicationButton);

        acceptApplicationButton.setOnClickListener(v -> updateApplicationStatus(ApplicationStatus.ACCEPTED, "Application accepted"));

        declineApplicationButton.setOnClickListener(v -> updateApplicationStatus(ApplicationStatus.DECLINED, "Application declined"));
    }

    private void updateApplicationStatus(ApplicationStatus status, String toastText) {
        applicationService.getApplication(applicationId, new ResultCallback<>() {
            @Override
            public void onSuccess(Application application) {
                application.setStatus(status);
                applicationService.updateApplication(application, new ResultCallback<>() {
                    @Override
                    public void onSuccess(Application updatedApp) {
                        if (status == ApplicationStatus.ACCEPTED) {
                            markJobAsFilled();
                        }
                        Toast.makeText(ApplicationDetailsActivity.this, toastText, Toast.LENGTH_LONG).show();
                        moveToNextPage();
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        Toast.makeText(ApplicationDetailsActivity.this,
                                "Failed to update status: " + errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(ApplicationDetailsActivity.this,
                        "Failed to load application: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void markJobAsFilled() {
        jobService.getJob(selectedJobId, new ResultCallback<>() {
            @Override
            public void onSuccess(Job job) {
                job.setStatus(JobStatus.FILLED);
                jobService.updateJob(job, new ResultCallback<>() {
                    @Override
                    public void onSuccess(Job updatedJob) {
                        Toast.makeText(ApplicationDetailsActivity.this, "Job marked as FILLED", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        Toast.makeText(ApplicationDetailsActivity.this, "Failed to update job status: " + errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(ApplicationDetailsActivity.this, "Failed to load job: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    protected void moveToNextPage() {
        Intent intent = new Intent(ApplicationDetailsActivity.this, ReviewApplicationsActivity.class);
        intent.putExtra(USER_EMAIL_KEY, userEmail);
        startActivity(intent);
        finish();
    }
}
