package com.example.group10.Espresso;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSpinnerText;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.group10.Espresso.ViewActions.setProgress;
import static org.hamcrest.CoreMatchers.allOf;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.spy;

import android.Manifest;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;

import androidx.test.rule.GrantPermissionRule;

import com.example.group10.R;
import com.example.group10.config.AppConstants;
import com.example.group10.models.Job;
import com.example.group10.models.JobCategory;
import com.example.group10.models.JobStatus;
import com.example.group10.services.IJobService;
import com.example.group10.ui.EmployeeDashboardActivity;
import com.example.group10.util.ResultCallback;
import com.google.android.gms.maps.model.LatLng;

/**
 * Instrumented test, which will execute on an Android device.
 * This test class now uses Mockito to simulate authentication responses.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class EmployeeDashboardEspressoTest {

    @Rule
    public GrantPermissionRule permissionRule =
            GrantPermissionRule.grant(Manifest.permission.ACCESS_FINE_LOCATION);

    @Rule
    public MockitoRule rule = MockitoJUnit.rule();

    public Job[] sampleJobPostings;

    @Mock
    private IJobService mockJobService;

    private ActivityScenario<EmployeeDashboardActivity> scenario;

    @Before
    public void setup(){

        Job job1 = new Job("1", "Software Engineer", "You get to engineer software. Such fun!", 44.6375399570769, -63.58739569999997, "6225 University Ave, Halifax", JobCategory.Technology, "cs@dal.ca", JobStatus.HIRING) {
            @Override public float calculateDistanceInKm(LatLng from, LatLng to) { return 10f; }
            @Override public void setDistanceFromUserKm(float distance) {/* No Implementation */}
        };
        Job job2 = new Job("2", "Landscaping", "You get to scape land. Such fun!", 44.6375399570769, -63.58739569999997, "6225 University Ave, Halifax", JobCategory.Construction, "landscape4money@gmail.com", JobStatus.HIRING) {
            @Override public float calculateDistanceInKm(LatLng from, LatLng to) { return 50f; }
            @Override public void setDistanceFromUserKm(float distance) {/* No Implementation */}
        };
        Job job3 = new Job("3", "Grocery Store Clerk", "You get to clerk the store. Such fun!", 44.6375399570769, -63.58739569999997, "6225 University Ave, Halifax", JobCategory.Retail, "walmart@gmail.com", JobStatus.HIRING) {
            @Override public float calculateDistanceInKm(LatLng from, LatLng to) { return 100f; }
            @Override public void setDistanceFromUserKm(float distance) {/* No Implementation */}
        };

        sampleJobPostings = new Job[]{job1, job2, job3};

        doAnswer(invocation -> {
            ResultCallback<Job[]> callback = invocation.getArgument(0);
            callback.onSuccess(sampleJobPostings);
            return null;
        }).when(mockJobService).getJobs(any(ResultCallback.class));

        // Launch the activity and inject the mock service
        scenario = ActivityScenario.launch(EmployeeDashboardActivity.class);
        scenario.moveToState(Lifecycle.State.CREATED);
        scenario.onActivity(activity -> activity.setJobService(mockJobService));
        scenario.moveToState(Lifecycle.State.RESUMED);
    }

    @Test
    public void checkIfJobPostingsArePropagated() {
        onView(withId(R.id.job_category_spinner)).check(matches(withSpinnerText(containsString(AppConstants.JOB_CATEGORY_DEFAULT_VALUE))));
        onView(withId(R.id.job_postings_list)).check(matches(isDisplayed()));
        onView(withId(R.id.job_postings_list)).perform(RecyclerViewActions.scrollTo(hasDescendant(withText("Software Engineer"))));
        onView(withText("Software Engineer")).check(matches(isDisplayed()));
        onView(withId(R.id.job_postings_list)).perform(RecyclerViewActions.scrollTo(hasDescendant(withText("Landscaping"))));
        onView(withText("Landscaping")).check(matches(isDisplayed()));
        onView(withId(R.id.job_postings_list)).perform(RecyclerViewActions.scrollTo(hasDescendant(withText("Grocery Store Clerk"))));
        onView(withText("Grocery Store Clerk")).check(matches(isDisplayed()));
    }

    @Test
    public void checkIfDistanceIsCorrectlyUpdated() {
        onView(withId(R.id.distance_seekbar)).perform(setProgress(75));

        // Optionally verify the text view reflects this (assuming it updates accordingly)
        onView(withId(R.id.distance_seek_value)).check(matches(withText(containsString("75 km"))));
    }

    @Test
    public void checkJobFilter() {
        //Job Category Spinner
        onView(withId(R.id.job_category_spinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(JobCategory.Technology.name()))).perform(click());

        //Search Bar
        onView(withId(R.id.job_listings_search_bar)).perform(typeText("such fun"), closeSoftKeyboard());
        onView(withId(R.id.job_listings_search_button)).perform(click());

        //Distance Seekbar
        onView(withId(R.id.distance_seekbar)).perform(setProgress(10));

        //Checks
        onView(withId(R.id.job_postings_list)).check(matches(isDisplayed()));
        onView(withText("Software Engineer")).check(matches(isDisplayed()));
        onView(withText("Landscaping")).check(doesNotExist());
        onView(withText("Grocery Store Clerk")).check(doesNotExist());
        onView(withId(R.id.no_jobs_found_label)).check(matches(withText("")));
    }

    @Test
    public void checkNoJobPostings() throws InterruptedException {
        //Job Category Spinner
        onView(allOf(
                withId(R.id.job_category_spinner),
                isDescendantOfA(withId(R.id.employee_dashboard)), // root layout
                isDisplayed()
        )).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(JobCategory.Healthcare.name()))).perform(click());

        //Checks
        onView(withText("Software Engineer")).check(doesNotExist());
        onView(withText("Landscaping")).check(doesNotExist());
        onView(withText("Grocery Store Clerk")).check(doesNotExist());
        onView(withId(R.id.no_jobs_found_label)).check(matches(withText(AppConstants.NO_JOB_RESULTS)));
    }
}

