package com.example.group10.Espresso;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.group10.config.AppConstants.CONFIRM_PASSWORD_EMPTY;
import static com.example.group10.config.AppConstants.CONFIRM_PASSWORD_MISMATCH;
import static com.example.group10.config.AppConstants.EMAIL_ADDRESS_EMPTY;
import static com.example.group10.config.AppConstants.EMAIL_ADDRESS_INVALID;
import static com.example.group10.config.AppConstants.FIRST_NAME_EMPTY;
import static com.example.group10.config.AppConstants.LAST_NAME_EMPTY;
import static com.example.group10.config.AppConstants.PASSWORD_EMPTY;
import static com.example.group10.config.AppConstants.PASSWORD_INVALID;
import static com.example.group10.config.AppConstants.ROLE_NOT_SELECTED;
import static com.example.group10.config.AppConstants.SECURITY_ANSWER_EMPTY;
import static com.example.group10.config.AppConstants.SECURITY_QUESTION_EMPTY;
import static org.hamcrest.CoreMatchers.allOf;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.group10.R;
import com.example.group10.ui.SignupActivity;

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
        onView(ViewMatchers.withId(R.id.emailEditField)).perform(typeText(""));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"), closeSoftKeyboard());
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EMAIL_ADDRESS_EMPTY)));
    }

    @Test
    public void checkIfEmailIsInvalid() {
        onView(withId(R.id.emailEditField)).perform(typeText("invalidemail.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"), closeSoftKeyboard());
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employer"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EMAIL_ADDRESS_INVALID)));
    }

    @Test
    public void checkIfPasswordIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText(""));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(PASSWORD_EMPTY)));
    }

    @Test
    public void checkIfRoleNotSelected() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"), closeSoftKeyboard());
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"), closeSoftKeyboard());
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"), closeSoftKeyboard());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(ROLE_NOT_SELECTED)));
    }

    @Test
    public void checkIfFirstNameIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText(""));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"), closeSoftKeyboard());
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(FIRST_NAME_EMPTY)));
    }

    @Test
    public void checkIfLastNameIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText(""));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"), closeSoftKeyboard());
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(LAST_NAME_EMPTY)));
    }

    @Test
    public void checkIfSecurityQuestionIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText(""));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"), closeSoftKeyboard());
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(SECURITY_QUESTION_EMPTY)));
    }

    @Test
    public void checkIfSecurityAnswerIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"), closeSoftKeyboard());
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText(""));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("Password123!"), closeSoftKeyboard());
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(SECURITY_ANSWER_EMPTY)));
    }

    @Test
    public void checkIfConfirmPasswordIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"), closeSoftKeyboard());
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"), closeSoftKeyboard());
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"), closeSoftKeyboard());
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(CONFIRM_PASSWORD_EMPTY)));
    }

    @Test
    public void checkIfPasswordsDontMatch() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Password123!"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"), closeSoftKeyboard());
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"), closeSoftKeyboard());
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"), closeSoftKeyboard());
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("DifferentPassword123!"), closeSoftKeyboard());
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(CONFIRM_PASSWORD_MISMATCH)));
    }

    @Test
    public void checkIfPasswordIsInvalid() {
        onView(withId(R.id.emailEditField)).perform(typeText("john.doe@dal.ca"));
        onView(withId(R.id.passwordEditField)).perform(typeText("weak"));
        onView(withId(R.id.firstnameEditField)).perform(typeText("John"));
        onView(withId(R.id.lastnameEditField)).perform(typeText("Doe"));
        onView(withId(R.id.securityQuestionEditField)).perform(typeText("What city were you born in?"));
        onView(withId(R.id.securityAnswerEditField)).perform(typeText("Halifax"));
        onView(withId(R.id.confirmpasswordEditField)).perform(typeText("weak"), closeSoftKeyboard());
        onView(withId(R.id.roleSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employee"))).perform(click());
        onView(withId(R.id.signupButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(PASSWORD_INVALID)));
    }
}