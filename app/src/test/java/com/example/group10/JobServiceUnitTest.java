package com.example.group10;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

import com.example.group10.config.AppConstants;
import com.example.group10.models.Job;
import com.example.group10.models.JobCategory;
import com.example.group10.models.JobStatus;
import com.example.group10.services.JobService;
import com.example.group10.crud.IJobCRUD;
import com.example.group10.util.ResultCallback;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for JobService class covering all CRUD operations and business logic.
 */
@RunWith(MockitoJUnitRunner.class)
public class JobServiceUnitTest {

    @Mock
    private IJobCRUD mockJobCRUD;

    private JobService jobService;
    private Job testJob;
    private String testAddress;
    private Double testLat;
    private Double testLng;

    @Before
    public void setup() {
        jobService = new JobService(mockJobCRUD);

        // Create a test job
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
    public void getJob_Success() {
        // Arrange
        String jobId = "job123";
        ArgumentCaptor<ResultCallback<Job>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.getJob(jobId, new ResultCallback<Job>() {
            @Override
            public void onSuccess(Job result) {
                assertEquals(testJob.getId(), result.getId());
                assertEquals(testJob.getTitle(), result.getTitle());
                assertEquals(testJob.getStatus(), result.getStatus());
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Should not fail");
            }
        });

        // Assert
        verify(mockJobCRUD).getJob(eq(jobId), callbackCaptor.capture());

        // Simulate successful response
        callbackCaptor.getValue().onSuccess(testJob);
    }

    @Test
    public void getJob_NotFound() {
        // Arrange
        String jobId = "nonexistent";
        ArgumentCaptor<ResultCallback<Job>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.getJob(jobId, new ResultCallback<Job>() {
            @Override
            public void onSuccess(Job result) {
                fail("Should not succeed");
            }

            @Override
            public void onFailure(String errorMessage) {
                assertEquals("Job not found", errorMessage);
            }
        });

        // Assert
        verify(mockJobCRUD).getJob(eq(jobId), callbackCaptor.capture());

        // Simulate failure response
        callbackCaptor.getValue().onFailure("Job not found");
    }

    @Test
    public void createJob_Success() {
        // Arrange
        ArgumentCaptor<ResultCallback<Job>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.createJob(testJob, new ResultCallback<Job>() {
            @Override
            public void onSuccess(Job result) {
                assertEquals(testJob.getId(), result.getId());
                assertEquals(testJob.getTitle(), result.getTitle());
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Should not fail");
            }
        });

        // Assert
        verify(mockJobCRUD).createJob(eq(testJob), callbackCaptor.capture());

        // Simulate successful response
        callbackCaptor.getValue().onSuccess(testJob);
    }

    @Test
    public void createJob_AlreadyExists() {
        // Arrange
        ArgumentCaptor<ResultCallback<Job>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.createJob(testJob, new ResultCallback<Job>() {
            @Override
            public void onSuccess(Job result) {
                fail("Should not succeed");
            }

            @Override
            public void onFailure(String errorMessage) {
                assertEquals("Job with this ID already exists", errorMessage);
            }
        });

        // Assert
        verify(mockJobCRUD).createJob(eq(testJob), callbackCaptor.capture());

        // Simulate failure response
        callbackCaptor.getValue().onFailure("Job with this ID already exists");
    }

    @Test
    public void updateJob_Success() {
        // Arrange
        testJob.setTitle("Updated Software Developer");
        ArgumentCaptor<ResultCallback<Job>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.updateJob(testJob, new ResultCallback<Job>() {
            @Override
            public void onSuccess(Job result) {
                assertEquals("Updated Software Developer", result.getTitle());
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Should not fail");
            }
        });

        // Assert
        verify(mockJobCRUD).updateJob(eq(testJob), callbackCaptor.capture());

        // Simulate successful response
        callbackCaptor.getValue().onSuccess(testJob);
    }

    @Test
    public void updateJob_NotFound() {
        // Arrange
        ArgumentCaptor<ResultCallback<Job>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.updateJob(testJob, new ResultCallback<Job>() {
            @Override
            public void onSuccess(Job result) {
                fail("Should not succeed");
            }

            @Override
            public void onFailure(String errorMessage) {
                assertEquals("Job not found", errorMessage);
            }
        });

        // Assert
        verify(mockJobCRUD).updateJob(eq(testJob), callbackCaptor.capture());

        // Simulate failure response
        callbackCaptor.getValue().onFailure("Job not found");
    }

    @Test
    public void deleteJob_Success() {
        // Arrange
        String jobId = "job123";
        ArgumentCaptor<ResultCallback<Job>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.deleteJob(jobId, new ResultCallback<Job>() {
            @Override
            public void onSuccess(Job result) {
                assertEquals(testJob.getId(), result.getId());
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Should not fail");
            }
        });

        // Assert
        verify(mockJobCRUD).deleteJob(eq(jobId), callbackCaptor.capture());

        // Simulate successful response
        callbackCaptor.getValue().onSuccess(testJob);
    }

    @Test
    public void deleteJob_NotFound() {
        // Arrange
        String jobId = "nonexistent";
        ArgumentCaptor<ResultCallback<Job>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.deleteJob(jobId, new ResultCallback<Job>() {
            @Override
            public void onSuccess(Job result) {
                fail("Should not succeed");
            }

            @Override
            public void onFailure(String errorMessage) {
                assertEquals("Job not found", errorMessage);
            }
        });

        // Assert
        verify(mockJobCRUD).deleteJob(eq(jobId), callbackCaptor.capture());

        // Simulate failure response
        callbackCaptor.getValue().onFailure("Job not found");
    }

    @Test
    public void getJobsByCategory_Success() {
        // Arrange
        List<Job> techJobs = new ArrayList<>();
        techJobs.add(testJob);

        ArgumentCaptor<ResultCallback<List<Job>>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.getJobsByCategory(JobCategory.Technology.toString(), new ResultCallback<List<Job>>() {
            @Override
            public void onSuccess(List<Job> result) {
                assertEquals(1, result.size());
                assertEquals(JobCategory.Technology, result.get(0).getCategory());
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Should not fail");
            }
        });

        // Assert
        verify(mockJobCRUD).getJobsByCategory(eq(JobCategory.Technology.toString()), callbackCaptor.capture());

        // Simulate successful response
        callbackCaptor.getValue().onSuccess(techJobs);
    }

    @Test
    public void getJobsByStatus_Success() {
        // Arrange
        List<Job> hiringJobs = new ArrayList<>();
        hiringJobs.add(testJob);

        ArgumentCaptor<ResultCallback<List<Job>>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.getJobsByStatus(JobStatus.HIRING, new ResultCallback<List<Job>>() {
            @Override
            public void onSuccess(List<Job> result) {
                assertEquals(1, result.size());
                assertEquals(JobStatus.HIRING, result.get(0).getStatus());
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Should not fail");
            }
        });

        // Assert
        verify(mockJobCRUD).getJobsByStatus(eq(JobStatus.HIRING.name()), callbackCaptor.capture());

        // Simulate successful response
        callbackCaptor.getValue().onSuccess(hiringJobs);
    }

    @Test
    public void getHiringJobs_Success() {
        // Arrange
        List<Job> hiringJobs = new ArrayList<>();
        hiringJobs.add(testJob);

        ArgumentCaptor<ResultCallback<List<Job>>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.getHiringJobs(new ResultCallback<List<Job>>() {
            @Override
            public void onSuccess(List<Job> result) {
                assertEquals(1, result.size());
                assertEquals(JobStatus.HIRING, result.get(0).getStatus());
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Should not fail");
            }
        });

        // Assert
        verify(mockJobCRUD).getJobsByStatus(eq(JobStatus.HIRING.name()), callbackCaptor.capture());

        // Simulate successful response
        callbackCaptor.getValue().onSuccess(hiringJobs);
    }

    @Test
    public void getJobs_Found() {
        Job[] expectedJobs = new Job[]{
                new Job("1", "Software Engineer", "You get to engineer software. Such fun!", 44.6375399570769, -63.58739569999997, "6225 University Ave, Halifax", JobCategory.Technology, "cs@dal.ca", JobStatus.HIRING),
                new Job("2", "Landscaping", "You get to scape land. Such fun!", 44.6375399570769, -63.58739569999997, "6225 University Ave, Halifax", JobCategory.Construction, "landscape4money@gmail.com", JobStatus.HIRING),
                new Job("3", "Grocery Store Clerk", "You get to clerk the store. Such fun!", 44.6375399570769, -63.58739569999997, "6225 University Ave, Halifax", JobCategory.Retail, "walmart@gmail.com", JobStatus.HIRING),
        };

        doAnswer(invocation -> {
            ResultCallback<Job[]> callback = invocation.getArgument(0);
            callback.onSuccess(expectedJobs);
            return null;
        }).when(mockJobCRUD).getJobs(any(ResultCallback.class));

        jobService.getJobs(new ResultCallback<Job[]>() {
            @Override
            public void onSuccess(Job[] jobs) {
                assertEquals(expectedJobs.length, jobs.length);
            }

            @Override
            public void onFailure(String error) {
                fail();
            }
        });
    }

    @Test
    public void getJobs_Empty() {

        doAnswer(invocation -> {
            ResultCallback<Job[]> callback = invocation.getArgument(0);
            callback.onSuccess(new Job[0]);
            return null;
        }).when(mockJobCRUD).getJobs(any(ResultCallback.class));

        jobService.getJobs(new ResultCallback<Job[]>() {
            @Override
            public void onSuccess(Job[] jobs) {
                assertEquals(0, jobs.length);
            }

            @Override
            public void onFailure(String error) {
                fail();
            }
        });
    }

    @Test
    public void getJobs_JobsPathNotFound() {
        doAnswer(invocation -> {
            ResultCallback<Job[]> callback = invocation.getArgument(0);
            callback.onFailure(AppConstants.JOBS_PATH_NOT_FOUND);
            return null;
        }).when(mockJobCRUD).getJobs(any(ResultCallback.class));

        jobService.getJobs(new ResultCallback<Job[]>() {
            @Override
            public void onSuccess(Job[] jobs) {
                fail();
            }

            @Override
            public void onFailure(String error) {
                assertEquals(AppConstants.JOBS_PATH_NOT_FOUND, error);
            }
        });
    }

    @Test
    public void updateJobStatusToPaid_Success() {
        // Arrange
        testJob.setStatus(JobStatus.COMPLETED);
        ArgumentCaptor<ResultCallback<Job>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Simulate payment success: set status to PAID and update
        testJob.setStatus(JobStatus.PAID);
        jobService.updateJob(testJob, new ResultCallback<Job>() {
            @Override
            public void onSuccess(Job result) {
                assertEquals(JobStatus.PAID, result.getStatus());
            }
            @Override
            public void onFailure(String errorMessage) {
                fail("Should not fail on payment success");
            }
        });
        verify(mockJobCRUD).updateJob(eq(testJob), callbackCaptor.capture());
        callbackCaptor.getValue().onSuccess(testJob);
    }

    @Test
    public void updateJobStatusToPaid_Failure() {
        // Arrange
        testJob.setStatus(JobStatus.COMPLETED);
        ArgumentCaptor<ResultCallback<Job>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Simulate payment failure: do not update status
        jobService.updateJob(testJob, new ResultCallback<Job>() {
            @Override
            public void onSuccess(Job result) {
                fail("Should not succeed if payment fails");
            }
            @Override
            public void onFailure(String errorMessage) {
                assertEquals("Payment failed", errorMessage);
                // Status should remain COMPLETED
                assertEquals(JobStatus.COMPLETED, testJob.getStatus());
            }
        });
        verify(mockJobCRUD).updateJob(eq(testJob), callbackCaptor.capture());
        callbackCaptor.getValue().onFailure("Payment failed");
    }

    @Test
    public void jobStatus_Hiring() {
        // Arrange
        testJob.setStatus(JobStatus.HIRING);

        // Act & Assert
        assertEquals(JobStatus.HIRING, testJob.getStatus());
        assertSame(JobStatus.HIRING, testJob.getStatus());
    }

    @Test
    public void jobStatus_Filled() {
        // Arrange
        testJob.setStatus(JobStatus.FILLED);

        // Act & Assert
        assertEquals(JobStatus.FILLED, testJob.getStatus());
        assertSame(JobStatus.FILLED, testJob.getStatus());
    }

    @Test
    public void jobStatus_Completed() {
        // Arrange
        testJob.setStatus(JobStatus.COMPLETED);

        // Act & Assert
        assertEquals(JobStatus.COMPLETED, testJob.getStatus());
        assertSame(JobStatus.COMPLETED, testJob.getStatus());
    }

    @Test
    public void jobStatus_Paid() {
        // Arrange
        testJob.setStatus(JobStatus.PAID);

        // Act & Assert
        assertEquals(JobStatus.PAID, testJob.getStatus());
        assertSame(JobStatus.PAID, testJob.getStatus());
    }
} 