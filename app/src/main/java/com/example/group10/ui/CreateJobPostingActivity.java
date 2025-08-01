package com.example.group10.ui;

import android.content.Context;
import static com.example.group10.config.AppConstants.JOB_POSTING_SUCCESS;
import static com.example.group10.config.AppConstants.JOB_TITLE_EMPTY;
import static com.example.group10.config.AppConstants.JOB_DESCRIPTION_EMPTY;
import static com.example.group10.config.AppConstants.JOB_LOCATION_EMPTY;
import static com.example.group10.config.AppConstants.JOB_CATEGORY_NOT_SELECTED;

import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.location.Address;
import android.location.Geocoder;
import android.widget.Toast;


import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.group10.R;
import com.example.group10.notifications.IAccessTokenListener;
import com.example.group10.validator.CredentialValidator;
import com.example.group10.crud.JobCRUD;
import com.example.group10.models.Job;
import com.example.group10.models.JobCategory;
import com.example.group10.models.JobStatus;
import com.example.group10.services.JobService;
import com.example.group10.util.ResultCallback;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CreateJobPostingActivity extends AppCompatActivity {

    private static final String CREDENTIALS_FILE_PATH = "key.json";
    private static final String PUSH_NOTIFICATION_ENDPOINT = "https://fcm.googleapis.com/v1/projects/group10userdatabase/messages:send";
    CredentialValidator credentialValidator = new CredentialValidator();
    String userEmail;
    JobService jobService;
    private RequestQueue requestQueue;
    Button postJobButton;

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

        setupLogoutButton();
        setupBackButton();
        loadCategorySpinner();

        postJobButton = findViewById(R.id.postJobButton);

        userEmail = getIntent().getStringExtra(USER_EMAIL_KEY);
        jobService = JobService.getInstance();

        requestQueue = Volley.newRequestQueue(this);
        FirebaseMessaging.getInstance().subscribeToTopic("jobs")
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("FCM", "Successfully subscribed to 'jobs' topic");
                    } else {
                        Log.e("FCM", "Failed to subscribe to topic", task.getException());
                    }
                });

        setupPostJobButton();
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.create_job_logout);
        loginButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(CreateJobPostingActivity.this, MainActivity.class);
            CreateJobPostingActivity.this.startActivity(myIntent);
            finish();
        });
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.job_postings_button);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(CreateJobPostingActivity.this, ReviewApplicationsActivity.class);
            myIntent.putExtra(USER_EMAIL_KEY, userEmail);
            CreateJobPostingActivity.this.startActivity(myIntent);
            finish();
        });
    }

    private void getAccessToken(Context context, IAccessTokenListener listener) {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            try {
                InputStream serviceAccountStream = context.getAssets().open(CREDENTIALS_FILE_PATH);
                GoogleCredentials googleCredentials = GoogleCredentials
                        .fromStream(serviceAccountStream)
                        .createScoped(Collections.singletonList("https://www.googleapis.com/auth/firebase.messaging"));

                googleCredentials.refreshIfExpired();
                String token = googleCredentials.getAccessToken().getTokenValue();
                listener.onAccessTokenReceived(token);
            } catch (IOException e) {
                listener.onAccessTokenError(e);
            }
        });
        executorService.shutdown();
    }

    private void sendNotification(String authToken, String jobId, double latitude, double longitude){
        try {
            JSONObject dataJSONBody = new JSONObject();
            dataJSONBody.put("title", "New Job Created");
            dataJSONBody.put("body", "A new job is created in your city.");
            dataJSONBody.put("job_id", jobId);
            dataJSONBody.put("job_title", getJobTitle()); // Optional
            dataJSONBody.put("job_latitude", String.valueOf(latitude));
            dataJSONBody.put("job_longitude", String.valueOf(longitude));

            JSONObject messageJSONBody = new JSONObject();
            messageJSONBody.put("topic", "jobs");
            messageJSONBody.put("data", dataJSONBody);

            JSONObject pushNotificationJSONBody = new JSONObject();
            pushNotificationJSONBody.put("message", messageJSONBody);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    PUSH_NOTIFICATION_ENDPOINT,
                    pushNotificationJSONBody,
                    response -> Log.d("FCM", "Notification sent successfully: " + response.toString()),
                    error -> {
                        String e = "NotificationError";
                        Log.e(e, "Error Response: " + error.toString());
                        if (error.networkResponse != null) {
                            Log.e(e, "Status Code: " + error.networkResponse.statusCode);
                            Log.e(e, "Error Data: " + new String(error.networkResponse.data));
                        }
                        Toast.makeText(this, "Failed to Send Notification", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json; charset=UTF-8");
                    headers.put("Authorization", "Bearer " + authToken);
                    Log.d("NotificationHeaders", "Headers: " + headers.toString());
                    return headers;
                }
            };

            requestQueue.add(request);

        } catch (JSONException e) {
            Log.e("NotificationJSONException", "Error creating notification JSON: " + e.getMessage());
            Toast.makeText(this, "Error creating notification payload", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }



    public void loadCategorySpinner(){
        Spinner categorySpinner = (Spinner) findViewById(R.id.jobCategorySpinner);
        String[] categories = new String[13];
        categories[0] = "";
        categories[1] = "Technology";
        categories[2] = "Finance";
        categories[3] = "Marketing";
        categories[4] = "Business";
        categories[5] = "Healthcare";
        categories[6] = "Education";
        categories[7] = "Engineering";
        categories[8] = "Legal";
        categories[9] = "Construction";
        categories[10] = "Retail";
        categories[11] = "Transportation";
        categories[12] = "Other";
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);
    }

    protected String getJobTitle() {
        EditText jobTitle = findViewById(R.id.enterJobTitleEditText);
        return jobTitle.getText().toString().trim();
    }

    protected String getJobDescription() {
        EditText jobDescription = findViewById(R.id.jobDescriptionEditText);
        return jobDescription.getText().toString().trim();
    }

    protected String getJobLocation() {
        EditText jobLocation = findViewById(R.id.enterLocationEditText);
        return jobLocation.getText().toString().trim();
    }

    protected String getCategorySpinner() {
        Spinner categorySpinner = findViewById(R.id.jobCategorySpinner);
        return categorySpinner.getSelectedItem().toString().trim();
    }
    private String validateJobTitle(String jobTitle){
        if(jobTitle.isEmpty() || !credentialValidator.isValidJobTitle(jobTitle)){
            return JOB_TITLE_EMPTY;
        }
        return "";
    }
    private String validateJobDescription(String jobDescription){
        if(jobDescription.isEmpty() || !credentialValidator.isValidJobDescription(jobDescription)){
            return JOB_DESCRIPTION_EMPTY;
        }
        return "";
    }

    private String validateLocation(String location){
        if(location.isEmpty() || !credentialValidator.isValidLocation(location)){
            return JOB_LOCATION_EMPTY;
        }
        return "";
    }

    private String validateCategory(String category){
        if(category==null||category.trim().isEmpty()){
            return JOB_CATEGORY_NOT_SELECTED;
        }
    return "";
    }
    private String validateFields(){
        String error;
        error = validateJobTitle(getJobTitle());
        if (!error.isEmpty()) return error;
        error = validateJobDescription(getJobDescription());
        if (!error.isEmpty()) return error;
        error = validateLocation(getJobLocation());
        if (!error.isEmpty()) return error;
        return validateCategory(getCategorySpinner());
    }
    protected void setStatusMessage(String message) {
        TextView statusLabel = findViewById(R.id.statusLabel);
        statusLabel.setText(message.trim());
    }
    private void locationToCoordinates(String location, ResultCallback<Double[]> callback) {
        if (location == null || location.isEmpty()) {
            callback.onFailure("Location is empty");
            return;
        }
        Geocoder geocoder = new Geocoder(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            geocoder.getFromLocationName(location, 1, new Geocoder.GeocodeListener() {
                @Override
                public void onGeocode(@NonNull List<Address> addresses) {
                    if (!addresses.isEmpty()) {
                        Address address = addresses.get(0);
                        Double[] coordinate = new Double[2];
                        coordinate[0] = address.getLatitude();
                        coordinate[1] = address.getLongitude();
                        callback.onSuccess(coordinate);
                    }
                    else {
                        callback.onFailure("Location is not found");
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    callback.onFailure(errorMessage);
                }
            });
        }
        else{
            ExecutorService executor = Executors.newSingleThreadExecutor();
            executor.execute(() -> {
                try {
                    List<Address> addresses = geocoder.getFromLocationName(location, 1);
                    if (addresses != null && !addresses.isEmpty()) {
                        Address address = addresses.get(0);
                        Double[] coordinate = new Double[2];
                        coordinate[0] = address.getLatitude();
                        coordinate[1] = address.getLongitude();
                        runOnUiThread(() -> callback.onSuccess(coordinate));
                    } else {
                        runOnUiThread(() -> callback.onFailure("Location is not found"));
                    }
                } catch (IOException e) {
                    runOnUiThread(() -> callback.onFailure("Error converting" + e.getMessage()));
                }
            });
        }
    }
    public void setupPostJobButton() {
        postJobButton = findViewById(R.id.postJobButton);
        postJobButton.setOnClickListener(v -> {
            String errorMessage = validateFields();
            setStatusMessage(errorMessage);
            if (!errorMessage.isEmpty()) {
                return;
            }

            String location = getJobLocation();
                locationToCoordinates(location, new ResultCallback<Double[]>() {
                    @Override
                public void onSuccess(Double[] coordinate) {

                        String selectedCategory = getCategorySpinner();
                        if(selectedCategory==null||selectedCategory.trim().isEmpty()){
                            setStatusMessage(JOB_CATEGORY_NOT_SELECTED);
                            return;
                        }

                JobCategory jobCategory = JobCategory.valueOf(getCategorySpinner());
                Job job = new Job(
                                null,
                                getJobTitle(),
                                getJobDescription(),
                                coordinate[0],
                                coordinate[1],
                                location,
                                jobCategory,
                                userEmail,
                                JobStatus.HIRING
                                );
                jobService.createJob(job, new ResultCallback<Job>() {
                    @Override
                    public void onSuccess(Job result) {
                        setStatusMessage(JOB_POSTING_SUCCESS);
                        String jobId = result.getId();

                        getAccessToken(CreateJobPostingActivity.this, new IAccessTokenListener() {
                            @Override
                            public void onAccessTokenReceived(String token) {
                                sendNotification(token, jobId, coordinate[0], coordinate[1]);
                            }

                            @Override
                            public void onAccessTokenError(Exception exception) {
                                Toast.makeText(CreateJobPostingActivity.this, "Error getting access token: " + exception.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        setStatusMessage(errorMessage);
                    }
                });
            }
                @Override
                public void onFailure(String errorMessage) {
                        setStatusMessage("Invalid location. Please enter valid location");
                }
            }   );
            });
    }

}