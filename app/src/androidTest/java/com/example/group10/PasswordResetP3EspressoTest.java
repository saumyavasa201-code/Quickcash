package com.example.group10;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.group10.auth.IUserService;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;

@RunWith(AndroidJUnit4.class)
public class PasswordResetP3EspressoTest {
    public ActivityScenario<PasswordResetP3> scenario;

    @Mock
    private IUserService mockUserService;

    @Rule
    public MockitoRule mockitoRule = MockitoJUnit.rule();

    @Before
    public void setup() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), PasswordResetP3.class);
        intent.putExtra("sanitizedEmail", "test@example_com");
        scenario = ActivityScenario.launch(intent);
        scenario.onActivity(activity -> {
        });
    }

    /**
     * Submits an empty string as new password and confirm password, checks if correct error is thrown
     */
    @Test
    public void checkIfBothPasswordsEmpty() {
        onView(withId(R.id.newPasswordEditFieldPasswordResetP3)).perform(typeText(""));
        onView(withId(R.id.confirmPasswordEditFieldPasswordResetP3)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.resetPasswordButtonPasswordResetP3)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP3)).check(matches(withText(R.string.PASSWORD_EMPTY)));
    }

    /**
     * Submits an empty string as password, checks if correct error is thrown
     */
    @Test
    public void checkIfNewPasswordEmpty() {
        onView(withId(R.id.newPasswordEditFieldPasswordResetP3)).perform(typeText(""));
        onView(withId(R.id.confirmPasswordEditFieldPasswordResetP3)).perform(typeText("Pass123!"), closeSoftKeyboard());
        onView(withId(R.id.resetPasswordButtonPasswordResetP3)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP3)).check(matches(withText(R.string.PASSWORD_EMPTY)));
    }

    /**
     * Submits an empty string as password, checks if correct error is thrown
     */
    @Test
    public void checkIfConfirmPasswordEmpty() {
        onView(withId(R.id.newPasswordEditFieldPasswordResetP3)).perform(typeText("Pass123!"));
        onView(withId(R.id.confirmPasswordEditFieldPasswordResetP3)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.resetPasswordButtonPasswordResetP3)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP3)).check(matches(withText(R.string.CONFIRM_PASSWORD_EMPTY)));
    }

    /**
     * Submits an incorrect password string as new password and confirm password, checks if correct error is thrown
     */
    @Test
    public void checkIfPasswordInvalidP3() {
        onView(withId(R.id.newPasswordEditFieldPasswordResetP3)).perform(typeText("meow"));
        onView(withId(R.id.confirmPasswordEditFieldPasswordResetP3)).perform(typeText("meow"), closeSoftKeyboard());
        onView(withId(R.id.resetPasswordButtonPasswordResetP3)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP3)).check(matches(withText(R.string.PASSWORD_INVALID)));
    }

    /**
     * Submits a password string and mismatched confirm password, checks if correct error is thrown
     */
    @Test
    public void checkIfPasswordMismatch() {
        onView(withId(R.id.newPasswordEditFieldPasswordResetP3)).perform(typeText("Pass123!"));
        onView(withId(R.id.confirmPasswordEditFieldPasswordResetP3)).perform(typeText("Pass123"), closeSoftKeyboard());
        onView(withId(R.id.resetPasswordButtonPasswordResetP3)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP3)).check(matches(withText(R.string.PASSWORD_MISMATCH)));
    }

    // to release the resources
    @After
    public void tearDown() throws Exception {
    }

}
