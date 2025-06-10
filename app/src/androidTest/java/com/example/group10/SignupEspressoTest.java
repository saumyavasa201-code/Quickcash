package com.example.group10;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SignupEspressoTest {
    public ActivityScenario<SignupActivity> scenario;

    @Before
    public void setup() {
        scenario = ActivityScenario.launch(SignupActivity.class);
        scenario.onActivity(activity -> {
        });
    }

    @Test
    public void checkIfEmailIsEmpty() {
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.emailEditField)).perform(typeText(""));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123"));
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.emailEditField)).check(matches(withText("")));
    }

    @Test
    public void checkIfEmailIsInvalid() {
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.emailEditField)).perform(typeText("invalidemail.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123"));
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.emailEditField)).check(matches(withText("invalidemail.com")));
    }

    @Test
    public void checkIfPasswordsDoNotMatch() {
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.emailEditField)).perform(typeText("john@example.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password456"));
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.confirmpasswordEditField)).check(matches(withText("Password456")));
    }

    @Test
    public void checkIfSignupSuccessful() {
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@example.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123"));
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.signupButton)).check(matches(withText("Sign up")));
    }
}