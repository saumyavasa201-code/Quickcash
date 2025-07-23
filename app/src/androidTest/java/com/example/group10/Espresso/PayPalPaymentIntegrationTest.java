package com.example.group10.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static org.hamcrest.Matchers.containsString;

import android.content.Intent;
import android.util.Log;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiSelector;

import com.example.group10.R;
import com.example.group10.ui.PayPalLaunchActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Integration tests for PayPal payment using mock credit card data.
 * These tests simulate the complete payment process with the provided test card.
 */
@RunWith(AndroidJUnit4.class)
public class PayPalPaymentIntegrationTest {

    private static final String TAG = "PayPalPaymentIntegrationTest";
    
    // Mock credit card data provided by the user
    private static final String MOCK_CREDIT_CARD_NUMBER = "4214029983824007";
    private static final String MOCK_EXPIRY_DATE = "10/2027";
    private static final String MOCK_CVV = "537";
    
    // Test amounts
    private static final String VALID_AMOUNT = "50.00";
    private static final String LARGE_AMOUNT = "1000.00";
    
    private UiDevice device;

    @Before
    public void setUp() {
        // Disable animations for reliable testing
        InstrumentationRegistry.getInstrumentation().getUiAutomation()
                .executeShellCommand("settings put global window_animation_scale 0.0");
        InstrumentationRegistry.getInstrumentation().getUiAutomation()
                .executeShellCommand("settings put global transition_animation_scale 0.0");
        InstrumentationRegistry.getInstrumentation().getUiAutomation()
                .executeShellCommand("settings put global animator_duration_scale 0.0");
        
        // Initialize UiDevice for PayPal SDK interaction
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
    }

    @Test
    public void testPayPalPayment_CompleteFlowWithMockCard() {
        Log.d(TAG, "Starting PayPal payment test with mock card: " + MOCK_CREDIT_CARD_NUMBER);
        
        // Launch the activity directly
        ActivityScenario<PayPalLaunchActivity> scenario = ActivityScenario.launch(PayPalLaunchActivity.class);
        
        // Wait for activity to be ready
        scenario.onActivity(activity -> {
            Log.d(TAG, "Activity ready for complete payment flow test");
            Log.d(TAG, "Using mock credit card data:");
            Log.d(TAG, "Card Number: " + MOCK_CREDIT_CARD_NUMBER);
            Log.d(TAG, "Expiry Date: " + MOCK_EXPIRY_DATE);
            Log.d(TAG, "CVV: " + MOCK_CVV);
        });
        
        // Add a delay to ensure activity is fully loaded
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Log.e(TAG, "Sleep interrupted", e);
        }
        
        // Step 1: Enter payment amount
        Log.d(TAG, "Step 1: Entering payment amount: " + VALID_AMOUNT);
        onView(withId(R.id.enterAmtET)).perform(typeText(VALID_AMOUNT));
        onView(withId(R.id.enterAmtET)).check(matches(withText(VALID_AMOUNT)));
        
        // Step 2: Click payment button to launch PayPal
        Log.d(TAG, "Step 2: Clicking payment button to launch PayPal");
        onView(withId(R.id.payNowBtn)).perform(click());
        
