package com.example.group10.Espresso;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static com.example.group10.config.AppConstants.JOB_CATEGORY_NOT_SELECTED;
import static com.example.group10.config.AppConstants.JOB_DESCRIPTION_EMPTY;
import static com.example.group10.config.AppConstants.JOB_LOCATION_EMPTY;
import static com.example.group10.config.AppConstants.JOB_POSITIONS_EMPTY;
import static com.example.group10.config.AppConstants.JOB_POSITIONS_INVALID;
import static com.example.group10.config.AppConstants.JOB_POSTING_SUCCESS;
import static com.example.group10.config.AppConstants.JOB_TITLE_EMPTY;
import static com.example.group10.config.AppConstants.JOB_WAGE_EMPTY;
import static com.example.group10.config.AppConstants.JOB_WAGE_INVALID;
import static org.hamcrest.CoreMatchers.allOf;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.group10.R;
import com.example.group10.ui.CreateJobPostingActivity;
import com.example.group10.ui.EmployerDashboardActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class JobPostingEspressoTest {
    public ActivityScenario<CreateJobPostingActivity> scenario;
    @Before
    public void setup() {
        scenario = ActivityScenario.launch(CreateJobPostingActivity.class);
    }
    @Test
    public void checkIfNavigatedFromEmployerDashboard() {
        ActivityScenario<EmployerDashboardActivity> dashboardScenario = ActivityScenario.launch(EmployerDashboardActivity.class);
        onView(withId(R.id.createJobPostingButton)).perform(click());
        onView(withId(R.id.createJobPostingTextView)).check(matches(isDisplayed()));
    }

    @Test
    public void checkIfJobTitleIsEmpty() {
        onView(withId(R.id.enterJobTitleEditText)).perform(typeText(""));
        onView(withId(R.id.jobDescriptionEditText)).perform(typeText("This is a job description"));
        onView(withId(R.id.enterLocationEditText)).perform(typeText("Halifax, NS"));
        onView(withId(R.id.enterWageEditText)).perform(typeText("20.00"));
        onView(withId(R.id.enterNumberOfOpeningEditText)).perform(typeText("1"), closeSoftKeyboard());
        onView(withId(R.id.jobCategorySpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Technology"))).perform(click());
        onView(withId(R.id.postJobButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(JOB_TITLE_EMPTY)));
    }

    @Test
    public void checkIfJobDescriptionIsEmpty() {
        onView(withId(R.id.enterJobTitleEditText)).perform(typeText("Software Developer"));
        onView(withId(R.id.jobDescriptionEditText)).perform(typeText(""));
        onView(withId(R.id.enterLocationEditText)).perform(typeText("Halifax, NS"));
        onView(withId(R.id.enterWageEditText)).perform(typeText("20.00"));
        onView(withId(R.id.enterNumberOfOpeningEditText)).perform(typeText("1"), closeSoftKeyboard());
        onView(withId(R.id.jobCategorySpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Technology"))).perform(click());
        onView(withId(R.id.postJobButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(JOB_DESCRIPTION_EMPTY)));
    }

    @Test
    public void checkIfLocationIsEmpty() {
        onView(withId(R.id.enterJobTitleEditText)).perform(typeText("Software Developer"));
        onView(withId(R.id.jobDescriptionEditText)).perform(typeText("This is a job description"));
        onView(withId(R.id.enterLocationEditText)).perform(typeText(""));
        onView(withId(R.id.enterWageEditText)).perform(typeText("20.00"));
        onView(withId(R.id.enterNumberOfOpeningEditText)).perform(typeText("1"), closeSoftKeyboard());
        onView(withId(R.id.jobCategorySpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Technology"))).perform(click());
        onView(withId(R.id.postJobButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(JOB_LOCATION_EMPTY)));
    }

    @Test
    public void checkIfWageIsEmpty() {
        onView(withId(R.id.enterJobTitleEditText)).perform(typeText("Software Developer"));
        onView(withId(R.id.jobDescriptionEditText)).perform(typeText("This is a job description"));
        onView(withId(R.id.enterLocationEditText)).perform(typeText("Halifax, NS"));
        onView(withId(R.id.enterWageEditText)).perform(typeText(""));
        onView(withId(R.id.enterNumberOfOpeningEditText)).perform(typeText("1"), closeSoftKeyboard());
        onView(withId(R.id.jobCategorySpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Technology"))).perform(click());
        onView(withId(R.id.postJobButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(JOB_WAGE_EMPTY)));
    }

    @Test
    public void checkIfPositionsIsEmpty() {
        onView(withId(R.id.enterJobTitleEditText)).perform(typeText("Software Developer"));
        onView(withId(R.id.jobDescriptionEditText)).perform(typeText("This is a job description"));
        onView(withId(R.id.enterLocationEditText)).perform(typeText("Halifax, NS"));
        onView(withId(R.id.enterWageEditText)).perform(typeText("20.00"));
        onView(withId(R.id.enterNumberOfOpeningEditText)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.jobCategorySpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Technology"))).perform(click());
        onView(withId(R.id.postJobButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(JOB_POSITIONS_EMPTY)));
    }

    @Test
    public void checkIfCategoryNotSelected() {
        onView(withId(R.id.enterJobTitleEditText)).perform(typeText("Software Developer"));
        onView(withId(R.id.jobDescriptionEditText)).perform(typeText("This is a job description"));
        onView(withId(R.id.enterLocationEditText)).perform(typeText("Halifax, NS"));
        onView(withId(R.id.enterWageEditText)).perform(typeText("20.00"));
        onView(withId(R.id.enterNumberOfOpeningEditText)).perform(typeText("1"), closeSoftKeyboard());
        onView(withId(R.id.postJobButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(JOB_CATEGORY_NOT_SELECTED)));
    }

    @Test
    public void checkIfWageIsInvalid() {
        onView(withId(R.id.enterJobTitleEditText)).perform(typeText("Software Developer"));
        onView(withId(R.id.jobDescriptionEditText)).perform(typeText("This is a job description"));
        onView(withId(R.id.enterLocationEditText)).perform(typeText("Halifax, NS"));
        onView(withId(R.id.enterWageEditText)).perform(typeText("invalid wage"));
        onView(withId(R.id.enterNumberOfOpeningEditText)).perform(typeText("1"), closeSoftKeyboard());
        onView(withId(R.id.jobCategorySpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Technology"))).perform(click());
        onView(withId(R.id.postJobButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(JOB_WAGE_INVALID)));
    }

    @Test
    public void checkIfPositionsIsInvalid() {
        onView(withId(R.id.enterJobTitleEditText)).perform(typeText("Software Developer"));
        onView(withId(R.id.jobDescriptionEditText)).perform(typeText("This is a job description"));
        onView(withId(R.id.enterLocationEditText)).perform(typeText("Halifax, NS"));
        onView(withId(R.id.enterWageEditText)).perform(typeText("20.00"));
        onView(withId(R.id.enterNumberOfOpeningEditText)).perform(typeText("invalid position"), closeSoftKeyboard());
        onView(withId(R.id.jobCategorySpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Technology"))).perform(click());
        onView(withId(R.id.postJobButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(JOB_POSITIONS_INVALID)));
    }

    @Test
    public void checkIfSuccessMessageShown() {
        onView(withId(R.id.enterJobTitleEditText)).perform(typeText("Software Developer"));
        onView(withId(R.id.jobDescriptionEditText)).perform(typeText("This is a job description"));
        onView(withId(R.id.enterLocationEditText)).perform(typeText("Halifax, NS"));
        onView(withId(R.id.enterWageEditText)).perform(typeText("25.00"));
        onView(withId(R.id.enterNumberOfOpeningEditText)).perform(typeText("2"), closeSoftKeyboard());
        onView(withId(R.id.jobCategorySpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Technology"))).perform(click());
        onView(withId(R.id.postJobButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(JOB_POSTING_SUCCESS)));
    }


}