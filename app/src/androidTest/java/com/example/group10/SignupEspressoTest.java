package com.example.group10;

import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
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
    }

    @Test
    public void checkIfEmailIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText(""));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("Email address is empty")));
    }

    @Test
    public void checkIfEmailIsInvalid() {
        onView(withId(R.id.emailEditField)).perform(typeText("invalidemail.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employer"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("Email address is invalid")));
    }

    @Test
    public void checkIfPasswordIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText(""));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText(""));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("Password is empty")));
    }

    @Test
    public void checkIfRoleNotSelected() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("No role selected")));
    }

    @Test
    public void checkIfFirstNameIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText(""));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("First name is empty")));
    }

    @Test
    public void checkIfLastNameIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText(""));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("Last name is empty")));
    }

    @Test
    public void checkIfSecurityQuestionIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText(""));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("Security question is empty")));
    }

    @Test
    public void checkIfSecurityAnswerIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText(""));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("Security answer is empty")));
    }

    @Test
    public void checkIfConfirmPasswordIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText(""));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("Confirm password is empty")));
    }

    @Test
    public void checkIfPasswordsDontMatch() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("DifferentPassword123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("Confirm password and password doesn't match")));
    }

    @Test
    public void checkIfSignupSuccessful() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        try {
            Thread.sleep(2000);
            onView(withId(R.id.signupButton)).check(doesNotExist());
        } catch (Exception e) {
        }
    }
    @Test
    public void checkIfPasswordIsInvalid() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("weak"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("weak"));
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("Password is invalid")));
    }
}