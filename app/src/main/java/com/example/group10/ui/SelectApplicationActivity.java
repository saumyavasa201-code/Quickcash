package com.example.group10.ui;

import static com.example.group10.config.AppConstants.JOB_ID_KEY;
import static com.example.group10.config.AppConstants.NO_APPLICATION_POSTED;
import static com.example.group10.config.AppConstants.NO_APPLICATION_SELECTED;
import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;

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
import com.example.group10.models.Application;
import com.example.group10.services.ApplicationService;
import com.example.group10.util.ResultCallback;

import java.util.ArrayList;
import java.util.List;

public class SelectApplicationActivity extends AppCompatActivity {

    private String userEmail;
    private String selectedJobId;
    private Button reviewApplicationButton;
    private Spinner applicationSpinner;
    private ArrayAdapter<String> applicationAdapter;
    private List<Application> applicationList = new ArrayList<>();
    private ApplicationService applicationService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_select_application);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        userEmail = getIntent().getStringExtra(USER_EMAIL_KEY);
        selectedJobId = getIntent().getStringExtra(JOB_ID_KEY);
        reviewApplicationButton = findViewById(R.id.reviewApplicationDetailsButton);
        applicationSpinner = findViewById(R.id.applicationSpinner);

        applicationService = ApplicationService.getInstance();
        if(selectedJobId != null){
            loadApplicationsForJob(selectedJobId);
        }
        setupNextPageButton();
        setupLogoutButton();
        setupBackButton();
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.select_application_logout);
        loginButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(SelectApplicationActivity.this, MainActivity.class);
            SelectApplicationActivity.this.startActivity(myIntent);
            finish();
        });
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonSelectApplication);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(SelectApplicationActivity.this, ReviewApplicationsActivity.class);
            myIntent.putExtra(USER_EMAIL_KEY, userEmail);
            SelectApplicationActivity.this.startActivity(myIntent);
            finish();
        });
    }

    protected void setStatusMessage(String message) {
        TextView statusLabel = findViewById(R.id.statusLabelSelectApplication);
        statusLabel.setText(message.trim());
    }

    private void loadApplicationsForJob(String jobId) {
        applicationService.getApplicationsByJobId(jobId, new ResultCallback<>() {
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
                    displayItems.add(app.getApplicantEmail() + " - " + app.getSubjectLine());
                }

                applicationAdapter = new ArrayAdapter<>(SelectApplicationActivity.this,
                        android.R.layout.simple_spinner_item, displayItems);
                applicationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                applicationSpinner.setAdapter(applicationAdapter);
                applicationSpinner.setEnabled(true);
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(SelectApplicationActivity.this,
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
            moveToNextPage(selectedApp);
        });
    }

    protected void moveToNextPage(Application application) {
        Intent intent = new Intent(SelectApplicationActivity.this, ApplicationDetailsActivity.class);
        intent.putExtra(USER_EMAIL_KEY, userEmail);
        intent.putExtra("selectedJobId", selectedJobId);
        intent.putExtra("applicationId", application.getApplicationId());
        intent.putExtra("subjectLine", application.getSubjectLine());
        intent.putExtra("coverLetter", application.getMessage());
        intent.putExtra("applicantEmail", application.getApplicantEmail());
        startActivity(intent);
        finish();
    }
}
