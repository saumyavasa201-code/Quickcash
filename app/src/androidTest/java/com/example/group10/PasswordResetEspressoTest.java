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

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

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
    public void checkIfEmailIsEmptyP1() {
        onView(withId(R.id.emailEditFieldPasswordResetP1)).perform(typeText(""));
        onView(withId(R.id.nextButtonPasswordResetP1)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP1)).check(matches(withText(R.string.EMAIL_ADDRESS_EMPTY)));
    }

    /**
     * Submits an incorrectly formatted email, checks if correct error is thrown
     */
    @Test
    public void validateEmailAddressP1(){
        onView(withId(R.id.emailEditFieldPasswordResetP1)).perform(typeText("email.email@example"));
        onView(withId(R.id.nextButtonPasswordResetP1)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP1)).check(matches(withText(R.string.EMAIL_ADDRESS_INVALID)));
    }

    /**
     * Submits an incorrectly formatted email, checks if correct error is thrown
     */
    @Test
    public void checkIfEmailExistsP1(){
        onView(withId(R.id.emailEditFieldPasswordResetP1)).perform(typeText("emailnotindatabase@example.com"));
        onView(withId(R.id.nextButtonPasswordResetP1)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP1)).check(matches(withText(R.string.EMAIL_ADDRESS_NOT_FOUND)));
    }

    /**
     * Submits an correctly formatted, existing email, checks if no error is thrown
     */
    @Test
    public void checkIfSuccessfulP1(){
        onView(withId(R.id.emailEditFieldPasswordResetP1)).perform(typeText("test@example.com"));
        onView(withId(R.id.nextButtonPasswordResetP1)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP1)).check(matches(withText("")));
    }

    // to release the resources
    @After
    public void tearDown() throws Exception {
    }

}

