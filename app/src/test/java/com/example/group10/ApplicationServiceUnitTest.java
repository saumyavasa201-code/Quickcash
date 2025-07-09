package com.example.group10;

import com.example.group10.crud.IApplicationCRUD;
import com.example.group10.models.Application;
import com.example.group10.models.ApplicationStatus;
import com.example.group10.services.ApplicationService;
import com.example.group10.util.ResultCallback;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ApplicationService.
 * These tests use Mockito to mock the IApplicationCRUD interface and simulate
 * various scenarios related to approving, declining, and checking applications.
 */
public class ApplicationServiceUnitTest {

    private IApplicationCRUD mockCRUD;
    private ApplicationService applicationService;

    @Before
    public void setUp() {
        mockCRUD = mock(IApplicationCRUD.class);
        applicationService = new ApplicationService(mockCRUD);
    }

    /**
     * Test Case: Successfully approve an application.
     * Simulates fetching an existing application and updating its status to ACCEPTED.
     */
    @Test
    public void testApproveApplication_Success() {
        Application app = new Application(
                "app1",
                "job1",
                "testuser1@dal.ca",
                "Subject",
                "Message",
                ApplicationStatus.APPLIED);

        doAnswer(invocation -> {
            ResultCallback<Application> callback = invocation.getArgument(1);
            callback.onSuccess(app);
            return null;
        }).when(mockCRUD).getApplication(eq("app1"), any());

        doAnswer(invocation -> {
            ResultCallback<Application> callback = invocation.getArgument(1);
            callback.onSuccess(invocation.getArgument(0));
            return null;
        }).when(mockCRUD).updateApplication(any(), any());

        applicationService.getApplication("app1", new ResultCallback<>() {
            @Override
            public void onSuccess(Application application) {
                application.setStatus(ApplicationStatus.ACCEPTED);
                applicationService.updateApplication(application, new ResultCallback<>() {
                    @Override
                    public void onSuccess(Application updatedApp) {
                        assertEquals(ApplicationStatus.ACCEPTED, updatedApp.getStatus());
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        fail("Update should not fail");
                    }
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Get should not fail");
            }
        });
    }

    /**
     * Test Case: Successfully decline an application.
     * Simulates fetching an existing application and updating its status to DECLINED.
     */
    @Test
    public void testDeclineApplication_Success() {
        Application app = new Application(
                "app2",
                "job1",
                "testuser1@dal.ca",
                "Subject",
                "Message",
                ApplicationStatus.APPLIED);

        doAnswer(invocation -> {
            ResultCallback<Application> callback = invocation.getArgument(1);
            callback.onSuccess(app);
            return null;
        }).when(mockCRUD).getApplication(eq("app2"), any());

        doAnswer(invocation -> {
            ResultCallback<Application> callback = invocation.getArgument(1);
            callback.onSuccess(invocation.getArgument(0));
            return null;
        }).when(mockCRUD).updateApplication(any(), any());

        applicationService.getApplication("app2", new ResultCallback<>() {
            @Override
            public void onSuccess(Application application) {
                application.setStatus(ApplicationStatus.DECLINED);
                applicationService.updateApplication(application, new ResultCallback<>() {
                    @Override
                    public void onSuccess(Application updatedApp) {
                        assertEquals(ApplicationStatus.DECLINED, updatedApp.getStatus());
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        fail("Update should not fail");
                    }
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Get should not fail");
            }
        });
    }

    /**
     * Test Case: Check if a user has applied to a job and returns true.
     * Simulates the scenario where the user has already applied.
     */
    @Test
    public void testHasUserApplied_True() {
        doAnswer(invocation -> {
            ResultCallback<Boolean> callback = invocation.getArgument(2);
            callback.onSuccess(true);
            return null;
        }).when(mockCRUD).hasUserApplied(eq("job1"), eq("testuser1@dal.ca"), any());

        applicationService.hasUserApplied("job1", "testuser1@dal.ca", new ResultCallback<>() {
            @Override
            public void onSuccess(Boolean result) {
                assertTrue(result);
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Should not fail");
            }
        });
    }

    /**
     * Test Case: Check if a user has applied to a job and returns false.
     * Simulates the scenario where the user has not applied.
     */
    @Test
    public void testHasUserApplied_False() {
        doAnswer(invocation -> {
            ResultCallback<Boolean> callback = invocation.getArgument(2);
            callback.onSuccess(false);
            return null;
        }).when(mockCRUD).hasUserApplied(eq("job1"), eq("testuser2@dal.ca"), any());

        applicationService.hasUserApplied("job1", "testuser2@dal.ca", new ResultCallback<>() {
            @Override
            public void onSuccess(Boolean result) {
                assertFalse(result);
            }

            @Override
            public void onFailure(String errorMessage) {
                fail("Should not fail");
            }
        });
    }
}
