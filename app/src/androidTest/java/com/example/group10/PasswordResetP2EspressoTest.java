package com.example.group10;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.allOf;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class PasswordResetP2EspressoTest {
    public ActivityScenario<PasswordResetP2> scenario;

    @Before
    public void setup() {
        scenario = ActivityScenario.launch(PasswordResetP2.class);
        scenario.onActivity(activity -> {
        });
    }

    /**
     * Submits an empty string as answer, checks if correct error is thrown
     */
    @Test
    public void checkIfAnswerIsEmpty() {
        onView(withId(R.id.answerEditFieldPasswordResetP2)).perform(typeText(""));
        onView(withId(R.id.nextButtonPasswordResetP2)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP2)).check(matches(withText(R.string.ANSWER_EMPTY)));
    }

    /**
     * Submits an incorrect answer, checks if correct error is thrown
     */
    @Test
    public void checkIfAnswerIsIncorrect(){
        onView(withId(R.id.answerEditFieldPasswordResetP2)).perform(typeText("not the answer"));
        onView(withId(R.id.nextButtonPasswordResetP2)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP2)).check(matches(withText(R.string.ANSWER_INCORRECT)));
    }

    /**
     * Submits a correct answer, checks if no error is thrown
     */
    @Test
    public void checkIfSuccessfulP2(){
        onView(withId(R.id.answerEditFieldPasswordResetP2)).perform(typeText("answer"));
        onView(withId(R.id.nextButtonPasswordResetP2)).perform(click());
        onView(withId(R.id.statusLabelPasswordResetP2)).check(matches(withText("")));
    }

    // to release the resources
    @After
    public void tearDown() throws Exception {
    }

}
