package com.example.group10.ui;

import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.SeekBar;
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
import com.example.group10.crud.JobCRUD;
import com.example.group10.models.Job;
import com.example.group10.models.JobCategory;
import com.example.group10.services.IJobService;
import com.google.android.gms.maps.model.LatLng;
import com.example.group10.services.JobService;
import com.example.group10.util.JobFilterUtil;
import com.example.group10.util.ResultCallback;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class EmployeeDashboardActivity extends AppCompatActivity {

    private Job[] jobPostings;

    private Job[] filteredJobPostings;
    private JobPostingsAdapter jobPostingsAdapter;
    private String userEmail;

    private String lastSearchQuery = "";
    private String lastSelectedCategory = AppConstants.JOB_CATEGORY_DEFAULT_VALUE;
    private int distanceProgress = 50;
    private TextView statusLabel;
    private IJobService jobService = new JobService(new JobCRUD());

    public void setJobService(IJobService jobService) {
        this.jobService = jobService;
    }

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

        if (savedInstanceState != null) {
            userEmail = savedInstanceState.getString(USER_EMAIL_KEY);
        } else {
            userEmail = getIntent().getStringExtra(USER_EMAIL_KEY);
        }

        //Only employees can ever reach this page
        boolean isEmployee = true;

        //Prevent from crashing
        jobPostings = new Job[]{};
        filteredJobPostings = jobPostings;
        jobPostingsAdapter = new JobPostingsAdapter(jobPostings, userEmail, isEmployee);
    }

    //So we have time to inject mock services for testing
    @Override
    protected void onStart(){
        super.onStart();

        statusLabel = findViewById(R.id.no_jobs_found_label);

        getJobPostings();

        setupLogoutButton();
        setupSearchButton();
        setupDistanceSeekBar();
        loadJobCategorySpinner();
        setupMyApplications(userEmail);
    }

    private void filterJobs(){
        Job[] filteredJobsByCategory = JobFilterUtil.filterByCategory(jobPostings, lastSelectedCategory);
        Job[] filteredJobsByCategoryAndQuery = JobFilterUtil.filterByQuery(filteredJobsByCategory, lastSearchQuery);
        filteredJobPostings = JobFilterUtil.filterByDistance(filteredJobsByCategoryAndQuery, distanceProgress);
        jobPostingsAdapter.updateJobs(filteredJobPostings);
        if (filteredJobPostings.length == 0) {
            statusLabel.setText(AppConstants.NO_JOB_RESULTS);
        } else {
            statusLabel.setText("");
        }
    }

    private void updateGoogleMapMarkers(Job[] filteredJobs){
        List<LatLng> jobLocations = new ArrayList<>();
        Log.d("MapDebug", "Number of job locations: " + jobLocations.size());

        for (Job job : filteredJobs) {
            jobLocations.add(job.getLatLng());
        }

        MapFragment fragment = (MapFragment) Objects.requireNonNull(
                getSupportFragmentManager().findFragmentById(R.id.map_fragment)
        );

        fragment.setlistOfLocations(jobLocations);
    }

    private void setupSearchButton() {
        findViewById(R.id.job_listings_search_button).setOnClickListener(v -> {
            EditText searchBar = findViewById(R.id.job_listings_search_bar);

            lastSearchQuery = searchBar.getText().toString();
            filterJobs();
            updateGoogleMapMarkers(filteredJobPostings);
        });
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.employee_dashboard_logout);
        loginButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(EmployeeDashboardActivity.this, MainActivity.class);
            EmployeeDashboardActivity.this.startActivity(myIntent);
            finish();
        });
    }

    public void setupDistanceSeekBar() {
        SeekBar distanceSeekBar = findViewById(R.id.distance_seekbar);
        distanceSeekBar.setProgress(distanceProgress);
        distanceSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                TextView distanceSeekValueTextView = findViewById(R.id.distance_seek_value);
                distanceSeekValueTextView.setText(progress + " km");
                distanceProgress = progress;
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {/*No implementation*/}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                filterJobs();
                updateGoogleMapMarkers(filteredJobPostings);
            }
        });

    }

    public void updateJobDistances(LatLng userLocation) {
        if (jobPostings == null) return;

        for (Job job : jobPostings) {
            float distance = job.calculateDistanceInKm(userLocation, job.getLatLng());
            job.setDistanceFromUserKm(distance);
        }

        Arrays.sort(jobPostings, Comparator.comparingDouble(Job::getDistanceFromUserKm));

        if (jobPostingsAdapter != null) {
            jobPostingsAdapter.notifyDataSetChanged();
            filterJobs();
        }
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
                updateGoogleMapMarkers(filteredJobPostings);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                lastSelectedCategory = AppConstants.JOB_CATEGORY_DEFAULT_VALUE;
                filterJobs();
                updateGoogleMapMarkers(filteredJobPostings);
            }
        });
    }

    public void setupJobPostings() {
        filterJobs();
        updateGoogleMapMarkers(filteredJobPostings);
        RecyclerView recyclerView = findViewById(R.id.job_postings_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(jobPostingsAdapter);
    }

    public void getJobPostings() {
        jobService.getJobs(new ResultCallback<Job[]>() {
            @Override
            public void onSuccess(Job[] result) {
                jobPostings = result;
                filterJobs();
                updateGoogleMapMarkers(filteredJobPostings);
                if(jobPostings.length == 0){
                    statusLabel.setText(AppConstants.NO_JOB_RESULTS);
                }else{
                    setupJobPostings();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                statusLabel.setText(errorMessage);
            }
        });
    }

    public void setupMyApplications(String userEmail){
        TextView backButton = findViewById(R.id.applications_button);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(EmployeeDashboardActivity.this, MyApplicationsActivity.class);
            myIntent.putExtra(USER_EMAIL_KEY, userEmail);
            EmployeeDashboardActivity.this.startActivity(myIntent);
            finish();
        });
    }
}
