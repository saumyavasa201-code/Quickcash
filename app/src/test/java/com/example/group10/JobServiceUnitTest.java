package com.example.group10;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

import com.example.group10.config.AppConstants;
import com.example.group10.models.Job;
import com.example.group10.models.JobCategory;
import com.example.group10.models.JobStatus;
import com.example.group10.models.Role;
import com.example.group10.models.User;
import com.example.group10.models.JobCategory;
import com.example.group10.models.JobStatus;
import com.example.group10.services.JobService;
import com.example.group10.crud.IJobCRUD;
import com.example.group10.services.UserService;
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
            testAddress,
            testLat,
            testLng,
            JobCategory.Technology,
            "employer@company.com",
            JobStatus.OPEN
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
    public void getAllJobs_Success() {
        // Arrange
        List<Job> jobList = new ArrayList<>();
        jobList.add(testJob);

        Job closedJob = new Job(
            "job456",
            "Closed Position",
            "This position is closed",
            testAddress,
            testLat,
            testLng,
            JobCategory.Marketing,
            "employer@company.com",
            JobStatus.CLOSED
        );
        jobList.add(closedJob);

        ArgumentCaptor<ResultCallback<List<Job>>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.getAllJobs(new ResultCallback<List<Job>>() {
            @Override
            public void onSuccess(List<Job> result) {
                assertEquals(2, result.size());
                assertEquals(testJob.getId(), result.get(0).getId());
                assertEquals(closedJob.getId(), result.get(1).getId());
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Should not fail");
            }
        });

        // Assert
        verify(mockJobCRUD).getAllJobs(callbackCaptor.capture());

        // Simulate successful response
        callbackCaptor.getValue().onSuccess(jobList);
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
        List<Job> openJobs = new ArrayList<>();
        openJobs.add(testJob);

        ArgumentCaptor<ResultCallback<List<Job>>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.getJobsByStatus(JobStatus.OPEN, new ResultCallback<List<Job>>() {
            @Override
            public void onSuccess(List<Job> result) {
                assertEquals(1, result.size());
                assertEquals(JobStatus.OPEN, result.get(0).getStatus());
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Should not fail");
            }
        });

        // Assert
        verify(mockJobCRUD).getJobsByStatus(eq(JobStatus.OPEN.name()), callbackCaptor.capture());

        // Simulate successful response
        callbackCaptor.getValue().onSuccess(openJobs);
    }

    @Test
    public void getOpenJobs_Success() {
        // Arrange
        List<Job> openJobs = new ArrayList<>();
        openJobs.add(testJob);

        ArgumentCaptor<ResultCallback<List<Job>>> callbackCaptor = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        jobService.getOpenJobs(new ResultCallback<List<Job>>() {
            @Override
            public void onSuccess(List<Job> result) {
                assertEquals(1, result.size());
                assertEquals(JobStatus.OPEN, result.get(0).getStatus());
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Should not fail");
            }
        });

        // Assert
        verify(mockJobCRUD).getJobsByStatus(eq(JobStatus.OPEN.name()), callbackCaptor.capture());

        // Simulate successful response
        callbackCaptor.getValue().onSuccess(openJobs);
    }

    @Test
    public void getJobs_Found() {
        JobService jobService = new JobService(mockJobCRUD);
        Job[] expectedJobs = new Job[]{
                new Job("1", "Software Engineer", "You get to engineer software. Such fun!", 44.6375399570769, -63.58739569999997, "6225 University Ave, Halifax", JobCategory.Technology, "cs@dal.ca", JobStatus.OPEN),
                new Job("2", "Landscaping", "You get to scape land. Such fun!", 44.6375399570769, -63.58739569999997, "6225 University Ave, Halifax", JobCategory.Construction, "landscape4money@gmail.com", JobStatus.OPEN),
                new Job("3", "Grocery Store Clerk", "You get to clerk the store. Such fun!", 44.6375399570769, -63.58739569999997, "6225 University Ave, Halifax", JobCategory.Retail, "walmart@gmail.com", JobStatus.OPEN),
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
        JobService jobService = new JobService(mockJobCRUD);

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
        JobService jobService = new JobService(mockJobCRUD);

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
    public void jobStatus_Open() {
        // Arrange
        testJob.setStatus(JobStatus.OPEN);

        // Act & Assert
        assertEquals(JobStatus.OPEN, testJob.getStatus());
        assertTrue(testJob.getStatus() == JobStatus.OPEN);
    }

    @Test
    public void jobStatus_Closed() {
        // Arrange
        testJob.setStatus(JobStatus.CLOSED);

        // Act & Assert
        assertEquals(JobStatus.CLOSED, testJob.getStatus());
        assertTrue(testJob.getStatus() == JobStatus.CLOSED);
    }

    @Test
    public void jobStatus_Filled() {
        // Arrange
        testJob.setStatus(JobStatus.FILLED);

        // Act & Assert
        assertEquals(JobStatus.FILLED, testJob.getStatus());
        assertTrue(testJob.getStatus() == JobStatus.FILLED);
    }
} 