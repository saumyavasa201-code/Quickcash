package com.example.group10.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.group10.config.AppConstants.EMAIL_ADDRESS_EMPTY;
import static com.example.group10.config.AppConstants.EMAIL_ADDRESS_INVALID;
import static com.example.group10.config.AppConstants.PASSWORD_EMPTY;
import static com.example.group10.config.AppConstants.PASSWORD_INCORRECT;
import static com.example.group10.config.AppConstants.USER_NOT_FOUND;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.group10.ui.MainActivity;
import com.example.group10.R;
import com.example.group10.auth.ILoginAuthenticator;
import com.example.group10.models.Role;
import com.example.group10.util.ResultCallback;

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
    private ILoginAuthenticator mockAuthenticator;

    @Test
    public void checkIfEmailIsEmpty() {
        onView(ViewMatchers.withId(R.id.emailEditField)).perform(typeText(""));
        onView(withId(R.id.passwordEditField)).perform(typeText("Pass123!@"), closeSoftKeyboard());
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EMAIL_ADDRESS_EMPTY)));
    }

    @Test
    public void checkIfEmailIsInvalid() {
        onView(withId(R.id.emailEditField)).perform(typeText("testexample.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Pass123!@"), closeSoftKeyboard());
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EMAIL_ADDRESS_INVALID)));
    }

    @Test
    public void checkIfEmailDoesNotMatchInDatabase() {
        // Define mock behavior: when login() is called, immediately call onEmailNotFound.
        doAnswer(invocation -> {
            ResultCallback<Role> callback = invocation.getArgument(2);
            callback.onFailure(USER_NOT_FOUND);
            return null;
        }).when(mockAuthenticator).login(anyString(), anyString(), any(ResultCallback.class));

        // Launch the activity and inject the mock authenticator
        ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class);
        scenario.onActivity(activity -> activity.setAuthenticator(mockAuthenticator));

        // Perform UI actions
        onView(withId(R.id.emailEditField)).perform(typeText("emailnotindatabase@example.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("Pass123!"), closeSoftKeyboard());
        onView(withId(R.id.loginButton)).perform(click());

        // Verify that the status label shows the correct error message
        onView(withId(R.id.statusLabel)).check(matches(withText(USER_NOT_FOUND)));
    }

    @Test
    public void checkIfPasswordIsEmpty() {
        onView(withId(R.id.emailEditField)).perform(typeText("test@example.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(PASSWORD_EMPTY)));
    }

    @Test
    public void checkIfPasswordIncorrect() {
        // Define mock behavior: when login() is called, immediately call onEmailNotFound.
        doAnswer(invocation -> {
            ResultCallback<Role> callback = invocation.getArgument(2);
            callback.onFailure(PASSWORD_INCORRECT);
            return null;
        }).when(mockAuthenticator).login(anyString(), anyString(), any(ResultCallback.class));

        // Launch the activity and inject the mock authenticator
        ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class);
        scenario.onActivity(activity -> activity.setAuthenticator(mockAuthenticator));

        onView(withId(R.id.emailEditField)).perform(typeText("test@example.com"));
        onView(withId(R.id.passwordEditField)).perform(typeText("incorrectPass123!"), closeSoftKeyboard());
        onView(withId(R.id.loginButton)).perform(click());

        onView(withId(R.id.statusLabel)).check(matches(withText(PASSWORD_INCORRECT)));
    }
}

