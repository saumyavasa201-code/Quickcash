package com.example.group10.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static com.example.group10.config.AppConstants.EMAIL_ADDRESS_EMPTY;
import static com.example.group10.config.AppConstants.EMAIL_ADDRESS_INVALID;
import static com.example.group10.config.AppConstants.USER_NOT_FOUND;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.group10.ui.PasswordResetP1Activity;
import com.example.group10.R;
import com.example.group10.models.User;
import com.example.group10.services.IUserService;
import com.example.group10.util.ResultCallback;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;

@RunWith(AndroidJUnit4.class)
public class PasswordResetP1EspressoTest {
    public ActivityScenario<PasswordResetP1Activity> scenario;

    @Mock
    private IUserService mockUserService;

    @Rule
    public MockitoRule mockitoRule = MockitoJUnit.rule();

    @Before
    public void setup() {
        scenario = ActivityScenario.launch(PasswordResetP1Activity.class);
        scenario.onActivity(activity -> {activity.userService = mockUserService;
        });
    }

    /**
     * Submits an empty string as email, checks if correct error is thrown
     */
    @Test
    public void checkIfEmailIsEmptyP1() {
        onView(ViewMatchers.withId(R.id.emailEditFieldPasswordResetP1)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.nextButtonPasswordResetP1)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP1)).check(matches(withText(EMAIL_ADDRESS_EMPTY)));
    }

    /**
     * Submits an incorrectly formatted email, checks if correct error is thrown
     */
    @Test
    public void validateEmailAddressP1(){
        onView(withId(R.id.emailEditFieldPasswordResetP1)).perform(typeText("email"),  closeSoftKeyboard());
        onView(withId(R.id.nextButtonPasswordResetP1)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP1)).check(matches(withText(EMAIL_ADDRESS_INVALID)));
    }

    /**
     * Submits a non existing email, checks if correct error is thrown
     */
    @Test
    public void checkIfEmailExistsP1(){
        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onFailure(USER_NOT_FOUND);
            return null;
        }).when(mockUserService).getUser(anyString(), any(ResultCallback.class));

        onView(withId(R.id.emailEditFieldPasswordResetP1)).perform(typeText("emailnotindatabase@example.com"),  closeSoftKeyboard());
        onView(withId(R.id.nextButtonPasswordResetP1)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP1)).check(matches(withText(USER_NOT_FOUND)));
    }
}
