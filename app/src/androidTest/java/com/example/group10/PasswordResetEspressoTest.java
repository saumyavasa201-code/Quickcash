package com.example.group10;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.group10.auth.IUserService;
import com.example.group10.models.Role;
import com.example.group10.models.User;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;

@RunWith(AndroidJUnit4.class)
public class PasswordResetEspressoTest {
    public ActivityScenario<PasswordReset> scenario;

    @Mock
    private IUserService mockUserService;

    @Rule
    public MockitoRule mockitoRule = MockitoJUnit.rule();

    @Before
    public void setup() {
        scenario = ActivityScenario.launch(PasswordReset.class);
        scenario.onActivity(activity -> {activity.userService = mockUserService;
        });
    }

    /**
     * Submits an empty string as email, checks if correct error is thrown
     */
    @Test
    public void checkIfEmailIsEmptyP1() {
        onView(withId(R.id.emailEditFieldPasswordResetP1)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.nextButtonPasswordResetP1)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP1)).check(matches(withText(R.string.EMAIL_ADDRESS_EMPTY)));
    }

    /**
     * Submits an incorrectly formatted email, checks if correct error is thrown
     */
    @Test
    public void validateEmailAddressP1(){
        onView(withId(R.id.emailEditFieldPasswordResetP1)).perform(typeText("email"),  closeSoftKeyboard());
        onView(withId(R.id.nextButtonPasswordResetP1)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP1)).check(matches(withText(R.string.EMAIL_ADDRESS_INVALID)));
    }

    /**
     * Submits a non existing email, checks if correct error is thrown
     */
    @Test
    public void checkIfEmailExistsP1(){
        doAnswer(invocation -> {
            IUserService.OnUserFetchedListener listener = invocation.getArgument(1);
            listener.onUserNotFound();
            return null;
        }).when(mockUserService).findUserByEmail(anyString(), any(IUserService.OnUserFetchedListener.class));

        onView(withId(R.id.emailEditFieldPasswordResetP1)).perform(typeText("emailnotindatabase@example.com"),  closeSoftKeyboard());
        onView(withId(R.id.nextButtonPasswordResetP1)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP1)).check(matches(withText(R.string.EMAIL_ADDRESS_NOT_FOUND)));
    }

    // to release the resources
    @After
    public void tearDown() throws Exception {
    }

}
