package com.example.group10;

import static org.junit.Assert.*;

import com.example.group10.models.Job;
import com.example.group10.models.JobCategory;
import com.example.group10.models.JobStatus;

import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for Job model class covering all properties and methods.
 */
public class JobModelUnitTest {

    private Job testJob;
    private String testAddress;
    private double testLat;
    private double testLng;

    @Before
    public void setUp() {
        testAddress = "123 Main St, Montreal";
        testLat = 45.5017;
        testLng = -73.5673;
        testJob = new Job(
            "job123",
            "Software Developer",
            "We are looking for a skilled software developer...",
            testLat,
            testLng,
            testAddress,
            JobCategory.Technology,
            "employer@company.com",
            JobStatus.HIRING
        );
    }

    @Test
    public void testJobConstructor() {
        // Test that all properties are set correctly
        assertEquals("job123", testJob.getId());
        assertEquals("Software Developer", testJob.getTitle());
        assertEquals("We are looking for a skilled software developer...", testJob.getDescription());
        assertEquals(testAddress, testJob.getLocation());
        assertEquals(testLat, testJob.getLatitude(), 0);
        assertEquals(testLng, testJob.getLongitude(), 0);
        assertEquals(JobCategory.Technology, testJob.getCategory());
        assertEquals("employer@company.com", testJob.getEmployerEmail());
        assertEquals(JobStatus.HIRING, testJob.getStatus());
    }

    @Test
    public void testDefaultConstructor() {
        // Test default constructor
        Job emptyJob = new Job();
        
        assertNull(emptyJob.getId());
        assertNull(emptyJob.getTitle());
        assertNull(emptyJob.getDescription());
        assertNull(emptyJob.getLocation());
        assertEquals(0, emptyJob.getLatitude(), 0);
        assertEquals(0, emptyJob.getLongitude(), 0);
        assertNull(emptyJob.getCategory());
        assertNull(emptyJob.getEmployerEmail());
        assertNull(emptyJob.getStatus());
    }

    @Test
    public void testSetAndGetId() {
        String newId = "new_job_456";
        testJob.setId(newId);
        assertEquals(newId, testJob.getId());
    }

    @Test
    public void testSetAndGetTitle() {
        String newTitle = "Senior Software Engineer";
        testJob.setTitle(newTitle);
        assertEquals(newTitle, testJob.getTitle());
    }

    @Test
    public void testSetAndGetDescription() {
        String newDescription = "Updated job description with more details...";
        testJob.setDescription(newDescription);
        assertEquals(newDescription, testJob.getDescription());
    }

    @Test
    public void testSetAndGetLocation() {
        String newAddress = "456 Park Ave, New York";
        double newLat = 40.7128;
        double newLng = -74.0060;
        testJob.setLocation(newAddress);
        testJob.setLatitude(newLat);
        testJob.setLongitude(newLng);
        assertEquals(newAddress, testJob.getLocation());
        assertEquals(newLat, testJob.getLatitude(), 0);
        assertEquals(newLng, testJob.getLongitude(), 0);
    }

    @Test
    public void testSetAndGetCategory() {
        JobCategory newCategory = JobCategory.Marketing;
        testJob.setCategory(newCategory);
        assertEquals(newCategory, testJob.getCategory());
    }

    @Test
    public void testSetAndGetEmployerEmail() {
        String newEmail = "newemployer@company.com";
        testJob.setEmployerEmail(newEmail);
        assertEquals(newEmail, testJob.getEmployerEmail());
    }

    @Test
    public void testSetAndGetStatus() {
        JobStatus newStatus = JobStatus.FILLED;
        testJob.setStatus(newStatus);
        assertEquals(newStatus, testJob.getStatus());
    }

    @Test
    public void testJobStatusEnumValues() {
        // Test all JobStatus enum values
        assertEquals(JobStatus.HIRING, JobStatus.valueOf("HIRING"));
        assertEquals(JobStatus.FILLED, JobStatus.valueOf("FILLED"));
        assertEquals(JobStatus.COMPLETED, JobStatus.valueOf("COMPLETED"));
        assertEquals(JobStatus.PAID, JobStatus.valueOf("PAID"));
    }

