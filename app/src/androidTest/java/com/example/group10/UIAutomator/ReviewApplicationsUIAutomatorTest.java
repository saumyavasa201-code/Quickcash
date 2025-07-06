package com.example.group10.UIAutomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.group10.ui.ReviewApplicationsActivity;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class ReviewApplicationsUIAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.example.group10";
    private UiDevice device;

    @Rule
    public ActivityScenarioRule<ReviewApplicationsActivity> activityRule =
            new ActivityScenarioRule<>(ReviewApplicationsActivity.class);

    @Before
    public void setup() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, ReviewApplicationsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);

        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void checkIfLandingPageIsDisplayed() {
        UiObject reviewApplicationsLabel = device.findObject(new UiSelector().textContains("Select a job to view applications"));
        assertTrue(reviewApplicationsLabel.exists());
    }

    @Test
    public void checkIfMovedFromReviewApplicationsToSelectApplication() throws UiObjectNotFoundException {
        UiObject spinner = device.findObject(new UiSelector().className("android.widget.Spinner"));
        spinner.click();
        UiObject option = device.findObject(new UiSelector().className("android.widget.CheckedTextView").index(0));
        option.click();

        UiObject viewApplicationsButton = device.findObject(new UiSelector().text("View Applications"));
        viewApplicationsButton.clickAndWaitForNewWindow();
        UiObject newPageLabel = device.findObject(new UiSelector().textContains("Select an application to review"));
        assertTrue(newPageLabel.exists());
    }
}
