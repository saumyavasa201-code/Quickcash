package com.example.group10.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static com.example.group10.config.AppConstants.ANSWER_EMPTY;
import static com.example.group10.config.AppConstants.ANSWER_INCORRECT;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.group10.ui.PasswordResetP2Activity;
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
public class PasswordResetP2EspressoTest {
    public ActivityScenario<PasswordResetP2Activity> scenario;

    @Mock
    private IUserService mockUserService;

    @Rule
    public MockitoRule mockitoRule = MockitoJUnit.rule();

    @Before
    public void setup() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), PasswordResetP2Activity.class);
        intent.putExtra("emailAddress", "test@example_com");
        scenario = ActivityScenario.launch(intent);
        scenario.onActivity(activity -> {activity.userService = mockUserService;
        });
    }

    /**
     * Submits an empty string as answer, checks if correct error is thrown
     */
    @Test
    public void checkIfAnswerIsEmpty() {
        onView(ViewMatchers.withId(R.id.answerEditFieldPasswordResetP2)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.nextButtonPasswordResetP2)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP2)).check(matches(withText(ANSWER_EMPTY)));
    }

    /**
     * Submits an incorrect answer, checks if correct error is thrown
     */
    @Test
    public void checkIfAnswerIsIncorrect(){
        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(2);
            callback.onFailure(ANSWER_INCORRECT);
            return null;
        }).when(mockUserService).verifySecurityAnswer(anyString(), anyString(), any(ResultCallback.class));

        onView(withId(R.id.answerEditFieldPasswordResetP2)).perform(typeText("not the answer"), closeSoftKeyboard());
        onView(withId(R.id.nextButtonPasswordResetP2)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP2)).check(matches(withText(ANSWER_INCORRECT)));
    }

}
