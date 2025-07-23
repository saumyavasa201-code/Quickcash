package com.example.group10.ui;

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
import com.example.group10.payment.PaymentResultHandler;
import com.example.group10.services.JobService;
import com.example.group10.crud.JobCRUD;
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
    private EditText enterAmtET;
    private Button payNowBtn;
    private TextView paymentStatusTV;

    // Payment handling
    private String jobId;
    private JobService jobService;
    private PaymentResultHandler paymentResultHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_paypal_launch);

        // Get job ID from intent - handle null case for testing
        jobId = getIntent().getStringExtra("JOB_ID");
        if (jobId == null) {
            jobId = "test_job_123"; // Default for testing
        }
        
        jobService = new JobService(new JobCRUD());
        paymentResultHandler = new PaymentResultHandler(jobService, this);

        init();
        configPayPal();
        initActivityLauncher();
        setListeners();
    }

    private void init() {
        //initializing ui elements
        enterAmtET = findViewById(R.id.enterAmtET);
        payNowBtn = findViewById(R.id.payNowBtn);
        paymentStatusTV = findViewById(R.id.paymentStatusTV);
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
        payNowBtn.setOnClickListener(v -> processPayment());
    }

    private void processPayment() {
        final String amount = enterAmtET.getText().toString().trim();

        // Validate amount
        if (amount.isEmpty()) {
            Toast.makeText(this, "Amount is required", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            BigDecimal amountValue = new BigDecimal(amount);
            if (amountValue.compareTo(BigDecimal.ZERO) <= 0) {
                Toast.makeText(this, "Amount must be greater than 0", Toast.LENGTH_LONG).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount format", Toast.LENGTH_LONG).show();
            return;
        }

        final PayPalPayment payPalPayment = new PayPalPayment(new BigDecimal(
                amount), "CAD", "Purchase Goods", PayPalPayment.PAYMENT_INTENT_SALE);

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
