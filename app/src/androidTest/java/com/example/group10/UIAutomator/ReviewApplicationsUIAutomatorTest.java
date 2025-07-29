package com.example.group10.UIAutomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.group10.ui.ReviewApplicationsActivity;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

public class ReviewApplicationsUIAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.example.group10";
    private UiDevice device;

    @Before
    public void setup() {
        // Pre grant location permissions to avoid blocking popups
        Context context = ApplicationProvider.getApplicationContext();
        String packageName = context.getPackageName();

        try {
            InstrumentationRegistry.getInstrumentation().getUiAutomation()
                    .executeShellCommand("pm grant " + packageName + " android.permission.ACCESS_FINE_LOCATION")
                    .close();

            InstrumentationRegistry.getInstrumentation().getUiAutomation()
                    .executeShellCommand("pm grant " + packageName + " android.permission.ACCESS_COARSE_LOCATION")
                    .close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        device = UiDevice.getInstance(getInstrumentation());
        Intent intent = new Intent(context, ReviewApplicationsActivity.class);
        intent.putExtra(USER_EMAIL_KEY, "jobtest@dal.ca");
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);

        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void checkIfLandingPageIsDisplayed() {
        UiObject reviewApplicationsLabel = device.findObject(new UiSelector().textContains("Select a job to view details"));
        assertTrue(reviewApplicationsLabel.exists());
    }

    @Test
    public void checkIfMovedFromReviewApplicationsToJobDetails() throws UiObjectNotFoundException {
        UiObject spinner = device.findObject(new UiSelector().className("android.widget.Spinner"));
        spinner.click();
        UiObject option = device.findObject(new UiSelector().className("android.widget.CheckedTextView").index(1));
        option.click();

        UiObject actionButton = device.findObject(new UiSelector().text("View Details"));
        actionButton.clickAndWaitForNewWindow();
        UiObject newPageLabel = device.findObject(new UiSelector().textContains("Job Details"));
        assertTrue(newPageLabel.exists());
    }
}
