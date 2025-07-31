package com.example.group10.UIAutomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.group10.ui.PayPalLaunchActivity;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class PaymentUIAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    private UiDevice device;
    final String launcherPackage = "com.example.group10";

    private static final String MOCK_CREDIT_CARD_NUMBER = "4214029983824007";
    private static final String MOCK_EXPIRY_DATE = "10/27";
    private static final String MOCK_CVV = "537";

    @Before
    public void setup() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(launcherPackage);
        assert launchIntent != null;
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launchIntent);
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void testPaymentSuccess() throws UiObjectNotFoundException {
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, PayPalLaunchActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);

        // Wait for activity to load
        device.waitForIdle(3000);

        UiObject payNowButton = device.findObject(new UiSelector().text("Go to payment details"));
        payNowButton.click();

        // Wait for PayPal UI
        device.waitForIdle(10000);

        UiObject payWithCardButton = device.findObject(new UiSelector().text("Pay with Card"));
        payWithCardButton.click();

        // Wait for PayPal UI
        device.waitForIdle(5000);

        UiObject cameraPermissionsButton = device.findObject(new UiSelector().text("Don’t allow"));
        cameraPermissionsButton.click();

        device.waitForIdle(5000);

        UiObject cardField = device.findObject(new UiSelector().text("1234 5678 1234 5678"));
        UiObject expiryField = device.findObject(new UiSelector().text("MM/YY"));
        UiObject cvvField = device.findObject(new UiSelector().text("123"));
        UiObject payButton = device.findObject(new UiSelector().text("Done"));

        if (cardField.exists()) cardField.setText(MOCK_CREDIT_CARD_NUMBER);
        if (expiryField.exists()) expiryField.setText(MOCK_EXPIRY_DATE);
        if (cvvField.exists()) cvvField.setText(MOCK_CVV);
        payButton.click();

        UiObject chargeButton = device.findObject(new UiSelector().text("Charge Card"));
        chargeButton.click();

        UiObject locationPermissionsButton = device.findObject(new UiSelector().text("Don’t allow"));
        locationPermissionsButton.click();

        UiObject paymentSuccessMessage = device.findObject(new UiSelector().text("Job Paid"));
        assertTrue("Error", paymentSuccessMessage.waitForExists(5000));
    }
} 