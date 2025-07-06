package com.example.group10.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static com.example.group10.config.AppConstants.NO_JOB_SELECTED;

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
        scenario = ActivityScenario.launch(intent);
    }

    @Test
    public void checkIfNoJobSelected() {
        onView(withId(R.id.viewApplicationsButton)).perform(click());
        onView(withId(R.id.statusLabelSelectApplication)).check(matches(withText(NO_JOB_SELECTED)));
    }
}
