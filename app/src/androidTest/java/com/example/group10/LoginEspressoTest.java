package com.example.group10;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.instanceOf;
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
public class LoginEspressoTest {
    public ActivityScenario<MainActivity> scenario;

    @Before
    public void setup() {
        scenario = ActivityScenario.launch(MainActivity.class);
        scenario.onActivity(activity -> {
            //Call activity set up
        });
    }

    @Test
    public void checkIfEmailIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText(""));
        onView(withId(R.id.passwordEditField)).perform(typeText("Pass123!@"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employer"))).perform(click());
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.EMAIL_ADDRESS_EMPTY)));
    }

    @Test
    public void checkIfEmailIsInvalid() {
        onView(withId(R.id.emailEditField)).perform(typeText("testexample.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Pass123!@"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employer"))).perform(click());
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.EMAIL_ADDRESS_INVALID)));
    }

    @Test
    public void checkIfLoginSuccessful() {
        onView(withId(R.id.emailEditField)).perform(typeText("test@example.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Pass123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employer"))).perform(click());
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("")));
    }

    @Test
    public void checkIfEmailDoesNotMatchInDatabase() {
        onView(withId(R.id.emailEditField)).perform(typeText("emailnotindatabase@example.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Pass123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employer"))).perform(click());
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.EMAIL_ADDRESS_NOT_FOUND)));
    }

    @Test
    public void checkIfPasswordIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("test@example.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText(""));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employer"))).perform(click());
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.PASSWORD_EMPTY)));
    }

    @Test
    public void checkIfPasswordIncorrect() {
        onView(withId(R.id.emailEditField)).perform(typeText("test@example.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("incorrectPass123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employer"))).perform(click());
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.PASSWORD_INCORRECT)));
    }
}

