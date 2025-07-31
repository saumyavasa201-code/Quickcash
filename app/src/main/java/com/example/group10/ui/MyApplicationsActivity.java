package com.example.group10.ui;

import static com.example.group10.config.AppConstants.NO_APPLICATION_POSTED;
import static com.example.group10.config.AppConstants.NO_APPLICATION_SELECTED;
import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group10.R;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.example.group10.crud.ApplicationCRUD;
import com.example.group10.crud.JobCRUD;
import com.example.group10.models.Application;
import com.example.group10.models.Job;
import com.example.group10.services.ApplicationService;
import com.example.group10.services.JobService;
import com.example.group10.util.ResultCallback;

import java.util.ArrayList;
import java.util.List;

public class MyApplicationsActivity extends AppCompatActivity {

    private String userEmail;
    private Button reviewApplicationButton;
    private Spinner applicationSpinner;
    private ArrayAdapter<String> applicationAdapter;
    private List<Application> applicationList = new ArrayList<>();
    private ApplicationService applicationService;
    private JobService jobService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_applications);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        userEmail = getIntent().getStringExtra(USER_EMAIL_KEY);
        reviewApplicationButton = findViewById(R.id.reviewApplicationDetailsButton);
        applicationSpinner = findViewById(R.id.applicationSpinner);

        applicationService = new ApplicationService(new ApplicationCRUD());
        jobService = new JobService(new JobCRUD());
        if(userEmail != null){
            loadApplicationsForEmployee(userEmail);
        }
        setupNextPageButton();
        setupLogoutButton();
        setupBackButton();
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.select_application_logout);
        loginButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(MyApplicationsActivity.this, MainActivity.class);
            MyApplicationsActivity.this.startActivity(myIntent);
            finish();
        });
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonSelectApplication);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(MyApplicationsActivity.this, EmployeeDashboardActivity.class);
            myIntent.putExtra(USER_EMAIL_KEY, userEmail);
            MyApplicationsActivity.this.startActivity(myIntent);
            finish();
        });
    }

    protected void setStatusMessage(String message) {
        TextView statusLabel = findViewById(R.id.statusLabelSelectApplication);
        statusLabel.setText(message.trim());
    }

    private void loadApplicationsForEmployee(String userEmail) {
        applicationService.getApplicationsByEmail(userEmail, new ResultCallback<>() {
            @Override
            public void onSuccess(List<Application> applications) {
                applicationList = applications;

                if (applications.isEmpty()) {
                    applicationSpinner.setEnabled(false);
                    reviewApplicationButton.setEnabled(false);
                    setStatusMessage(NO_APPLICATION_POSTED);
                    return;
                }

                List<String> displayItems = new ArrayList<>();
                displayItems.add("Select an application...");
                for (Application app : applications) {
                    new JobService(new JobCRUD()).getJob(app.getJobId(), new ResultCallback<Job>() {
                        @Override
                        public void onSuccess(Job result) {
                            displayItems.add(result.getTitle() + " - " + result.getStatus());
                        }
                        @Override
                        public void onFailure(String errorMessage) {
                            Toast.makeText(MyApplicationsActivity.this,
                                    "Failed to find corresponding job", Toast.LENGTH_LONG).show();
                        }
                    });
                }

                applicationAdapter = new ArrayAdapter<>(MyApplicationsActivity.this,
                        android.R.layout.simple_spinner_item, displayItems);
                applicationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                applicationSpinner.setAdapter(applicationAdapter);
                applicationSpinner.setEnabled(true);
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(MyApplicationsActivity.this,
                        "Failed to load applications", Toast.LENGTH_LONG).show();
            }
        });
    }

    public void setupNextPageButton() {
        Button viewApplicationsButton = findViewById(R.id.reviewApplicationDetailsButton);
        viewApplicationsButton.setOnClickListener(v -> {
            int selectedIndex = applicationSpinner.getSelectedItemPosition();

            if (selectedIndex == 0 || applicationList.isEmpty()) {
                setStatusMessage(NO_APPLICATION_SELECTED);
                return;
            }

            Application selectedApp = applicationList.get(selectedIndex - 1);
            jobService.getJob(selectedApp.getJobId(), new ResultCallback<Job>() {
                @Override
                public void onSuccess(Job result) {
                    Job selectedApplicationJob =result;
                    moveToNextPage(selectedApplicationJob);
                }

                @Override
                public void onFailure(String errorMessage) {
                    Toast.makeText(MyApplicationsActivity.this,
                            "Selected Application's parent job not found", Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    protected void moveToNextPage(Job selectedJob) {
        Intent intent = new Intent(MyApplicationsActivity.this, JobDetailActivity.class);
        intent.putExtra("JOB_ID", selectedJob.getId());
        intent.putExtra(USER_EMAIL_KEY, userEmail);
        intent.putExtra("IS_EMPLOYEE", true);
        startActivity(intent);
        finish();
    }
}
