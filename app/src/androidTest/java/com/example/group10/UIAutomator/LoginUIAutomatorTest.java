package com.example.group10.UIAutomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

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

import com.example.group10.ui.MainActivity;
import com.example.group10.auth.ILoginAuthenticator;
import com.example.group10.models.Role;
import com.example.group10.util.ResultCallback;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;

public class LoginUIAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.example.group10";
    private UiDevice device;

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Rule
    public MockitoRule rule = MockitoJUnit.rule();

    @Mock
    private ILoginAuthenticator mockAuthenticator;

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
    public void checkIfMovedFromLoginToEmployeeDashboard() throws UiObjectNotFoundException {
        doAnswer(invocation -> {
            ResultCallback<Role> callback = invocation.getArgument(2);
            callback.onSuccess(Role.EMPLOYEE);
            return null;
        }).when(mockAuthenticator).login(anyString(), anyString(), any(ResultCallback.class));

        ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class);
        scenario.onActivity(activity -> activity.setAuthenticator(mockAuthenticator));

        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText("test@example.com");
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        passwordBox.setText("Pass123!");
        UiObject loginButton = device.findObject(new UiSelector().text("Login"));
        loginButton.clickAndWaitForNewWindow();
        UiObject dashboardLabel = device.findObject(new UiSelector().textContains("Job Search"));
        assertTrue(dashboardLabel.exists());
    }

    @Test
    public void checkIfMovedFromLoginToEmployerDashboard() throws UiObjectNotFoundException {
        doAnswer(invocation -> {
            ResultCallback<Role> callback = invocation.getArgument(2);
            callback.onSuccess(Role.EMPLOYER);
            return null;
        }).when(mockAuthenticator).login(anyString(), anyString(), any(ResultCallback.class));

        ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class);
        scenario.onActivity(activity -> activity.setAuthenticator(mockAuthenticator));

        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText("test@example.com");
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        passwordBox.setText("Pass123!");
        UiObject loginButton = device.findObject(new UiSelector().text("Login"));
        loginButton.clickAndWaitForNewWindow();
        UiObject dashboardLabel = device.findObject(new UiSelector().textContains("Job Postings"));
        assertTrue(dashboardLabel.exists());
    }

    @Test
    public void checkIfMovedFromLoginToResetPassword() throws UiObjectNotFoundException {
        UiObject resetPasswordButton = device.findObject(new UiSelector().text("Forgot Password?"));
        resetPasswordButton.clickAndWaitForNewWindow();
        UiObject resetPasswordLabel = device.findObject(new UiSelector().textContains("Reset Password"));
        assertTrue(resetPasswordLabel.exists());
    }

    @Test
    public void checkIfMovedFromLoginToCreateAccount() throws UiObjectNotFoundException {
        UiObject createAccountButton = device.findObject(new UiSelector().text("Create Account"));
        createAccountButton.clickAndWaitForNewWindow();
        UiObject createAccountLabel = device.findObject(new UiSelector().textContains("SIGN UP"));
        assertTrue(createAccountLabel.exists());
    }
}
