package com.example.group10.Espresso;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.mockito.ArgumentMatchers.any;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.group10.models.Job;
import com.example.group10.models.JobCategory;
import com.example.group10.ui.EmployeeDashboardActivity;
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
    public ActivityScenarioRule<EmployeeDashboardActivity> activityRule =
            new ActivityScenarioRule<>(EmployeeDashboardActivity.class);

    @Rule
    public MockitoRule rule = MockitoJUnit.rule();

    public Job[] sampleJobPostings;

    @Before
    public void setup() {
        sampleJobPostings = new Job[]{
                new Job("Software Engineer", "You get to engineer software. Such fun!", new LatLng(44.6375399570769, -63.58739569999997), JobCategory.Technology, "cs@dal.ca"),
                new Job("Landscaping", "You get to scape land. Such fun!", new LatLng(44.6375399570769, -63.58739569999997), JobCategory.Construction, "landscape4money@gmail.com"),
                new Job("Grocery Store Clerk", "You get to clerk the store. Such fun!", new LatLng(44.6375399570769, -63.58739569999997), JobCategory.Retail, "walmart@gmail.com"),
        };
    }

    @Test
    public void checkIfJobPostingsArePropagated() {

    }

    @Test
    public void checkIfDistanceIsCorrectlyUpdated() {

    }

    @Test
    public void checkIfJobFilterRemovedCorrectJobs() {
        //TODO: Mock GetJobCall instead of EmployeeDashboardActivity method

    }

    @Test
    public void checkIfJobFilterLeftCorrectJobs() {

    }
}

