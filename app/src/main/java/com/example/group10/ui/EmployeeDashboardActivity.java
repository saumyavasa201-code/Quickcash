package com.example.group10.ui;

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
import com.example.group10.models.JobStatus;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.example.group10.services.IJobService;
import com.example.group10.services.JobService;
import com.example.group10.util.JobFilterUtil;
import com.example.group10.util.ResultCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class EmployeeDashboardActivity extends AppCompatActivity {

    private Job[] jobPostings;
    private JobPostingsAdapter jobPostingsAdapter;

    private String lastSearchQuery = "";
    private String lastSelectedCategory = AppConstants.JOB_CATEGORY_DEFAULT_VALUE;
    private int distanceProgress = 50;
    private TextView statusLabel;

    public IJobService jobService = new JobService(new JobCRUD());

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
    }

    @Override
    protected void onStart(){
        super.onStart();

        statusLabel = findViewById(R.id.no_jobs_found_label);

        getJobPostings();
        setupLogoutButton();
        setupSearchButton();
        setupDistanceSeekBar();
        loadJobCategorySpinner();
    }

    private void filterJobs(){
        Job[] filteredJobsByCategory = JobFilterUtil.filterByCategory(jobPostings, lastSelectedCategory);
        Job[] filteredJobs = JobFilterUtil.filterByQuery(filteredJobsByCategory, lastSearchQuery);
        if (filteredJobs != null) {
            jobPostingsAdapter.updateData(filteredJobs);

            if(filteredJobs.length == 0){
                statusLabel.setText(AppConstants.NO_JOB_RESULTS);
            } else{
                statusLabel.setText("");
            }
        }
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
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                filterJobs();
            }
        });

    }

    public void updateJobDistances(LatLng userLocation) {
        if (jobPostings == null) return;

        for (Job job : jobPostings) {
            float distance = job.calculateDistanceInKm(userLocation, job.getLatLng());
            job.setDistanceFromUserKm(distance);
        }

        if (jobPostingsAdapter != null) {
            jobPostingsAdapter.notifyDataSetChanged(); // update RecyclerView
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
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                lastSelectedCategory = AppConstants.JOB_CATEGORY_DEFAULT_VALUE;
                filterJobs();
            }
        });
    }

    public List<LatLng> setupJobPostings() {
        //Dummy job postings
        Job exampleJob = new Job(
                "jobId123", // id
                "Software Engineer", // title
                "You get to engineer software. Such fun!", // description
                44.6375399570769, //latitude
                -63.58739569999997, // longitude
                "Killam Memorial Library", //Location
                JobCategory.Technology, // category
                "cs@dal.ca", // employerEmail
                JobStatus.OPEN // status
        );
        Job exampleJob2 = new Job(
                "jobId234",
                "Software Engineer 2",
                "Work near the waterfront in downtown Halifax!",
                44.6488,
                -63.5752,
                "Downtown Halifax",
                JobCategory.Technology,
                "cs@dal.ca",
                JobStatus.OPEN // status
        );
        Job exampleJob3 = new Job(
                "jobId345",
                "Software Engineer 3",
                "Tech support role based in Dartmouth Crossing.",
                44.7012,
                -63.5606,
                "Dartmouth Crossing",
                JobCategory.Technology,
                "cs@dal.ca",
                JobStatus.OPEN // status
        );
        Job exampleJob4 = new Job(
                "jobId456",
                "Software Engineer 4",
                "Backend engineer role in Bedford area.",
                44.7390,
                -63.6746,
                "Bedford",
                JobCategory.Technology,
                "cs@dal.ca",
                JobStatus.OPEN
        );
        Job exampleJob5 = new Job(
                "jobId567",
                "Software Engineer 5",
                "Work on coastal projects in Eastern Passage.",
                44.6045,
                -63.4623,
                "Eastern Passage",
                JobCategory.Technology,
                "cs@dal.ca",
                JobStatus.OPEN
        );
        Job exampleJob6 = new Job(
                "jobId678",
                "Mobile App Developer",
                "Develop intuitive Android and iOS apps for health monitoring.",
                44.6650,
                -63.6187,
                "Clayton Park",
                JobCategory.Technology,
                "healthapps@dal.ca",
                JobStatus.OPEN
        );

        Job exampleJob7 = new Job(
                "jobId789",
                "Data Analyst Intern",
                "Analyze retail sales data to derive customer insights.",
                44.6611,
                -63.5827,
                "Halifax Shopping Centre",
                JobCategory.Technology,
                "data@dal.ca",
                JobStatus.OPEN
        );

        Job exampleJob8 = new Job(
                "jobId891",
                "DevOps Engineer",
                "Maintain CI/CD pipelines for cloud-hosted applications.",
                44.6489,
                -63.5753,
                "Citadel Hill",
                JobCategory.Technology,
                "devops@dal.ca",
                JobStatus.OPEN
        );

        Job exampleJob9 = new Job(
                "jobId910",
                "QA Tester",
                "Test enterprise software solutions for critical bugs.",
                44.6756,
                -63.7443,
                "Hammonds Plains",
                JobCategory.Technology,
                "qa@dal.ca",
                JobStatus.OPEN
        );

        Job exampleJob10 = new Job(
                "jobId101",
                "Cybersecurity Analyst",
                "Monitor and secure internal networks from threats.",
                37.444329,
                -122.159846,
                "California",
                JobCategory.Technology,
                "security@dal.ca",
                JobStatus.OPEN
        );

        jobPostings = new Job[]{exampleJob, exampleJob2, exampleJob3, exampleJob4, exampleJob5,
                            exampleJob6, exampleJob7, exampleJob8, exampleJob9, exampleJob10};

        List<LatLng> jobLocations = new ArrayList<>();
        Log.d("MapDebug", "Number of job locations: " + jobLocations.size());


        for (Job job : jobPostings) {
            jobLocations.add(job.getLatLng());
        }

        MapFragment fragment = (MapFragment) Objects.requireNonNull(
                getSupportFragmentManager().findFragmentById(R.id.map_fragment)
        );
        fragment.getViewLifecycleOwnerLiveData().observe(this, viewLifecycleOwner -> {
            fragment.setlistOfLocations(jobLocations);
        });

        jobPostingsAdapter = new JobPostingsAdapter(jobPostings);
        RecyclerView recyclerView = findViewById(R.id.job_postings_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(jobPostingsAdapter);

        return jobLocations;
    }

    public void getJobPostings() {
        jobService.getJobs(new ResultCallback<Job[]>() {
            @Override
            public void onSuccess(Job[] result) {
                jobPostings = result;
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

}
