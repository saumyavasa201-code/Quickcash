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

import com.example.group10.models.Role;
import com.example.group10.ui.EmployeeDashboardActivity;
import com.example.group10.ui.MainActivity;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;

public class EmployeeDashboardUIAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.example.group10";
    private UiDevice device;

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Rule
    public MockitoRule rule = MockitoJUnit.rule();

    @Before
    public void setup() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(launcherPackage);
        assert launchIntent != null;
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launchIntent);

        Intent intent = new Intent(context, EmployeeDashboardActivity.class);
        intent.putExtra("USER_ROLE", Role.EMPLOYEE.name());
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        ActivityScenario.launch(intent);

        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void checkIfLandingPageIsDisplayed() {
        UiObject dashboardLabel = device.findObject(new UiSelector().textContains("Employee"));
        assertTrue(dashboardLabel.exists());
    }

    @Test
    public void checkIfMovedFromEmployeeDashboardToLogin() throws UiObjectNotFoundException {
        UiObject logoutButton = device.findObject(new UiSelector().text("Log Out"));
        logoutButton.clickAndWaitForNewWindow();

        UiObject title = device.findObject(new UiSelector().text("Quick Cash"));
        assertTrue(title.exists());
    }

    @Test
    public void checkIfMovedFromEmployeeDashboardToJobDetailsPage() throws UiObjectNotFoundException {

    }
}
