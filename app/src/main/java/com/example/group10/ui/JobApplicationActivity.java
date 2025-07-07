package com.example.group10.ui;

import static com.example.group10.config.AppConstants.EMPTY_SUBJECT_FIELD;
import static com.example.group10.config.AppConstants.EMPTY_COVER_LETTER;
import static com.example.group10.config.AppConstants.EMPTY_COVER_LETTER;
import static com.example.group10.config.AppConstants.JOB_APPLICATION_SUBMISSION_SUCCESS;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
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
import com.example.group10.models.User;
import com.example.group10.util.ResultCallback;

public class JobApplicationActivity extends AppCompatActivity {

    private ApplicationCRUD applicationCRUD;
    private Application application;
    private String jobId;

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

        applicationCRUD = new ApplicationCRUD();

        jobId = getIntent().getStringExtra("JOB_ID");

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
                    application = new Application(null, jobId, "testemail@dal.ca", getSubjectField(), getCoverLetter(), ApplicationStatus.APPLIED);
                    Log.d("AppDebug", "Application to save: "
                            + "\nID: " + application.getApplicationId()
                            + "\nJob: " + application.getJobId()
                            + "\nEmail: " + application.getApplicantEmail()
                            + "\nSubject: " + application.getSubjectLine()
                            + "\nMessage: " + application.getMessage()
                            + "\nStatus: " + application.getStatus());
                    applicationCRUD.createApplication(application, new ResultCallback<Application>() {
                        @Override
                        public void onSuccess(Application result) {
                            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                navigateToJobDetails();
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
    private void navigateToJobDetails(){
        Intent intent = new Intent(JobApplicationActivity.this, JobDetailsPlaceholder.class);
        startActivity(intent);
        finish();
    }

    public void setUpBackButton() {

        Button backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToJobDetails();
            }
        });
    }
}