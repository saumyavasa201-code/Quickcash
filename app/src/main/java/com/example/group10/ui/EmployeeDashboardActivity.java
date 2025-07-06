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
        Job exampleJob = new Job(
                "jobId123", // id
                "Software Engineer", // title
                "You get to engineer software. Such fun!", // description
                "6225 University Ave, Halifax", // location (address)
                44.6375399570769, // latitude
                -63.58739569999997, // longitude
                JobCategory.Technology, // category
                "cs@dal.ca", // employerEmail
                JobStatus.OPEN // status
        );
        Job[] jobPostings = {exampleJob, exampleJob, exampleJob, exampleJob, exampleJob};

        JobPostingsAdapter jobPostingsAdapter = new JobPostingsAdapter(jobPostings);

        RecyclerView recyclerView = findViewById(R.id.job_postings_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(jobPostingsAdapter);
    }

}