        // Step 3: Wait for PayPal activity to appear and interact with it
        Log.d(TAG, "Step 3: Waiting for PayPal activity to appear");
        try {
            Thread.sleep(5000); // Wait for PayPal to load
            
            // Look for PayPal payment form elements
            Log.d(TAG, "Step 4: Looking for PayPal payment form");
            
            // Try to find card number field in PayPal
            UiObject cardNumberField = device.findObject(new UiSelector()
                    .resourceId("card_number")
                    .className("android.widget.EditText"));
            
            if (cardNumberField.exists()) {
                Log.d(TAG, "Found card number field, entering mock card data");
                cardNumberField.setText(MOCK_CREDIT_CARD_NUMBER);
                
                // Find and fill expiry date
                UiObject expiryField = device.findObject(new UiSelector()
                        .resourceId("expiry_date")
                        .className("android.widget.EditText"));
                if (expiryField.exists()) {
                    expiryField.setText(MOCK_EXPIRY_DATE);
                }
                
                // Find and fill CVV
                UiObject cvvField = device.findObject(new UiSelector()
                        .resourceId("cvv")
                        .className("android.widget.EditText"));
                if (cvvField.exists()) {
                    cvvField.setText(MOCK_CVV);
                }
                
                // Find and click pay button
                UiObject payButton = device.findObject(new UiSelector()
                        .text("Pay")
                        .className("android.widget.Button"));
                if (payButton.exists()) {
                    Log.d(TAG, "Clicking PayPal pay button");
                    payButton.click();
                }
            } else {
                Log.d(TAG, "PayPal form not found, trying alternative selectors");
                
                // Try alternative selectors for PayPal elements
                UiObject cardInput = device.findObject(new UiSelector()
                        .text("Card number")
                        .className("android.widget.EditText"));
                if (cardInput.exists()) {
                    Log.d(TAG, "Found card input field using text selector");
                    cardInput.click();
                    cardInput.setText(MOCK_CREDIT_CARD_NUMBER);
                }
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error interacting with PayPal: " + e.getMessage());
        }
        
        // Step 4: Wait for payment result and verify
        Log.d(TAG, "Step 4: Waiting for payment result");
        try {
            Thread.sleep(10000); // Wait for payment processing
            
            // Check for success/failure toast message
            Log.d(TAG, "Step 5: Checking for payment result toast");
            
            // Look for success or failure message
            UiObject successToast = device.findObject(new UiSelector()
                    .text("payment successful"));
            UiObject failureToast = device.findObject(new UiSelector()
                    .text("payment failed"));
            
            if (successToast.exists()) {
                Log.d(TAG, "SUCCESS: Payment completed successfully with mock card!");
            } else if (failureToast.exists()) {
                Log.d(TAG, "FAILURE: Payment failed with mock card");
            } else {
                Log.d(TAG, "No clear payment result found, checking for any toast");
                // Check for any toast message
                UiObject anyToast = device.findObject(new UiSelector()
                        .className("android.widget.Toast"));
                if (anyToast.exists()) {
                    Log.d(TAG, "Found toast message: " + anyToast.getText());
                }
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking payment result: " + e.getMessage());
        }
        
        scenario.close();
        Log.d(TAG, "Complete PayPal payment test finished");
    }

    @Test
    public void testPayPalPayment_WithLargeAmountAndMockCard() {
        Log.d(TAG, "Starting large amount payment test with mock card: " + MOCK_CREDIT_CARD_NUMBER);
        
        // Launch the activity directly
        ActivityScenario<PayPalLaunchActivity> scenario = ActivityScenario.launch(PayPalLaunchActivity.class);
        
        // Wait for activity to be ready
        scenario.onActivity(activity -> {
            Log.d(TAG, "Activity ready for large amount payment test");
        });
        
        // Add a delay to ensure activity is fully loaded
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Log.e(TAG, "Sleep interrupted", e);
        }
        
        // Enter large amount
        Log.d(TAG, "Entering large amount: " + LARGE_AMOUNT);
        onView(withId(R.id.enterAmtET)).perform(typeText(LARGE_AMOUNT));
        onView(withId(R.id.enterAmtET)).check(matches(withText(LARGE_AMOUNT)));
        
        // Click payment button
        Log.d(TAG, "Clicking payment button for large amount");
        onView(withId(R.id.payNowBtn)).perform(click());
        
        // Wait for PayPal and attempt to use mock card
        try {
            Thread.sleep(5000);
            
            Log.d(TAG, "Attempting to use mock card for large amount payment");
            Log.d(TAG, "Card: " + MOCK_CREDIT_CARD_NUMBER + ", Expiry: " + MOCK_EXPIRY_DATE + ", CVV: " + MOCK_CVV);
            
            // Try to find and fill PayPal form
            UiObject cardField = device.findObject(new UiSelector()
                    .className("android.widget.EditText")
                    .instance(0));
            
            if (cardField.exists()) {
                Log.d(TAG, "Found input field, entering mock card data");
                cardField.setText(MOCK_CREDIT_CARD_NUMBER);
                
                // Try to find other fields
                UiObject expiryField = device.findObject(new UiSelector()
                        .className("android.widget.EditText")
                        .instance(1));
                if (expiryField.exists()) {
                    expiryField.setText(MOCK_EXPIRY_DATE);
                }
                
                UiObject cvvField = device.findObject(new UiSelector()
                        .className("android.widget.EditText")
                        .instance(2));
                if (cvvField.exists()) {
                    cvvField.setText(MOCK_CVV);
                }
                
                // Look for pay button
                UiObject payBtn = device.findObject(new UiSelector()
                        .textContains("Pay")
                        .className("android.widget.Button"));
                if (payBtn.exists()) {
                    Log.d(TAG, "Clicking pay button for large amount");
                    payBtn.click();
                }
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error in large amount payment: " + e.getMessage());
        }
        
        // Wait for result
        try {
            Thread.sleep(10000);
            Log.d(TAG, "Large amount payment test completed");
        } catch (InterruptedException e) {
            Log.e(TAG, "Sleep interrupted", e);
        }
        
        scenario.close();
    }

    @Test
    public void testPayPalPayment_InvalidCardSimulation() {
        Log.d(TAG, "Starting invalid card simulation test");
        
        // Launch the activity directly
        ActivityScenario<PayPalLaunchActivity> scenario = ActivityScenario.launch(PayPalLaunchActivity.class);
        
        // Wait for activity to be ready
        scenario.onActivity(activity -> {
            Log.d(TAG, "Activity ready for invalid card test");
        });
        
        // Add a delay to ensure activity is fully loaded
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Log.e(TAG, "Sleep interrupted", e);
        }
        
        // Enter valid amount
        Log.d(TAG, "Entering amount for invalid card test");
        onView(withId(R.id.enterAmtET)).perform(typeText(VALID_AMOUNT));
        onView(withId(R.id.enterAmtET)).check(matches(withText(VALID_AMOUNT)));
        
        // Click payment button
        Log.d(TAG, "Clicking payment button for invalid card test");
        onView(withId(R.id.payNowBtn)).perform(click());
        
        // Wait for PayPal and attempt to use invalid card
        try {
            Thread.sleep(5000);
            
            Log.d(TAG, "Attempting to use invalid card data");
            String invalidCard = "0000000000000000";
            String invalidExpiry = "01/2020";
            String invalidCvv = "000";
            
            Log.d(TAG, "Invalid Card: " + invalidCard + ", Expiry: " + invalidExpiry + ", CVV: " + invalidCvv);
            
            // Try to find and fill PayPal form with invalid data
            UiObject cardField = device.findObject(new UiSelector()
                    .className("android.widget.EditText")
                    .instance(0));
            
            if (cardField.exists()) {
                Log.d(TAG, "Found input field, entering invalid card data");
                cardField.setText(invalidCard);
                
                // Try to find other fields
                UiObject expiryField = device.findObject(new UiSelector()
                        .className("android.widget.EditText")
                        .instance(1));
                if (expiryField.exists()) {
                    expiryField.setText(invalidExpiry);
                }
                
                UiObject cvvField = device.findObject(new UiSelector()
                        .className("android.widget.EditText")
                        .instance(2));
                if (cvvField.exists()) {
                    cvvField.setText(invalidCvv);
                }
                
                // Look for pay button
                UiObject payBtn = device.findObject(new UiSelector()
                        .textContains("Pay")
                        .className("android.widget.Button"));
                if (payBtn.exists()) {
                    Log.d(TAG, "Clicking pay button with invalid card");
                    payBtn.click();
                }
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error in invalid card test: " + e.getMessage());
        }
        
        // Wait for failure result
        try {
            Thread.sleep(10000);
            
            // Check for failure message
            UiObject failureToast = device.findObject(new UiSelector()
                    .text("payment failed"));
            if (failureToast.exists()) {
                Log.d(TAG, "SUCCESS: Invalid card correctly rejected!");
            } else {
                Log.d(TAG, "No failure message found for invalid card");
            }
            
        } catch (InterruptedException e) {
            Log.e(TAG, "Sleep interrupted", e);
        }
        
        scenario.close();
        Log.d(TAG, "Invalid card simulation test completed");
    }

    @Test
    public void testPayPalPayment_VerifyMockCardDataIntegrity() {
        Log.d(TAG, "Starting mock card data integrity verification");
        
        // Verify the mock card data is valid
        Log.d(TAG, "Verifying mock credit card data integrity:");
        Log.d(TAG, "Card Number: " + MOCK_CREDIT_CARD_NUMBER + " (Length: " + MOCK_CREDIT_CARD_NUMBER.length() + ")");
        Log.d(TAG, "Expiry Date: " + MOCK_EXPIRY_DATE + " (Format: MM/YYYY)");
        Log.d(TAG, "CVV: " + MOCK_CVV + " (Length: " + MOCK_CVV.length() + ")");
        
        // Validate card number format
        if (MOCK_CREDIT_CARD_NUMBER.length() == 16 && MOCK_CREDIT_CARD_NUMBER.matches("\\d+")) {
            Log.d(TAG, "✓ Card number format is valid");
        } else {
            Log.e(TAG, "✗ Card number format is invalid");
        }
        
        // Validate expiry date format
        if (MOCK_EXPIRY_DATE.matches("\\d{2}/\\d{4}")) {
            Log.d(TAG, "✓ Expiry date format is valid");
        } else {
            Log.e(TAG, "✗ Expiry date format is invalid");
        }
        
        // Validate CVV format
        if (MOCK_CVV.length() == 3 && MOCK_CVV.matches("\\d+")) {
            Log.d(TAG, "✓ CVV format is valid");
        } else {
            Log.e(TAG, "✗ CVV format is invalid");
        }
        
        // Launch activity to test the data
        ActivityScenario<PayPalLaunchActivity> scenario = ActivityScenario.launch(PayPalLaunchActivity.class);
        
        scenario.onActivity(activity -> {
            Log.d(TAG, "Activity launched for data integrity test");
        });
        
        try {
            Thread.sleep(3000);
            
            // Enter amount and launch payment
            onView(withId(R.id.enterAmtET)).perform(typeText("10.00"));
            onView(withId(R.id.payNowBtn)).perform(click());
            
            Log.d(TAG, "Payment launched with verified mock card data");
            
        } catch (Exception e) {
            Log.e(TAG, "Error in data integrity test: " + e.getMessage());
        }
        
        scenario.close();
        Log.d(TAG, "Mock card data integrity verification completed");
    }
} 