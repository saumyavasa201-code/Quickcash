package com.example.group10;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;

public class UIAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.example.group10";
    private UiDevice device;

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
    public void checkIfLandingPageIsDisplayed() {
        UiObject title = device.findObject(new UiSelector().text("Quick Cash"));
        assertTrue(title.exists());
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        assertTrue(emailBox.exists());
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        assertTrue(passwordBox.exists());
        UiObject forgetPasswordButton = device.findObject(new UiSelector().text("Forgot Password?"));
        assertTrue(forgetPasswordButton.exists());
        UiObject resetPasswordText = device.findObject(new UiSelector().text("Don't have an account?"));
        assertTrue(resetPasswordText.exists());
        UiObject createAccountButton = device.findObject(new UiSelector().text("Create Account"));
        assertTrue(createAccountButton.exists());
    }

    @Test
    public void checkIfMovedFromLoginToDashboard() throws UiObjectNotFoundException {
        // TODO: Add Mockito
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText("test@example.com");
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        passwordBox.setText("Pass123!");
        UiObject loginButton = device.findObject(new UiSelector().text("Login"));
        loginButton.clickAndWaitForNewWindow();
        UiObject dashboardLabel = device.findObject(new UiSelector().textContains("Dashboard"));
        assertTrue(dashboardLabel.exists());
    }

    @Test
    public void checkIfMovedFromLoginToResetPassword() throws UiObjectNotFoundException {
        // TODO: Add Mockito
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText("test@example.com");
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        passwordBox.setText("Pass123!");
        UiObject loginButton = device.findObject(new UiSelector().text("Forgot Password?"));
        loginButton.clickAndWaitForNewWindow();
        UiObject resetPasswordLabel = device.findObject(new UiSelector().textContains("Reset Password"));
        assertTrue(resetPasswordLabel.exists());
    }

    @Test
    public void checkIfMovedFromLoginToCreateAccount() throws UiObjectNotFoundException {
        // TODO: Add Mockito
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText("test@example.com");
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        passwordBox.setText("Pass123!");
        UiObject loginButton = device.findObject(new UiSelector().text("Create Account"));
        loginButton.clickAndWaitForNewWindow();
        UiObject createAccountLabel = device.findObject(new UiSelector().textContains("Create Account Page"));
        assertTrue(createAccountLabel.exists());
    }
}
