package com.example.group10.ui;

import static com.example.group10.config.AppConstants.EMPTY_SUBJECT_FIELD;
import static com.example.group10.config.AppConstants.EMPTY_COVER_LETTER;
import static com.example.group10.config.AppConstants.JOB_APPLICATION_SUBMISSION_SUCCESS;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group10.R;
import com.example.group10.crud.ApplicationCRUD;
import com.example.group10.models.Application;
import com.example.group10.models.ApplicationStatus;
import com.example.group10.services.ApplicationService;
import com.example.group10.util.ResultCallback;

public class JobApplicationActivity extends AppCompatActivity {

    private ApplicationService applicationService;
    private Application application;
    private String jobId;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_job_application);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        applicationService = new ApplicationService(new ApplicationCRUD());

        jobId = getIntent().getStringExtra("JOB_ID");
        userEmail = getIntent().getStringExtra("userEmail");

        this.setupSubmitButton();
        this.setUpBackButton();
    }

    protected String getSubjectField(){
        EditText subjectField = findViewById(R.id.subjectEditField);
        return subjectField.getText().toString().trim();
    }

    protected String getCoverLetter(){
        EditText coverLetterField = findViewById(R.id.coverLetterEditField);
        return coverLetterField.getText().toString().trim();
    }

    public String validateSubjectField(String subjectField){
        if(subjectField.isEmpty()){
            return EMPTY_SUBJECT_FIELD;
        }
        return "";
    }

    public String validateCoverLetter(String coverLetter){
        if(coverLetter.isEmpty()){
            return EMPTY_COVER_LETTER;
        }
        return "";
    }

    public String validateFields(){
        String error;

        error = validateSubjectField(getSubjectField());
        if(!error.isEmpty()) return error;

        error = validateCoverLetter(getCoverLetter());
        if(!error.isEmpty()) return error;

        return error;
    }

    protected void setStatusMessage(String message) {
        TextView statusLabel = findViewById(R.id.statusLabel);
        statusLabel.setText(message.trim());
    }

    protected void setSuccessMessage(){
        TextView statusLabel = findViewById(R.id.statusLabel);
        statusLabel.setText(JOB_APPLICATION_SUBMISSION_SUCCESS.trim());
    }

    public void setupSubmitButton() {
        Button submitButton = findViewById(R.id.submitButton);
        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String errorMessage = validateFields();
                setStatusMessage(errorMessage);
                if (!errorMessage.isEmpty()) {
                    return;
                } else {
                    setSuccessMessage();
                    application = new Application(null, jobId, userEmail, getSubjectField(), getCoverLetter(), ApplicationStatus.APPLIED);
                    applicationService.createApplication(application, new ResultCallback<Application>() {
                        @Override
                        public void onSuccess(Application result) {
                            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                navigateToEmployeeDashboard();
                            }, 3000);
                        }

                        @Override
                        public void onFailure(String errorMessage) {
                            setStatusMessage("Submission failed: " + errorMessage);
                        }
                    });
                }
            }
        });
    }
    private void navigateToEmployeeDashboard(){
        Intent intent = new Intent(JobApplicationActivity.this, EmployeeDashboardActivity.class);
        intent.putExtra("userEmail", userEmail);
        startActivity(intent);
        finish();
    }

    public void setUpBackButton() {

        Button backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToEmployeeDashboard();
            }
        });
    }
}