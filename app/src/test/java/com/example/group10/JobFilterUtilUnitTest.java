package com.example.group10;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.group10.config.AppConstants;
import com.example.group10.models.Job;
import com.example.group10.models.JobCategory;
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
                new Job("Software Engineer", "You get to engineer software. Such fun!", new LatLng(44.6375399570769, -63.58739569999997), JobCategory.Technology, "cs@dal.ca"),
                new Job("Landscaping", "You get to scape land. Such fun!", new LatLng(44.6375399570769, -63.58739569999997), JobCategory.Construction, "landscape4money@gmail.com"),
                new Job("Grocery Store Clerk", "You get to clerk the store. Such fun!", new LatLng(44.6375399570769, -63.58739569999997), JobCategory.Retail, "walmart@gmail.com"),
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
}
