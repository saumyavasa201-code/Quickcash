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

public class ReviewApplicationsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_review_applications);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupNextPageButton();
        setupLogoutButton();
        setupBackButton();
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.dashboard_logout_3);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(ReviewApplicationsActivity.this, MainActivity.class);
                ReviewApplicationsActivity.this.startActivity(myIntent);
                finish();
            }
        });
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonReviewApplications);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(ReviewApplicationsActivity.this, EmployerDashboardActivity.class);
            ReviewApplicationsActivity.this.startActivity(myIntent);
            finish();
        });
    }

    public void setupNextPageButton() {
        Button viewApplicationsButton = findViewById(R.id.viewApplicationsButton);
        viewApplicationsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                moveToNextPage();
            }
        });
    }

    protected void moveToNextPage() {
        Intent intent = new Intent(ReviewApplicationsActivity.this, SelectApplicationActivity.class);
        startActivity(intent);
        finish();
    }
}