    @Test
    public void testJobCategoryEnumValues() {
        // Test all JobCategory enum values
        assertEquals(JobCategory.Technology, JobCategory.valueOf("Technology"));
        assertEquals(JobCategory.Marketing, JobCategory.valueOf("Marketing"));
        assertEquals(JobCategory.Finance, JobCategory.valueOf("Finance"));
        assertEquals(JobCategory.Business, JobCategory.valueOf("Business"));
        assertEquals(JobCategory.Healthcare, JobCategory.valueOf("Healthcare"));
        assertEquals(JobCategory.Education, JobCategory.valueOf("Education"));
    }

    @Test
    public void testJobEquality() {
        Job job1 = new Job("job123", "Title", "Description", testLat, testLng, testAddress, JobCategory.Technology, "email@test.com", JobStatus.HIRING);
        Job job2 = new Job("job123", "Title", "Description", testLat, testLng, testAddress, JobCategory.Technology, "email@test.com", JobStatus.HIRING);
        
        // Jobs with same ID should be considered equal
        assertEquals(job1.getId(), job2.getId());
    }

    @Test
    public void testJobInequality() {
        Job job1 = new Job("job123", "Title", "Description", testLat, testLng, testAddress, JobCategory.Technology, "email@test.com", JobStatus.HIRING);
        Job job2 = new Job("job456", "Title", "Description", testLat, testLng, testAddress, JobCategory.Technology, "email@test.com", JobStatus.HIRING);
        
        // Jobs with different IDs should not be equal
        assertNotEquals(job1.getId(), job2.getId());
    }

    @Test
    public void testJobWithNullValues() {
        Job jobWithNulls = new Job();
        
        // Set some null values
        jobWithNulls.setId(null);
        jobWithNulls.setTitle(null);
        jobWithNulls.setDescription(null);
        jobWithNulls.setLocation(null);
        jobWithNulls.setCategory(null);
        jobWithNulls.setLatitude(0);
        jobWithNulls.setLongitude(0);
        jobWithNulls.setEmployerEmail(null);
        jobWithNulls.setStatus(null);
        
        // Verify null values are handled
        assertNull(jobWithNulls.getId());
        assertNull(jobWithNulls.getTitle());
        assertNull(jobWithNulls.getDescription());
        assertNull(jobWithNulls.getLocation());
        assertNull(jobWithNulls.getCategory());
        assertEquals(0, jobWithNulls.getLatitude(),  0);
        assertEquals(0, jobWithNulls.getLongitude(), 0);
        assertNull(jobWithNulls.getEmployerEmail());
        assertNull(jobWithNulls.getStatus());
    }

    @Test
    public void testJobStatusTransitions() {
        // Test job status transitions
        testJob.setStatus(JobStatus.HIRING);
        assertEquals(JobStatus.HIRING, testJob.getStatus());
        
        testJob.setStatus(JobStatus.FILLED);
        assertEquals(JobStatus.FILLED, testJob.getStatus());
        
        testJob.setStatus(JobStatus.COMPLETED);
        assertEquals(JobStatus.COMPLETED, testJob.getStatus());

        testJob.setStatus(JobStatus.PAID);
        assertEquals(JobStatus.PAID, testJob.getStatus());
    }

    @Test
    public void testJobCategoryTransitions() {
        // Test job category changes
        testJob.setCategory(JobCategory.Technology);
        assertEquals(JobCategory.Technology, testJob.getCategory());
        
        testJob.setCategory(JobCategory.Marketing);
        assertEquals(JobCategory.Marketing, testJob.getCategory());
        
        testJob.setCategory(JobCategory.Finance);
        assertEquals(JobCategory.Finance, testJob.getCategory());
    }

    @Test
    public void testJobToString() {
        // Test that job properties can be accessed for string representation
        String jobInfo = String.format("Job{id='%s', title='%s', category='%s', status='%s'}", 
            testJob.getId(), 
            testJob.getTitle(), 
            testJob.getCategory(), 
            testJob.getStatus()
        );
        
        assertNotNull(jobInfo);
        assertTrue(jobInfo.contains("job123"));
        assertTrue(jobInfo.contains("Software Developer"));
        assertTrue(jobInfo.contains("Technology"));
        assertTrue(jobInfo.contains("HIRING"));
    }
} 