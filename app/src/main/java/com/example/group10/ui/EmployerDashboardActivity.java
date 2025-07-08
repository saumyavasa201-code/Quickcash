package com.example.group10.ui;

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

public class EmployerDashboardActivity extends AppCompatActivity {

    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employer_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.employer_dashboard), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        userEmail = getIntent().getStringExtra("userEmail");

        setupNextPageButton();
        setupLogoutButton();
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.dashboard_logout);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(EmployerDashboardActivity.this, MainActivity.class);
                EmployerDashboardActivity.this.startActivity(myIntent);
                finish();
            }
        });
    }

    public void setupNextPageButton() {
        Button reviewApplicationsButton = findViewById(R.id.reviewApplicationsButton);
        Button createJobPostingButton = findViewById(R.id.createJobPostingButton);

        reviewApplicationsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                moveToNextPage(ReviewApplicationsActivity.class);
            }
        });

        createJobPostingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                moveToNextPage(CreateJobPostingActivity.class);
            }
        });
    }

    protected void moveToNextPage(Class<?> page) {
        Intent intent = new Intent(EmployerDashboardActivity.this, page);
        intent.putExtra("userEmail", userEmail);
        startActivity(intent);
        finish();
    }
}
