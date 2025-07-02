package com.example.group10.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.group10.config.AppConstants.EMPTY_COVER_LETTER;
import static com.example.group10.config.AppConstants.EMPTY_SUBJECT_FIELD;
import static com.example.group10.config.AppConstants.JOB_APPLICATION_SUBMISSION_SUCCESS;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.matcher.ViewMatchers;

import com.example.group10.R;
import com.example.group10.ui.JobApplicationActivity;

import org.junit.Before;
import org.junit.Test;

public class JobApplicationEspressoTest {
    public ActivityScenario<JobApplicationActivity> scenario;

    @Before
    public void setup() {
        scenario = ActivityScenario.launch(JobApplicationActivity.class);
    }

    /**
     * Submits an empty string as cover letter, checks if correct error is thrown
     */
    @Test
    public void checkIfCoverLetterIsEmpty() {
        onView(ViewMatchers.withId(R.id.coverLetterEditField)).perform(typeText(""), closeSoftKeyboard());
        onView(ViewMatchers.withId(R.id.subjectEditField)).perform(typeText("Subject"), closeSoftKeyboard());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EMPTY_COVER_LETTER)));
    }

    /**
     * Submits an empty string as subject line, checks if correct error is thrown
     */
    @Test
    public void checkIfSubjectIsEmpty() {
        onView(ViewMatchers.withId(R.id.subjectEditField)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EMPTY_SUBJECT_FIELD)));
    }

    /**
     * Submits valid fields, checks if success message is shown
     */
    @Test
    public void checkIfSuccessMessageShown() {
        onView(ViewMatchers.withId(R.id.subjectEditField)).perform(typeText("Subject"), closeSoftKeyboard());
        onView(ViewMatchers.withId(R.id.coverLetterEditField)).perform(typeText("This is my cover letter."), closeSoftKeyboard());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(JOB_APPLICATION_SUBMISSION_SUCCESS)));
    }
}
