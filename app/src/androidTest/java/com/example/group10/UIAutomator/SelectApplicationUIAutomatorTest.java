package com.example.group10.UIAutomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static com.example.group10.config.AppConstants.JOB_ID_KEY;
import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;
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

import com.example.group10.ui.SelectApplicationActivity;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class SelectApplicationUIAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.example.group10";
    private UiDevice device;

    @Rule
    public ActivityScenarioRule<SelectApplicationActivity> activityRule =
            new ActivityScenarioRule<>(SelectApplicationActivity.class);

    @Before
    public void setup() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, SelectApplicationActivity.class);
        intent.putExtra(USER_EMAIL_KEY, "iemployer@dal.ca");
        intent.putExtra(JOB_ID_KEY, "1");
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);

        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void checkIfLandingPageIsDisplayed() {
        UiObject selectApplicationLabel = device.findObject(new UiSelector().textContains("Select an application to review"));
        assertTrue(selectApplicationLabel.exists());
    }

    @Test
    public void checkIfMovedFromSelectApplicationToApplicationDetails() throws UiObjectNotFoundException {
        UiObject spinner = device.findObject(new UiSelector().className("android.widget.Spinner"));
        spinner.click();
        UiObject option = device.findObject(new UiSelector().className("android.widget.CheckedTextView").index(1));
        option.click();

        UiObject reviewApplicationButton = device.findObject(new UiSelector().text("Review Application"));
        reviewApplicationButton.clickAndWaitForNewWindow();
        UiObject newPageAcceptButton = device.findObject(new UiSelector().text("Accept"));
        assertTrue(newPageAcceptButton.exists());
    }
}
