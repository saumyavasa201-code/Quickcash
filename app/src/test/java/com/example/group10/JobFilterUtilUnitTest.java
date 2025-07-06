package com.example.group10;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.group10.config.AppConstants;
import com.example.group10.models.Job;
import com.example.group10.models.JobCategory;
import com.example.group10.models.JobStatus;
import com.example.group10.util.JobFilterUtil;
import com.example.group10.validator.CredentialValidator;
import com.google.android.gms.maps.model.LatLng;

import org.junit.Before;
import org.junit.Test;

public class JobFilterUtilUnitTest {

    Job[] jobPostings;

    @Before
    public void setup() {
        jobPostings = new Job[]{
                new Job("1", "Software Engineer", "You get to engineer software. Such fun!", 44.6375399570769, -63.58739569999997, "6225 University Ave, Halifax", JobCategory.Technology, "cs@dal.ca", JobStatus.OPEN),
                new Job("2", "Landscaping", "You get to scape land. Such fun!", 44.6375399570769, -63.58739569999997, "6225 University Ave, Halifax", JobCategory.Construction, "landscape4money@gmail.com", JobStatus.OPEN),
                new Job("3", "Grocery Store Clerk", "You get to clerk the store. Such fun!", 44.6375399570769, -63.58739569999997, "6225 University Ave, Halifax", JobCategory.Retail, "walmart@gmail.com", JobStatus.OPEN),
        };
    }

    @Test
    public void FilterByCategory_ShouldReturnAll() {
        Job[] filteredJobs = JobFilterUtil.filterByCategory(jobPostings, AppConstants.JOB_CATEGORY_DEFAULT_VALUE);
        assertEquals(3, filteredJobs.length);
    }

    @Test
    public void FilterByCategory_ShouldReturnOne() {
        Job[] filteredJobs = JobFilterUtil.filterByCategory(jobPostings, JobCategory.Technology.name());
        assertEquals(1, filteredJobs.length);
    }

    @Test
    public void FilterByCategory_ShouldReturnCorrectCategory() {
        Job[] filteredJobs = JobFilterUtil.filterByCategory(jobPostings, JobCategory.Technology.name());
        assertEquals(JobCategory.Technology, filteredJobs[0].getCategory());
    }

    @Test
    public void FilterByCategory_ShouldReturnNone() {
        Job[] filteredJobs = JobFilterUtil.filterByCategory(jobPostings, JobCategory.Healthcare.name());
        assertEquals(0, filteredJobs.length);
    }

    @Test
    public void FilterByQuery_EmptyShouldReturnAll() {
        Job[] filteredJobs = JobFilterUtil.filterByQuery(jobPostings, "");
        assertEquals(3, filteredJobs.length);
    }

    @Test
    public void FilterByQuery_ShouldReturnMultiple() {
        Job[] filteredJobs = JobFilterUtil.filterByQuery(jobPostings, "such fun");
        assertEquals(3, filteredJobs.length);
    }

    @Test
    public void FilterByQuery_ShouldReturnOne() {
        Job[] filteredJobs = JobFilterUtil.filterByQuery(jobPostings, "Software Engineer");
        assertEquals(1, filteredJobs.length);
    }

    @Test
    public void FilterByQuery_ShouldReturnCorrectJob() {
        Job[] filteredJobs = JobFilterUtil.filterByQuery(jobPostings, "Software Engineer");
        assertEquals("Software Engineer", filteredJobs[0].getTitle());
    }

    @Test
    public void FilterByQuery_ShouldReturnNone() {
        Job[] filteredJobs = JobFilterUtil.filterByQuery(jobPostings, "Backup Dancer");
        assertEquals(0, filteredJobs.length);
    }

    @Test
    public void FilterByJobCategoryAndQuery_ReturnOne() {
        Job[] filteredJobsByCategory = JobFilterUtil.filterByCategory(jobPostings, JobCategory.Technology.name());
        Job[] filteredJobs = JobFilterUtil.filterByQuery(filteredJobsByCategory, "Software");
        assertEquals(1, filteredJobs.length);
    }

    @Test
    public void FilterByJobCategoryAndQuery_ReturnNone() {
        Job[] filteredJobsByCategory = JobFilterUtil.filterByCategory(jobPostings, JobCategory.Technology.name());
        Job[] filteredJobs = JobFilterUtil.filterByQuery(filteredJobsByCategory, "Cloud");
        assertEquals(0, filteredJobs.length);
    }

    @Test
    public void FilterByJobDistance_ReturnOne() {
        jobPostings[0].setDistanceFromUserKm(10);
        jobPostings[1].setDistanceFromUserKm(100);
        jobPostings[2].setDistanceFromUserKm(1000);
        Job[] filteredJobsByDistance = JobFilterUtil.filterByDistance(jobPostings, 100);
        assertEquals(2, filteredJobsByDistance.length);
    }

    @Test
    public void FilterByJobDistance_ReturnNone() {
        jobPostings[0].setDistanceFromUserKm(101);
        jobPostings[1].setDistanceFromUserKm(1000);
        jobPostings[2].setDistanceFromUserKm(10000);
        Job[] filteredJobsByDistance = JobFilterUtil.filterByDistance(jobPostings, 100);
        assertEquals(0, filteredJobsByDistance.length);
    }
}
