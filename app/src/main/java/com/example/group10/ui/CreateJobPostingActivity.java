package com.example.group10.ui;

import static com.example.group10.config.AppConstants.JOB_POSTING_SUCCESS;
import static com.example.group10.config.AppConstants.JOB_TITLE_EMPTY;
import static com.example.group10.config.AppConstants.JOB_DESCRIPTION_EMPTY;
import static com.example.group10.config.AppConstants.JOB_LOCATION_EMPTY;
import static com.example.group10.config.AppConstants.JOB_CATEGORY_NOT_SELECTED;

import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.location.Address;
import android.location.Geocoder;
import android.widget.Toast;


import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group10.R;
import com.example.group10.validator.CredentialValidator;
import com.example.group10.crud.JobCRUD;
import com.example.group10.models.Job;
import com.example.group10.models.JobCategory;
import com.example.group10.models.JobStatus;
import com.example.group10.services.JobService;
import com.example.group10.util.ResultCallback;
import java.io.IOException;
import java.util.List;

public class CreateJobPostingActivity extends AppCompatActivity {
    CredentialValidator credentialValidator = new CredentialValidator();
    String userEmail;
    JobService jobService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_job_posting);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupLogoutButton();
        setupBackButton();
        loadCategorySpinner();
        userEmail = getIntent().getStringExtra(USER_EMAIL_KEY);
        jobService = new JobService(new JobCRUD());

        setupPostJobButton();
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.dashboard_logout_2);
        loginButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(CreateJobPostingActivity.this, MainActivity.class);
            CreateJobPostingActivity.this.startActivity(myIntent);
            finish();
        });
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonPostJob);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(CreateJobPostingActivity.this, EmployerDashboardActivity.class);
            myIntent.putExtra(USER_EMAIL_KEY, userEmail);
            CreateJobPostingActivity.this.startActivity(myIntent);
            finish();
        });
    }

    public void loadCategorySpinner(){
        Spinner categorySpinner = (Spinner) findViewById(R.id.jobCategorySpinner);
        String[] categories = new String[12];
        categories[0] = "";
        categories[1] = "Technology";
        categories[2] = "Finance";
        categories[3] = "Marketing";
        categories[4] = "Business";
        categories[5] = "Healthcare";
        categories[6] = "Education";
        categories[7] = "Engineering";
        categories[8] = "Legal";
        categories[9] = "Construction";
        categories[10] = "Retail";
        categories[11] = "Transportation";
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);
    }

    protected String getJobTitle() {
        EditText jobTitle = findViewById(R.id.enterJobTitleEditText);
        return jobTitle.getText().toString().trim();
    }

    protected String getJobDescription() {
        EditText jobDescription = findViewById(R.id.jobDescriptionEditText);
        return jobDescription.getText().toString().trim();
    }

    protected String getJobLocation() {
        EditText jobLocation = findViewById(R.id.enterLocationEditText);
        return jobLocation.getText().toString().trim();
    }

    protected String getCategorySpinner() {
        Spinner categorySpinner = findViewById(R.id.jobCategorySpinner);
        return categorySpinner.getSelectedItem().toString().trim();
    }
    private String validateJobTitle(String jobTitle){
        if(jobTitle.isEmpty() || !credentialValidator.isValidJobTitle(jobTitle)){
            return JOB_TITLE_EMPTY;
        }
        return "";
    }
    private String validateJobDescription(String jobDescription){
        if(jobDescription.isEmpty() || !credentialValidator.isValidJobDescription(jobDescription)){
            return JOB_DESCRIPTION_EMPTY;
        }
        return "";
    }

    private String validateLocation(String location){
        if(location.isEmpty() || !credentialValidator.isValidLocation(location)){
            return JOB_LOCATION_EMPTY;
        }
        return "";
    }

    private String validateCategory(String category){
        if(category==null||category.trim().isEmpty()){
            return JOB_CATEGORY_NOT_SELECTED;
        }
    return "";
    }
    private String validateFields(){
        String error;
        error = validateJobTitle(getJobTitle());
        if (!error.isEmpty()) return error;
        error = validateJobDescription(getJobDescription());
        if (!error.isEmpty()) return error;
        error = validateLocation(getJobLocation());
        if (!error.isEmpty()) return error;
        return validateCategory(getCategorySpinner());
    }
    protected void setStatusMessage(String message) {
        TextView statusLabel = findViewById(R.id.statusLabel);
        statusLabel.setText(message.trim());
    }
    private void locationToCoordinates(String location, ResultCallback<Double[]> callback) {
        if (location == null || location.isEmpty()) {
            callback.onFailure("Location is empty");
            return;
        }
        Geocoder geocoder = new Geocoder(this);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocationName(location, 1, new Geocoder.GeocodeListener() {
                    @Override
                    public void onGeocode(@NonNull List<Address> addresses) {
                        if (!addresses.isEmpty()) {
                            Address address = addresses.get(0);
                            Double[] coordinate = new Double[2];
                            coordinate[0] = address.getLatitude();
                            coordinate[1] = address.getLongitude();
                            callback.onSuccess(coordinate);
                        }
                        else {
                            callback.onFailure("Location is not found");
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        // Error fallback
                        callback.onFailure(errorMessage);
                    }
                });
            }
        }
        catch (IOException e) {
         e.printStackTrace();
         callback.onFailure("Error converting location");
        }
    }
    public void setupPostJobButton() {
        Button postJobButton = findViewById(R.id.postJobButton);
        postJobButton.setOnClickListener(v -> {
            String errorMessage = validateFields();
            setStatusMessage(errorMessage);
            if (!errorMessage.isEmpty()) {
                return;
            }

            String location = getJobLocation();
                locationToCoordinates(location, new ResultCallback<Double[]>() {
                    @Override
                public void onSuccess(Double[] coordinate) {

                        String selectedCategory = getCategorySpinner();
                        if(selectedCategory==null||selectedCategory.trim().isEmpty()){
                            setStatusMessage(JOB_CATEGORY_NOT_SELECTED);
                            return;
                        }

                JobCategory jobCategory = JobCategory.valueOf(getCategorySpinner());
                Job job = new Job(
                                null,
                                getJobTitle(),
                                getJobDescription(),
                                coordinate[0],
                                coordinate[1],
                                location,
                                jobCategory,
                                userEmail,
                                JobStatus.OPEN
                                );
                jobService.createJob(job, new ResultCallback<Job>(){
                @Override
                public void onSuccess(Job result) {
                    setStatusMessage(JOB_POSTING_SUCCESS);
                }
                @Override
                public void onFailure(String errorMessage) {
                    setStatusMessage(errorMessage);
                }
                });
            }
                @Override
                public void onFailure(String errorMessage) {
                        setStatusMessage("Invalid location. Please enter valid location");
                }
            }   );
            });
    }

}