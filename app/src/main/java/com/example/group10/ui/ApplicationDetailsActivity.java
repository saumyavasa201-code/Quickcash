package com.example.group10.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group10.R;

public class ApplicationDetailsActivity extends AppCompatActivity {

    private String userEmail;
    public String selectedJobId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_application_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        userEmail = getIntent().getStringExtra("userEmail");
        selectedJobId = getIntent().getStringExtra("selectedJobId");

        setupNextPageButton();
        setupLogoutButton();
        setupBackButton();
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.dashboard_logout_5);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(ApplicationDetailsActivity.this, MainActivity.class);
                ApplicationDetailsActivity.this.startActivity(myIntent);
                finish();
            }
        });
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonApplicationDetails);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(ApplicationDetailsActivity.this, SelectApplicationActivity.class);
            myIntent.putExtra("userEmail", userEmail);
            myIntent.putExtra("selectedJobId", selectedJobId);
            ApplicationDetailsActivity.this.startActivity(myIntent);
            finish();
        });
    }

    public void setupNextPageButton() {
        Button acceptApplicationButton = findViewById(R.id.acceptApplicationButton);
        Button declineApplicationButton = findViewById(R.id.declineApplicationButton);

        acceptApplicationButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String toastMessage = "Application accepted";
                moveToNextPage(toastMessage);
            }
        });

        declineApplicationButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String toastText = "Application declined";
                moveToNextPage(toastText);
            }
        });
    }

    protected void moveToNextPage(String toastText) {
        Toast.makeText(this, toastText, Toast.LENGTH_LONG).show();
        Intent intent = new Intent(ApplicationDetailsActivity.this, ReviewApplicationsActivity.class);
        intent.putExtra("userEmail", userEmail);
        startActivity(intent);
        finish();
    }
}
