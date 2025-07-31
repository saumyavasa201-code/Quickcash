package com.example.group10.UIAutomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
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
import org.junit.runners.MethodSorters;
import org.junit.FixMethodOrder;


import java.util.regex.Pattern;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class Aa_EmployeeDashboardUIAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    private static final int TIMEOUT = 5000;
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
        intent.putExtra(USER_EMAIL_KEY, "testemployeeSaumya@gmail.com");
        ActivityScenario.launch(intent);

        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void checkIfLandingPageIsDisplayed() throws UiObjectNotFoundException {
        UiObject dashboardLabel = device.findObject(
                new UiSelector().resourceId("com.example.group10:id/job_search_title"));

        boolean exists = dashboardLabel.waitForExists(TIMEOUT);
        assertTrue("Dashboard label did not appear in time", exists);
        assertEquals("Job Search", dashboardLabel.getText());
    }

    @Test
    public void checkIfMovedFromEmployeeDashboardToLogin() throws UiObjectNotFoundException {
        UiObject logoutButton = device.findObject(new UiSelector().text("Log Out"));
        logoutButton.clickAndWaitForNewWindow();

        UiObject loginLabel = device.findObject(
                new UiSelector().resourceId("com.example.group10:id/loginTitle"));

        boolean exists = loginLabel.waitForExists(TIMEOUT);
        assertTrue("Login label did not appear in time", exists);
        assertEquals("Quick Cash", loginLabel.getText());
    }

    @Test
    public void checkIfCurrentLocationIsVisible_onMap() {
        UiObject2 allowButton = device.wait(
                Until.findObject(By.text("Only this time")), TIMEOUT);
        if (allowButton != null) {
            allowButton.click();
        }

        UiObject2 locationMarker = device.wait(
                Until.findObject(By.descContains("Current Location Marker")), TIMEOUT);

        assertNotNull("Current location is not visible on the map", locationMarker);
    }

    @Test
    public void A_checkIfPermissionDeniedIsHandled() {
        device.pressHome();
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, EmployeeDashboardActivity.class);
        intent.putExtra("USER_ROLE", Role.EMPLOYEE.name());
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ActivityScenario.launch(intent);

        UiObject2 denyButton = device.wait(
                Until.findObject(By.text("Don’t allow")), TIMEOUT);
        if (denyButton != null) {
            denyButton.click();
        }

        // Check for fallback message or error handling UI (you'll need to implement this later)
        UiObject2 fallbackMessage = device.wait(
                Until.findObject(By.textContains("Enter complete address")), TIMEOUT);

        assertNotNull("App did not show fallback message after permission denial", fallbackMessage);
    }

    @Test
    public void checkMarkersExistIfJobsPresent() {
        // By default jobs are present as per EmployeeDashboardActivity dummy data

        UiObject2 allowButton = device.wait(
                Until.findObject(By.text("Only this time")), TIMEOUT);
        if (allowButton != null) {
            allowButton.click();
        }

        // Wait for map to load and markers to appear
        device.waitForIdle(TIMEOUT);

        // Try to find any job marker
        UiObject2 jobMarker = device.wait(
                Until.findObject(By.descContains("Job Location")), 5000);

        assertNotNull("Job markers should be visible when job list is populated", jobMarker);
    }

    @Test
    public void checkIfJobDistanceIsDisplayedInList() {
        UiObject2 allowButton = device.wait(
                Until.findObject(By.text("Only this time")), TIMEOUT);
        if (allowButton != null) {
            allowButton.click();
        }

        // Wait for the location and distances to be calculated
        device.waitForIdle(TIMEOUT);

        // Find any TextView showing distance
        UiObject2 distanceText = device.wait(
                Until.findObject(By.text(Pattern.compile(".*km"))), TIMEOUT);

        assertNotNull("Distance text was not found in job list", distanceText);

        String distanceValue = distanceText.getText();
        System.out.println("Found distance text: " + distanceValue);
    }

    @Test
    public void checkIfJobDistanceIsGreaterThanZero() {
        UiObject2 allowButton = device.wait(
                Until.findObject(By.text("Only this time")), TIMEOUT);
        if (allowButton != null) {
            allowButton.click();
        }

        // Wait for UI to settle and distances to update
        device.waitForIdle(TIMEOUT);

        // Find the job distance TextView by resource ID
        UiObject2 distanceText = device.wait(
                Until.findObject(By.res("com.example.group10", "job_distance")), TIMEOUT);

        assertNotNull("Distance TextView not found", distanceText);
        String distanceStr = distanceText.getText(); // e.g., "4.27 km"
        // Remove non-numeric parts (like " km") to parse float easily
        String numericPart = distanceStr.replaceAll("[^0-9.]", "");
        float distanceValue = Float.parseFloat(numericPart);

        assertTrue("Distance should be greater than 0, but was: " + distanceValue, distanceValue > 0f);
    }

    @Test
    public void checkIfMovedFromEmployeeDashboardToJobDetailsPage() throws UiObjectNotFoundException {
        UiObject jobPosting = device.findObject(new UiSelector().text("Cybersecurity Analyst"));
        jobPosting.clickAndWaitForNewWindow();

        UiObject title = device.findObject(new UiSelector().text("Job Details"));
        assertTrue(title.exists());
    }

    @Test
    public void checkIfMovedFromEmployeeDashboardToMyApplications() throws UiObjectNotFoundException {
        UiObject applicationsButton = device.findObject(new UiSelector().text("Applications"));
        applicationsButton.clickAndWaitForNewWindow();

        UiObject title = device.findObject(new UiSelector().text("My Applications"));
        assertTrue(title.exists());
    }
}
