package com.example.group10.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group10.R;
import com.example.group10.config.AppConstants;
import com.example.group10.models.Job;
import com.example.group10.models.JobCategory;
import com.example.group10.util.JobFilterUtil;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.List;

public class EmployeeDashboardActivity extends AppCompatActivity {

    private Job[] allJobPostings;
    private JobPostingsAdapter jobPostingsAdapter;

    private String lastSearchQuery = "";
    private String lastSelectedCategory = AppConstants.JOB_CATEGORY_DEFAULT_VALUE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.employee_dashboard), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupLogoutButton();
        setupJobPostings();
        setupSearchButton();
        loadJobCategorySpinner();
    }

    private void filterJobs(){
        Job[] filteredJobsByCategory = JobFilterUtil.filterByCategory(allJobPostings, lastSelectedCategory);
        Job[] filteredJobs = JobFilterUtil.filterByQuery(filteredJobsByCategory, lastSearchQuery);
        jobPostingsAdapter.updateData(filteredJobs);
    }

    private void setupSearchButton() {
        findViewById(R.id.job_listings_search_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EditText searchBar = findViewById(R.id.job_listings_search_bar);

                lastSearchQuery = searchBar.getText().toString();
                filterJobs();
            }
        });
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.dashboard_logout);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(EmployeeDashboardActivity.this, MainActivity.class);
                EmployeeDashboardActivity.this.startActivity(myIntent);
                finish();
            }
        });
    }

    public void loadJobCategorySpinner(){
        Spinner roleSpinner = findViewById(R.id.job_category_spinner);
        JobCategory[] jobCategories = JobCategory.values();

        String[] categoryNames = new String[jobCategories.length+1];
        for (int i = 0; i < jobCategories.length; i++) {
            categoryNames[i+1] = jobCategories[i].name();
        }

        categoryNames[0] = AppConstants.JOB_CATEGORY_DEFAULT_VALUE;

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categoryNames
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);

        roleSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                lastSelectedCategory = parent.getItemAtPosition(position).toString();
                filterJobs();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                lastSelectedCategory = AppConstants.JOB_CATEGORY_DEFAULT_VALUE;
                filterJobs();
            }
        });
    }

    //TODO: Remove this. This is only for using sample data
    private Job[] getJobPostings (){
        Job exampleJob = new Job("Software Engineer", "You get to engineer software. Such fun!", new LatLng(44.6375399570769, -63.58739569999997), JobCategory.Technology, "cs@dal.ca");
        return new Job[]{exampleJob, exampleJob, exampleJob, exampleJob, exampleJob};
    }

    public void setupJobPostings() {
        allJobPostings = getJobPostings();

        jobPostingsAdapter = new JobPostingsAdapter(allJobPostings);
        RecyclerView recyclerView = findViewById(R.id.job_postings_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(jobPostingsAdapter);
    }

}
