package com.example.group10.ui;

import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;

import com.example.group10.config.AppConstants;
import com.example.group10.R;
import com.example.group10.models.Job;
import com.example.group10.payment.PaymentResultHandler;
import com.example.group10.services.JobService;
import com.example.group10.crud.JobCRUD;
import com.example.group10.util.ResultCallback;
import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PayPalService;
import com.paypal.android.sdk.payments.PaymentActivity;
import com.paypal.android.sdk.payments.PaymentConfirmation;

public class PayPalLaunchActivity extends AppCompatActivity implements PaymentResultHandler.ToastCallback {

    private static final String TAG = PayPalLaunchActivity.class.getName();

    //launching a previously-prepared call to start the process of executing an ActivityResultContract.
    private ActivityResultLauncher<Intent> activityResultLauncher;
    private PayPalConfiguration payPalConfig;

    //UI Elements
    private Button payNowBtn;

    private TextView paymentDetails;

    // Payment handling
    private String jobId;
    private JobService jobService;

    private int PAYMENT_AMOUNT = 500;

    private Job job;
    private String userEmail;
    private PaymentResultHandler paymentResultHandler;

    private boolean jobFound = false;

    private Intent jobDetailsIntent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_paypal_launch);

        userEmail = getIntent().getStringExtra(USER_EMAIL_KEY);
        if (userEmail == null){
            userEmail = "malcolmmcleane@gmail.com";
        }

        // Get job ID from intent - handle null case for testing
        jobId = getIntent().getStringExtra("JOB_ID");
        if (jobId == null) {
            jobId = "-OVoOtBf_QNQZD_3CMwV"; // Default for testing
            //jobId = "NOT_REAL";
        }

        jobDetailsIntent = new Intent(PayPalLaunchActivity.this, JobDetailActivity.class);
        jobDetailsIntent.putExtra(USER_EMAIL_KEY, userEmail);
        jobDetailsIntent.putExtra("JOB_ID", jobId);
        
        jobService = new JobService(new JobCRUD());
        paymentResultHandler = new PaymentResultHandler(jobService, this);

        init();
        setupBackButton();
        setupLogoutButton();
        getJob();
        configPayPal();
        initActivityLauncher();
        setListeners();
    }

    private void setupBackButton() {
        TextView backButton = findViewById(R.id.backbutton_payment);
        backButton.setOnClickListener(v -> {
            PayPalLaunchActivity.this.startActivity(jobDetailsIntent);
            finish();
        });
    }

    public void setupLogoutButton() {
        TextView loginButton = findViewById(R.id.payment_logout);
        loginButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(PayPalLaunchActivity.this, MainActivity.class);
            PayPalLaunchActivity.this.startActivity(myIntent);
            finish();
        });
    }

    private void getJob(){
        jobService.getJob(jobId, new ResultCallback<Job>() {
            @Override
            public void onSuccess(Job result) {
                jobFound = true;
                job = result;
                paymentDetails.setText(String.format("You will pay $%d, to [EMPLOYEE] for their work employed as a %s", PAYMENT_AMOUNT, job.getTitle()));
            }

            @Override
            public void onFailure(String errorMessage) {
                jobFound = false;
                paymentDetails.setText(String.format("Job was not found"));
            }
        });
    }

    private void init() {
        payNowBtn = findViewById(R.id.payNowBtn);
        paymentDetails = findViewById(R.id.paymentDetails);
    }

    private void configPayPal() {
        //configuring paypal i.e defining we're using SANDBOX Environment and setting the paypal client id
        payPalConfig = new PayPalConfiguration()
                .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                .clientId(AppConstants.PAYPAL_CLIENT_ID);
    }

    private void initActivityLauncher() {
        activityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        final PaymentConfirmation confirmation = result.getData().getParcelableExtra(PaymentActivity.EXTRA_RESULT_CONFIRMATION);
                        if (confirmation != null) {
                            try {
                                String paymentDetails = confirmation.toJSONObject().toString(4);
                                Log.i(TAG, paymentDetails);
                                JSONObject payObj = new JSONObject(paymentDetails);
                                String state = payObj.getJSONObject("response").getString("state");
                                boolean paymentSuccess = "approved".equalsIgnoreCase(state) || "completed".equalsIgnoreCase(state);
                                paymentResultHandler.handlePaymentResult(jobId, paymentSuccess);
                                PayPalLaunchActivity.this.startActivity(jobDetailsIntent);
                            } catch (JSONException e) {
                                Log.e("Error", "an extremely unlikely failure occurred: ", e);
                                paymentResultHandler.handlePaymentResult(jobId, false);
                            }
                        }
                    } else {
                        paymentResultHandler.handlePaymentResult(jobId, false);
                    }
                });
    }

    private void setListeners() {
        payNowBtn.setOnClickListener(v -> {
            if(jobFound) {
                processPayment();
            }
        });
    }

    private void processPayment() {

        final PayPalPayment payPalPayment = new PayPalPayment(new BigDecimal(
                PAYMENT_AMOUNT), "CAD", "Purchase Goods", PayPalPayment.PAYMENT_INTENT_SALE);

        // Create Paypal Payment activity intent
        final Intent intent = new Intent(this, PaymentActivity.class);
        // Adding paypal configuration to the intent
        intent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, payPalConfig);
        // Adding paypal payment to the intent
        intent.putExtra(PaymentActivity.EXTRA_PAYMENT, payPalPayment);
        // Starting Activity Request launcher
        activityResultLauncher.launch(intent);
    }

    @Override
    public void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
