package com.example.group10;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

import com.example.group10.config.AppConstants;
import com.example.group10.models.Job;
import com.example.group10.models.JobCategory;
import com.example.group10.models.JobStatus;
import com.example.group10.models.Role;
import com.example.group10.models.User;
import com.example.group10.services.JobService;
import com.example.group10.crud.IJobCRUD;
import com.example.group10.services.UserService;
import com.example.group10.util.ResultCallback;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * Unit tests for job details and status logic.
 */
@RunWith(MockitoJUnitRunner.class)
public class JobServiceUnitTest {

    @Mock
    IJobCRUD mockJobCRUD;

    @Before
    public void setup() {
        mockJobCRUD = mock(IJobCRUD.class);
    }

    @Test
    public void getJob_Found() {
        // TODO: Implement test for job found
    }

    @Test
    public void getJob_NotFound() {
        // TODO: Implement test for job not found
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
        // TODO: Implement test for open job status
    }

    @Test
    public void jobStatus_Closed() {
        // TODO: Implement test for closed job status
    }
} 