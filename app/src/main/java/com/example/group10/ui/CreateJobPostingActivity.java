package com.example.group10.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Button;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group10.R;

public class CreateJobPostingActivity extends AppCompatActivity {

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
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.dashboard_logout_2);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(CreateJobPostingActivity.this, MainActivity.class);
                CreateJobPostingActivity.this.startActivity(myIntent);
                finish();
            }
        });
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonPostJob);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(CreateJobPostingActivity.this, EmployerDashboardActivity.class);
            CreateJobPostingActivity.this.startActivity(myIntent);
            finish();
        });
    }
    public void loadCategorySpinner(){
        Spinner categorySpinner = (Spinner) findViewById(R.id.jobCategorySpinner);
        String[] categories = new String[11];
        categories[0] = "Technology";
        categories[1] = "Finance";
        categories[2] = "Marketing";
        categories[3] = "Business";
        categories[4] = "Healthcare";
        categories[5] = "Education";
        categories[6] = "Engineering";
        categories[7] = "Legal";
        categories[8] = "Construction";
        categories[9] = "Retail";
        categories[10] = "Transportation";
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, categories);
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

    protected String getJobWage() {
        EditText jobWage = findViewById(R.id.enterWageEditText);
        return jobWage.getText().toString().trim();
    }

    protected String getJobOpenings() {
        EditText jobOpenings = findViewById(R.id.enterNumberOfOpeningEditText);
        return jobOpenings.getText().toString().trim();
    }

    protected String getCategorySpinner() {
        Spinner categorySpinner = findViewById(R.id.jobCategorySpinner);
        return categorySpinner.getSelectedItem().toString().trim();
    }
}
