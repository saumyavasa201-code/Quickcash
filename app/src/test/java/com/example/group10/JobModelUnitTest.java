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
    private Double testLat;
    private Double testLng;

    @Before
    public void setUp() {
        testAddress = "123 Main St, Montreal";
        testLat = 45.5017;
        testLng = -73.5673;
        testJob = new Job(
            "job123",
            "Software Developer",
            "We are looking for a skilled software developer...",
            testAddress,
            testLat,
            testLng,
            JobCategory.Technology,
            "employer@company.com",
            JobStatus.OPEN
        );
    }

    @Test
    public void testJobConstructor() {
        // Test that all properties are set correctly
        assertEquals("job123", testJob.getId());
        assertEquals("Software Developer", testJob.getTitle());
        assertEquals("We are looking for a skilled software developer...", testJob.getDescription());
        assertEquals(testAddress, testJob.getLocation());
        assertEquals(testLat, testJob.getLatitude());
        assertEquals(testLng, testJob.getLongitude());
        assertEquals(JobCategory.Technology, testJob.getCategory());
        assertEquals("employer@company.com", testJob.getEmployerEmail());
        assertEquals(JobStatus.OPEN, testJob.getStatus());
    }

    @Test
    public void testDefaultConstructor() {
        // Test default constructor
        Job emptyJob = new Job();
        
        assertNull(emptyJob.getId());
        assertNull(emptyJob.getTitle());
        assertNull(emptyJob.getDescription());
        assertNull(emptyJob.getLocation());
        assertNull(emptyJob.getLatitude());
        assertNull(emptyJob.getLongitude());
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
        Double newLat = 40.7128;
        Double newLng = -74.0060;
        testJob.setLocation(newAddress);
        testJob.setLatitude(newLat);
        testJob.setLongitude(newLng);
        assertEquals(newAddress, testJob.getLocation());
        assertEquals(newLat, testJob.getLatitude());
        assertEquals(newLng, testJob.getLongitude());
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
        JobStatus newStatus = JobStatus.CLOSED;
        testJob.setStatus(newStatus);
        assertEquals(newStatus, testJob.getStatus());
    }

    @Test
    public void testJobStatusEnumValues() {
        // Test all JobStatus enum values
        assertEquals(JobStatus.OPEN, JobStatus.valueOf("OPEN"));
        assertEquals(JobStatus.CLOSED, JobStatus.valueOf("CLOSED"));
        assertEquals(JobStatus.FILLED, JobStatus.valueOf("FILLED"));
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
        Job job1 = new Job("job123", "Title", "Description", testAddress, testLat, testLng, JobCategory.Technology, "email@test.com", JobStatus.OPEN);
        Job job2 = new Job("job123", "Title", "Description", testAddress, testLat, testLng, JobCategory.Technology, "email@test.com", JobStatus.OPEN);
        
        // Jobs with same ID should be considered equal
        assertEquals(job1.getId(), job2.getId());
    }

    @Test
    public void testJobInequality() {
        Job job1 = new Job("job123", "Title", "Description", testAddress, testLat, testLng, JobCategory.Technology, "email@test.com", JobStatus.OPEN);
        Job job2 = new Job("job456", "Title", "Description", testAddress, testLat, testLng, JobCategory.Technology, "email@test.com", JobStatus.OPEN);
        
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
        jobWithNulls.setLatitude(null);
        jobWithNulls.setLongitude(null);
        jobWithNulls.setCategory(null);
        jobWithNulls.setEmployerEmail(null);
        jobWithNulls.setStatus(null);
        
        // Verify null values are handled
        assertNull(jobWithNulls.getId());
        assertNull(jobWithNulls.getTitle());
        assertNull(jobWithNulls.getDescription());
        assertNull(jobWithNulls.getLocation());
        assertNull(jobWithNulls.getLatitude());
        assertNull(jobWithNulls.getLongitude());
        assertNull(jobWithNulls.getCategory());
        assertNull(jobWithNulls.getEmployerEmail());
        assertNull(jobWithNulls.getStatus());
    }

    @Test
    public void testJobStatusTransitions() {
        // Test job status transitions
        testJob.setStatus(JobStatus.OPEN);
        assertEquals(JobStatus.OPEN, testJob.getStatus());
        
        testJob.setStatus(JobStatus.FILLED);
        assertEquals(JobStatus.FILLED, testJob.getStatus());
        
        testJob.setStatus(JobStatus.CLOSED);
        assertEquals(JobStatus.CLOSED, testJob.getStatus());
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
        assertTrue(jobInfo.contains("OPEN"));
    }
} 