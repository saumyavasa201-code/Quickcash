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

import com.example.group10.R;

public class CreateJobPostingActivity extends AppCompatActivity {
    private String userEmail;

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

        userEmail = getIntent().getStringExtra("userEmail");

        setupLogoutButton();
        setupBackButton();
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
            myIntent.putExtra("userEmail", userEmail);
            CreateJobPostingActivity.this.startActivity(myIntent);
            finish();
        });
    }
}
