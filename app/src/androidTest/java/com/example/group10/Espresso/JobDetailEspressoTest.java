package com.example.group10.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.isEmptyOrNullString;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.example.group10.R;
import com.example.group10.ui.ApplicationDetailsActivity;
import com.example.group10.ui.EmployeeDashboardActivity;
import com.example.group10.ui.JobApplicationActivity;
import com.example.group10.ui.JobDetailActivity;

/**
 * Espresso tests for JobDetailActivity covering UI interactions and user scenarios.
 * These tests focus on the "job not found" scenario since the JobService doesn't have test data.
 */
@RunWith(AndroidJUnit4.class)
public class JobDetailEspressoTest {

    private static final int TIMEOUT = 5000;

    private ActivityScenario<JobDetailActivity> scenario;

    @Before
    public void setUp() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ApplicationDetailsActivity.class);
        scenario = ActivityScenario.launch(intent);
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
        
        ActivityScenario<JobDetailActivity> scenario = ActivityScenario.launch(intent);
        
        // Wait a bit for the activity to load and handle the job loading
        try {
            Thread.sleep(TIMEOUT);
        } catch (InterruptedException e) {
            // Ignore
        }
        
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
        
        ActivityScenario<JobDetailActivity> scenario = ActivityScenario.launch(intent);
        
        // Wait a bit for the activity to load and handle the job loading
        try {
            Thread.sleep(TIMEOUT);
        } catch (InterruptedException e) {
            // Ignore
        }
        
        // Verify job not found layout is displayed
        onView(withId(R.id.jobNotFoundMessage))
                .check(matches(isDisplayed()))
                .check(matches(withText("Job not found")));
    }

    @Test
    public void returnToListButtonFunctionality() {
        // Launch activity with non-existent job to trigger job not found layout
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobDetailActivity.class);
        intent.putExtra("JOB_ID", "nonexistent_job_12345");
        
        ActivityScenario<JobDetailActivity> scenario = ActivityScenario.launch(intent);
        
        // Wait a bit for the activity to load and handle the job loading
        try {
            Thread.sleep(TIMEOUT);
        } catch (InterruptedException e) {
            // Ignore
        }
        
        // Click return to list button
        onView(withId(R.id.returnToListButton))
                .perform(click());
        
        // Verify activity finishes
        scenario.onActivity(activity -> {
            assertTrue(activity.isFinishing());
        });
    }

    @Test
    public void activityLaunchesSuccessfully_withValidIntent() {
        // Launch activity with any job ID (will show job not found since no data)
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobDetailActivity.class);
        intent.putExtra("JOB_ID", "test_job_12345");
        
        ActivityScenario<JobDetailActivity> scenario = ActivityScenario.launch(intent);
        
        // Wait a bit for the activity to load and handle the job loading
        try {
            Thread.sleep(TIMEOUT);
        } catch (InterruptedException e) {
            // Ignore
        }
        
        // Verify activity launches and shows job not found layout
        onView(withId(R.id.jobNotFoundMessage))
                .check(matches(isDisplayed()));
    }

    @Test
    public void activityHandlesEmptyJobId() {
        // Launch activity with empty job ID
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobDetailActivity.class);
        intent.putExtra("JOB_ID", "");
        
        ActivityScenario<JobDetailActivity> scenario = ActivityScenario.launch(intent);
        
        // Wait a bit for the activity to load and handle the job loading
        try {
            Thread.sleep(TIMEOUT);
        } catch (InterruptedException e) {
            // Ignore
        }
        
        // Verify job not found layout is displayed
        onView(withId(R.id.jobNotFoundMessage))
                .check(matches(isDisplayed()))
                .check(matches(withText("Job not found")));
    }

    @Test
    public void jobDetailsDisplayed_whenJobExists() {
        // Launch activity with existing job ID (should match Firebase test data)
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobDetailActivity.class);
        intent.putExtra("JOB_ID", "1");

        ActivityScenario<JobDetailActivity> scenario = ActivityScenario.launch(intent);

        // Wait a bit for the activity to load and fetch data from Firebase
        try {
            Thread.sleep(TIMEOUT);
        } catch (InterruptedException e) {
            // Ignore
        }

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

        // Check that Apply Now button is displayed and enabled
        onView(withId(R.id.applyNowButton))
                .check(matches(isDisplayed()))
                .check(matches(isEnabled()));
    }
} 