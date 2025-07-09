package com.example.group10.UIAutomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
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

import com.example.group10.ui.ApplicationDetailsActivity;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class ApplicationDetailsUIAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.example.group10";
    private UiDevice device;

    @Rule
    public ActivityScenarioRule<ApplicationDetailsActivity> activityRule =
            new ActivityScenarioRule<>(ApplicationDetailsActivity.class);

    @Before
    public void setup() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, ApplicationDetailsActivity.class);
        intent.putExtra(USER_EMAIL_KEY, "jobtest@dal.ca");
        intent.putExtra("selectedJobId", "newJobId");
        intent.putExtra("applicationId", "-OUfibjVF1_RLoVmQE-7");
        intent.putExtra("subjectLine", "testSubjectLine");
        intent.putExtra("coverLetter", "testCoverLetter");
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);

        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void checkIfLandingPageIsDisplayed() {
        UiObject acceptApplicationButton = device.findObject(new UiSelector().text("Accept"));
        assertTrue(acceptApplicationButton.exists());
    }

    @Test
    public void checkIfMovedFromApplicationDetailsToReviewApplicationsOnAccept() throws UiObjectNotFoundException {
        UiObject acceptApplicationButton = device.findObject(new UiSelector().text("Accept"));
        acceptApplicationButton.clickAndWaitForNewWindow();
        UiObject newPageLabel = device.findObject(new UiSelector().textContains("Select a job to view applications"));
        assertTrue(newPageLabel.exists());
    }

    @Test
    public void checkIfMovedFromApplicationDetailsToReviewApplicationsOnDecline() throws UiObjectNotFoundException {
        UiObject declineApplicationButton = device.findObject(new UiSelector().text("Decline"));
        declineApplicationButton.clickAndWaitForNewWindow();
        UiObject newPageLabel = device.findObject(new UiSelector().textContains("Select a job to view applications"));
        assertTrue(newPageLabel.exists());
    }
}
