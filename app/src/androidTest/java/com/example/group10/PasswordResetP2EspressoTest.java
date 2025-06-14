package com.example.group10;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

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
public class PasswordResetP2EspressoTest {
    public ActivityScenario<PasswordResetP2> scenario;

    @Mock
    private IUserService mockUserService;

    @Rule
    public MockitoRule mockitoRule = MockitoJUnit.rule();

    @Before
    public void setup() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), PasswordResetP2.class);
        intent.putExtra("sanitizedEmail", "test@example_com");
        scenario = ActivityScenario.launch(intent);
        scenario.onActivity(activity -> {activity.userService = mockUserService;
        });
    }

    /**
     * Submits an empty string as answer, checks if correct error is thrown
     */
    @Test
    public void checkIfAnswerIsEmpty() {
        onView(withId(R.id.answerEditFieldPasswordResetP2)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.nextButtonPasswordResetP2)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP2)).check(matches(withText(R.string.ANSWER_EMPTY)));
    }

    /**
     * Submits an incorrect answer, checks if correct error is thrown
     */
    @Test
    public void checkIfAnswerIsIncorrect(){
        doAnswer(invocation -> {
            IUserService.OnVerifySecurityAnswerListener listener = invocation.getArgument(2);
            listener.OnSecurityAnswerIncorrect();
            return null;
        }).when(mockUserService).verifySecurityAnswer(anyString(), anyString(), any(IUserService.OnVerifySecurityAnswerListener.class));

        onView(withId(R.id.answerEditFieldPasswordResetP2)).perform(typeText("not the answer"), closeSoftKeyboard());
        onView(withId(R.id.nextButtonPasswordResetP2)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP2)).check(matches(withText(R.string.ANSWER_INCORRECT)));
    }

    //TODO: Tests that check that the security question is updated

    // to release the resources
    @After
    public void tearDown() throws Exception {
    }

}
