package com.example.group10.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static com.example.group10.config.AppConstants.JOB_ID_KEY;
import static com.example.group10.config.AppConstants.NO_APPLICATION_POSTED;
import static com.example.group10.config.AppConstants.NO_APPLICATION_SELECTED;
import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;

import static org.hamcrest.Matchers.not;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.group10.R;
import com.example.group10.ui.SelectApplicationActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SelectApplicationEspressoTest {

    public ActivityScenario<SelectApplicationActivity> scenario;

    @Before
    public void setup() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), SelectApplicationActivity.class);
        intent.putExtra(USER_EMAIL_KEY, "jobtest@dal.ca");
        intent.putExtra(JOB_ID_KEY, "1");
        scenario = ActivityScenario.launch(intent);
    }

    @Test
    public void checkIfNoApplicationSelected() {
        onView(withId(R.id.reviewApplicationDetailsButton)).perform(click());
        onView(withId(R.id.statusLabelSelectApplication)).check(matches(withText(NO_APPLICATION_SELECTED)));
    }

    @Test
    public void checkIfNoApplications() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), SelectApplicationActivity.class);
        intent.putExtra(JOB_ID_KEY, "invalidId");
        scenario = ActivityScenario.launch(intent);
        onView(withId(R.id.applicationSpinner)).check(matches(not(isEnabled())));
        onView(withId(R.id.reviewApplicationDetailsButton)).check(matches(not(isEnabled())));
        onView(withId(R.id.statusLabelSelectApplication)).check(matches(withText(NO_APPLICATION_POSTED)));
    }
}
