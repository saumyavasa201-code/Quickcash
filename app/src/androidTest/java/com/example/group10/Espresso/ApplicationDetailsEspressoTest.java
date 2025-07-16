package com.example.group10.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;
import static org.hamcrest.Matchers.not;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.group10.R;
import com.example.group10.ui.ApplicationDetailsActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ApplicationDetailsEspressoTest {

    public ActivityScenario<ApplicationDetailsActivity> scenario;

    @Before
    public void setup() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ApplicationDetailsActivity.class);
        intent.putExtra(USER_EMAIL_KEY, "jobtest@dal.ca");
        intent.putExtra("selectedJobId", "newJobId");
        intent.putExtra("applicationId", "newApplicationId");
        intent.putExtra("subjectLine", "testSubjectLine");
        intent.putExtra("coverLetter", "testCoverLetter");
        scenario = ActivityScenario.launch(intent);
    }

    @Test
    public void checkIfTitleExists() {
        onView(withId(R.id.userApplicationReviewText)).check(matches(not(withText(""))));
    }

    @Test
    public void checkIfSubjectLineExists() {
        onView(withId(R.id.subjectLineReviewText)).check(matches(not(withText(""))));
    }

    @Test
    public void checkIfCoverLetterExists() {
        onView(withId(R.id.coverLetterReviewText)).check(matches(not(withText(""))));
    }
}
