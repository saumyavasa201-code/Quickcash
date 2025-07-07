package com.example.group10.ui;

import android.content.Intent;
import android.os.Bundle;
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
import com.example.group10.models.JobStatus;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.example.group10.services.JobService;
import com.example.group10.crud.JobCRUD;
import com.example.group10.util.ResultCallback;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDashboardActivity extends AppCompatActivity {

    private String userEmail;
    private JobPostingsAdapter jobPostingsAdapter;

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
            userEmail = savedInstanceState.getString("userEmail");
        } else {
            userEmail = getIntent().getStringExtra("userEmail");
        }

        setupLogoutButton();
        setupJobPostings();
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

    public void setupJobPostings() {
        RecyclerView recyclerView = findViewById(R.id.job_postings_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        jobPostingsAdapter = new JobPostingsAdapter(new ArrayList<>(),userEmail);
        recyclerView.setAdapter(jobPostingsAdapter);

        JobService jobService = new JobService(new JobCRUD());
        jobService.getAllJobs(new ResultCallback<List<Job>>() {
            @Override
            public void onSuccess(List<Job> jobs) {
                jobPostingsAdapter.updateJobs(jobs);
            }
            @Override
            public void onFailure(String errorMessage) {
                // Ignore
            }
        });
    }

}
