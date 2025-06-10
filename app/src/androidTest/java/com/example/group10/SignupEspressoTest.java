package com.example.group10;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.allOf;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;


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
            activity.setupSignupButton();
        });
    }

    @Test
    public void checkIfEmailIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText(""));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Buyer"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.EMAIL_ADDRESS_EMPTY)));
    }

    @Test
    public void checkIfEmailIsInvalid() {
        onView(withId(R.id.emailEditField)).perform(typeText("invalidemail.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Seller"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.EMAIL_ADDRESS_INVALID)));
    }

    @Test
    public void checkIfPasswordIsEmpty() {

        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText(""));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Buyer"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.PASSWORD_EMPTY)));
    }

    @Test
    public void checkIfRoleNotSelected() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.ROLE_NOT_SELECTED)));
    }

    @Test
    public void checkIfSignupSuccessful() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Buyer"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("")));
    }
    @Test
    public void checkIfSecurityQuestionIsEmpty() {
    onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
    onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
    onView(withId(R.id.securityQuestionEditField)).perform(typeText(""));
    onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
    onView(withId(R.id.roleSpinner)).perform(click());
    onData(allOf(is(instanceOf(String.class)), is("Buyer"))).perform(click());
    onView(withId(R.id.signupButton)).perform(click());
    onView(withId(R.id.statusLabel)).check(matches(withText(R.string.SECURITY_QUESTION_EMPTY)));
    }

    @Test
    public void checkIfSecurityAnswerIsEmpty() {
    onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
    onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
    onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
    onView(withId(R.id.securityAnswerEditField)).perform(typeText(""));
    onView(withId(R.id.roleSpinner)).perform(click());
    onData(allOf(is(instanceOf(String.class)), is("Buyer"))).perform(click());
    onView(withId(R.id.signupButton)).perform(click());
    onView(withId(R.id.statusLabel)).check(matches(withText(R.string.SECURITY_ANSWER_EMPTY)));
    }
}
