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

public class SelectApplicationActivity extends AppCompatActivity {

    private String userEmail;
    private String selectedJobId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_select_application);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        userEmail = getIntent().getStringExtra("userEmail");
        selectedJobId = getIntent().getStringExtra("selectedJobId");

        TextView statusLabel = findViewById(R.id.statusLabelSelectApplication);
        statusLabel.setText(selectedJobId.trim());

        setupNextPageButton();
        setupLogoutButton();
        setupBackButton();
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.dashboard_logout_4);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(SelectApplicationActivity.this, MainActivity.class);
                SelectApplicationActivity.this.startActivity(myIntent);
                finish();
            }
        });
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonSelectApplication);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(SelectApplicationActivity.this, ReviewApplicationsActivity.class);
            myIntent.putExtra("userEmail", userEmail);
            SelectApplicationActivity.this.startActivity(myIntent);
            finish();
        });
    }

    public void setupNextPageButton() {
        Button viewApplicationsButton = findViewById(R.id.reviewApplicationDetailsButton);
        viewApplicationsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                moveToNextPage();
            }
        });
    }

    protected void moveToNextPage() {
        Intent intent = new Intent(SelectApplicationActivity.this, ApplicationDetailsActivity.class);
        startActivity(intent);
        finish();
    }
}
