package com.example.group10;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.allOf;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class PasswordResetEspressoTest {
    public ActivityScenario<PasswordReset> scenario;

    @Before
    public void setup() {
        scenario = ActivityScenario.launch(PasswordReset.class);
        scenario.onActivity(activity -> {
            //Call activity set up
        });
    }

    /**
     * Submits an empty string as email, checks if correct error is thrown
     */
    @Test
    public void checkIfEmailIsEmpty() {
        onView(withId(R.id.resetEmailEditField)).perform(typeText(""));
        onView(withId(R.id.nextButton)).perform(click());
        onView(withId(R.id.resetStatusLabel)).check(matches(withText(R.string.EMAIL_ADDRESS_EMPTY)));
    }

    /**
     * Submits an incorrectly formatted email, checks if correct error is thrown
     */
    @Test
    public void checkIfEmailIsInvalid(){
        onView(withId(R.id.resetEmailEditField)).perform(typeText("emailnotindatabase@example.com"));
    }



}

