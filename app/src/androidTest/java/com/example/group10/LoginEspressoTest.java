package com.example.group10;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.group10.auth.ILoginAuth;
import com.example.group10.auth.OnAuthenticationCompleteListener;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

/**
 * Instrumented test, which will execute on an Android device.
 * This test class now uses Mockito to simulate authentication responses.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class LoginEspressoTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Rule
    public MockitoRule rule = MockitoJUnit.rule();

    @Mock
    private ILoginAuth mockAuthenticator;

    @Test
    public void checkIfEmailIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText(""));
        onView(withId(R.id.passwordEditField)).perform(typeText("Pass123!@"));
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.EMAIL_ADDRESS_EMPTY)));
    }

    @Test
    public void checkIfEmailIsInvalid() {
        onView(withId(R.id.emailEditField)).perform(typeText("testexample.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Pass123!@"));
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.EMAIL_ADDRESS_INVALID)));
    }

    //TODO: Determine if this test is needed
    /*
    @Test
    public void checkIfLoginSuccessful() {
        // Define mock behavior: when login() is called, immediately call onSuccess.
        doAnswer(invocation -> {
            OnAuthenticationCompleteListener listener = invocation.getArgument(2);
            listener.onSuccess(Role.EMPLOYEE);
            return null;
        }).when(mockAuthenticator).login(anyString(), anyString(), any(OnAuthenticationCompleteListener.class));

        // Launch the activity and inject the mock authenticator
        ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class);
        scenario.onActivity(activity -> activity.setAuthenticator(mockAuthenticator));

        // Perform UI actions
        onView(withId(R.id.emailEditField)).perform(typeText("test@example.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Pass123!"));
        onView(withId(R.id.loginButton)).perform(click());

        // Since a successful login navigates away, we can check for an empty status label.
        // Note: This assumes a successful login clears any previous error messages.
        onView(withId(R.id.statusLabel)).check(matches(withText("")));
    }
    */

    @Test
    public void checkIfEmailDoesNotMatchInDatabase() {
        // Define mock behavior: when login() is called, immediately call onEmailNotFound.
        doAnswer(invocation -> {
            OnAuthenticationCompleteListener listener = invocation.getArgument(2);
            listener.onEmailNotFound();
            return null;
        }).when(mockAuthenticator).login(anyString(), anyString(), any(OnAuthenticationCompleteListener.class));

        // Launch the activity and inject the mock authenticator
        ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class);
        scenario.onActivity(activity -> activity.setAuthenticator(mockAuthenticator));

        // Perform UI actions
        onView(withId(R.id.emailEditField)).perform(typeText("emailnotindatabase@example.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Pass123!"));
        onView(withId(R.id.loginButton)).perform(click());

        // Verify that the status label shows the correct error message
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.EMAIL_ADDRESS_NOT_FOUND)));
    }

    @Test
    public void checkIfPasswordIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("test@example.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText(""));
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.PASSWORD_EMPTY)));
    }

    @Test
    public void checkIfPasswordIncorrect() {
        // Define mock behavior: when login() is called, immediately call onEmailNotFound.
        doAnswer(invocation -> {
            OnAuthenticationCompleteListener listener = invocation.getArgument(2);
            listener.onWrongPassword();
            return null;
        }).when(mockAuthenticator).login(anyString(), anyString(), any(OnAuthenticationCompleteListener.class));

        // Launch the activity and inject the mock authenticator
        ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class);
        scenario.onActivity(activity -> activity.setAuthenticator(mockAuthenticator));

        onView(withId(R.id.emailEditField)).perform(typeText("test@example.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("incorrectPass123!"));
        onView(withId(R.id.loginButton)).perform(click());

        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.PASSWORD_INCORRECT)));
    }
}

