package com.example.group10.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group10.R;
import com.example.group10.models.Job;
import com.example.group10.models.JobCategory;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class EmployeeDashboardActivity extends AppCompatActivity {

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
        List<LatLng> jobLocations = setupJobPostingsList();
        Log.d("MapDebug", "Number of job locations: " + jobLocations.size());

        MapFragment fragment = (MapFragment) Objects.requireNonNull(
                getSupportFragmentManager().findFragmentById(R.id.map_fragment)
        );
        fragment.getViewLifecycleOwnerLiveData().observe(this, viewLifecycleOwner -> {
            fragment.setlistOfLocations(jobLocations);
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

    public List<LatLng> setupJobPostingsList() {
        List<LatLng> jobLocations = new ArrayList<>();
        //Dummy job postings
        Job exampleJob = new Job(
                "Software Engineer 1",
                "You get to engineer software. Such fun!",
                new LatLng(44.6375399570769, -63.58739569999997),
                JobCategory.Technology,
                "cs@dal.ca"
        );
        Job exampleJob2 = new Job(
                "Software Engineer 2",
                "Work near the waterfront in downtown Halifax!",
                new LatLng(44.6488, -63.5752), // Downtown Halifax
                JobCategory.Technology,
                "cs@dal.ca"
        );
        Job exampleJob3 = new Job(
                "Software Engineer 3",
                "Tech support role based in Dartmouth Crossing.",
                new LatLng(44.7012, -63.5606), // Dartmouth Crossing
                JobCategory.Technology,
                "cs@dal.ca"
        );
        Job exampleJob4 = new Job(
                "Software Engineer 4",
                "Backend engineer role in Bedford area.",
                new LatLng(44.7390, -63.6746), // Bedford
                JobCategory.Technology,
                "cs@dal.ca"
        );
        Job exampleJob5 = new Job(
                "Software Engineer 5",
                "Work on coastal projects in Eastern Passage.",
                new LatLng(44.6045, -63.4623), // Eastern Passage
                JobCategory.Technology,
                "cs@dal.ca"
        );Job[] jobPostings = {exampleJob, exampleJob2, exampleJob3, exampleJob4, exampleJob5};

        for (Job job : jobPostings) {
            jobLocations.add(job.getLocation());
        }

        JobPostingsAdapter adapter = new JobPostingsAdapter(jobPostings);
        RecyclerView recyclerView = findViewById(R.id.job_postings_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        return jobLocations;
    }

}
