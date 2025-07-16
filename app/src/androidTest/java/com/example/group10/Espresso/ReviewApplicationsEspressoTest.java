package com.example.group10.Espresso;

import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static com.example.group10.config.AppConstants.NO_JOBS_POSTED;
import static com.example.group10.config.AppConstants.NO_JOB_SELECTED;
import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;

import static org.hamcrest.Matchers.not;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.group10.R;
import com.example.group10.ui.ReviewApplicationsActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ReviewApplicationsEspressoTest {

    public ActivityScenario<ReviewApplicationsActivity> scenario;

    @Before
    public void setup() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ReviewApplicationsActivity.class);
        intent.putExtra(USER_EMAIL_KEY, "cs@dal.ca");
        scenario = ActivityScenario.launch(intent);
    }

    @Test
    public void checkIfNoJobSelected() {
        onView(withId(R.id.viewApplicationsButton)).perform(click());
        onView(withId(R.id.statusLabelReviewApplications)).check(matches(withText(NO_JOB_SELECTED)));
    }

    @Test
    public void checkIfNoJobsPosted() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ReviewApplicationsActivity.class);
        intent.putExtra(USER_EMAIL_KEY, "nojobsposted@dal.ca");
        scenario = ActivityScenario.launch(intent);
        onView(withId(R.id.jobSpinner)).check(matches(not(isEnabled())));
        onView(withId(R.id.viewApplicationsButton)).check(matches(not(isEnabled())));
        onView(withId(R.id.statusLabelReviewApplications)).check(matches(withText(NO_JOBS_POSTED)));
    }
}
