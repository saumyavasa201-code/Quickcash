package com.example.group10.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.isEmptyOrNullString;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.example.group10.R;
import com.example.group10.config.AppConstants;
import com.example.group10.ui.ApplicationDetailsActivity;
import com.example.group10.ui.JobDetailActivity;

import java.io.IOException;

/**
 * Espresso tests for JobDetailActivity covering UI interactions and user scenarios.
 * These tests focus on the "job not found" scenario since the JobService doesn't have test data.
 */
@RunWith(AndroidJUnit4.class)
public class JobDetailEspressoTest {

    @Before
    public void setUp() {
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

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ApplicationDetailsActivity.class);
        ActivityScenario.launch(intent);
    }

    @After
    public void tearDown() {
        Intents.release();
    }

    @Test
    public void jobNotFoundMessageDisplayed_whenJobDoesNotExist() {
        // Launch activity with non-existent job ID
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobDetailActivity.class);
        intent.putExtra("JOB_ID", "nonexistent_job_12345");
        intent.putExtra("IS_EMPLOYEE", true);
        intent.putExtra(USER_EMAIL_KEY, "test@example.com");
        
        ActivityScenario.launch(intent);
        
        // Verify job not found message is displayed
        onView(withId(R.id.jobNotFoundMessage))
                .check(matches(isDisplayed()))
                .check(matches(withText("Job not found")));
        
        // Verify return to list button is displayed
        onView(withId(R.id.returnToListButton))
                .check(matches(isDisplayed()))
                .check(matches(withText("Return to Job List")));
    }

    @Test
    public void activityHandlesNullJobId() {
        // Launch activity without job ID
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobDetailActivity.class);
        // No JOB_ID extra
        intent.putExtra("IS_EMPLOYEE", true);
        intent.putExtra(USER_EMAIL_KEY, "test@example.com");

        ActivityScenario.launch(intent);
        
        // Verify job not found layout is displayed
        onView(withId(R.id.jobNotFoundMessage))
                .check(matches(isDisplayed()))
                .check(matches(withText("Job not found")));
    }

    /* //TODO: This needs to go in the UI automator and check that it arrived at the job search page
    @Test
    public void returnToListButtonFunctionality() {
        // Launch activity with non-existent job to trigger job not found layout
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobDetailActivity.class);
        intent.putExtra("JOB_ID", "nonexistent_job_12345");
        
        ActivityScenario<JobDetailActivity> scenario = ActivityScenario.launch(intent);
        
        // Click return to list button
        onView(withId(R.id.returnToListButton))
                .perform(click());
        
        // Verify activity finishes
        scenario.onActivity(activity -> {
            assertTrue(activity.isFinishing());
        });
    }
    */

    @Test
    public void activityLaunchesSuccessfully_withValidIntent() {
        // Launch activity with any job ID (will show job not found since no data)
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobDetailActivity.class);
        intent.putExtra("JOB_ID", "test_job_12345");
        intent.putExtra("IS_EMPLOYEE", true);
        intent.putExtra(USER_EMAIL_KEY, "test@example.com");
        
        ActivityScenario.launch(intent);
        
        // Verify activity launches and shows job not found layout
        onView(withId(R.id.jobNotFoundMessage))
                .check(matches(isDisplayed()));
    }

    @Test
    public void activityHandlesEmptyJobId() {
        // Launch activity with empty job ID
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobDetailActivity.class);
        intent.putExtra("JOB_ID", "");
        intent.putExtra("IS_EMPLOYEE", true);
        intent.putExtra(USER_EMAIL_KEY, "test@example.com");
        
        ActivityScenario.launch(intent);
        
        // Verify job not found layout is displayed
        onView(withId(R.id.jobNotFoundMessage))
                .check(matches(isDisplayed()))
                .check(matches(withText("Job not found")));
    }

    @Test
    public void jobDetailsDisplayed_whenJobExists() {
        // Launch activity with existing job ID (should match Firebase test data)
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobDetailActivity.class);
        intent.putExtra("JOB_ID", "-OWMlz7jkEFksAb5eP9L");
        intent.putExtra("IS_EMPLOYEE", true);
        intent.putExtra(USER_EMAIL_KEY, "testemployeeSaumya@gmail.com");

        ActivityScenario.launch(intent);

        // Check that job title is displayed and not empty
        onView(withId(R.id.jobTitle))
                .check(matches(isDisplayed()))
                .check(matches(withText(not(isEmptyOrNullString()))));

        // Check that job description is displayed and not empty
        onView(withId(R.id.jobDescription))
                .check(matches(isDisplayed()))
                .check(matches(withText(not(isEmptyOrNullString()))));

        // Check that job category is displayed and not empty
        onView(withId(R.id.jobCategory))
                .check(matches(isDisplayed()))
                .check(matches(withText(not(isEmptyOrNullString()))));

        // Check that job location is displayed and not empty
        onView(withId(R.id.jobLocation))
                .check(matches(isDisplayed()))
                .check(matches(withText(not(isEmptyOrNullString()))));

        // Check that the action button is displayed and enabled
        onView(withId(R.id.actionButton))
                .check(matches(isDisplayed()))
                .check(matches(isEnabled()));
    }

    @Test
    public void markAsCompleteDisplayed_whenUserAccepted() {
        // Launch activity with existing job ID (should match Firebase test data)
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobDetailActivity.class);
        intent.putExtra("JOB_ID", "-OWMlz7jkEFksAb5eP9L");
        intent.putExtra("IS_EMPLOYEE", true);
        intent.putExtra(USER_EMAIL_KEY, "testemployeeSaumya@gmail.com");

        ActivityScenario.launch(intent);

        // Verify mark as complete button is displayed
        onView(withId(R.id.actionButton))
                .check(matches(isDisplayed()))
                .check(matches(withText(AppConstants.MARK_AS_COMPLETE)));
        }
} 