package com.example.group10.payment;

import android.content.Context;

import com.example.group10.models.Job;
import com.example.group10.models.JobStatus;
import com.example.group10.services.JobService;
import com.example.group10.util.ResultCallback;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.mockito.Mockito.*;

public class PaymentResultHandlerTest {

    JobService mockJobService;
    PaymentResultHandler.ToastCallback mockToastCallback;
    PaymentResultHandler handler;
    Job testJob;

    @Before
    public void setUp() {
        mockJobService = mock(JobService.class);
        mockToastCallback = mock(PaymentResultHandler.ToastCallback.class);
        handler = new PaymentResultHandler(mockJobService, mockToastCallback);
        testJob = new Job();
        testJob.setId("test_job_123");
        testJob.setStatus(JobStatus.COMPLETED);
    }

    @Test
    public void testHandlePaymentResult_Success() {
        // Arrange
        ArgumentCaptor<ResultCallback<Job>> getJobCallback = ArgumentCaptor.forClass(ResultCallback.class);
        ArgumentCaptor<ResultCallback<Job>> updateJobCallback = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        handler.handlePaymentResult("test_job_123", true);

        // Simulate getJob success
        verify(mockJobService).getJob(eq("test_job_123"), getJobCallback.capture());
        getJobCallback.getValue().onSuccess(testJob);

        // Simulate updateJob success
        verify(mockJobService).updateJob(eq(testJob), updateJobCallback.capture());
        updateJobCallback.getValue().onSuccess(testJob);

        // Verify success toast was shown
        verify(mockToastCallback).showToast("payment successful");
    }

    @Test
    public void testHandlePaymentResult_Failure() {
        // Act
        handler.handlePaymentResult("test_job_123", false);

        // Should show payment failed toast, no job update
        verify(mockJobService, never()).getJob(anyString(), any());
        verify(mockToastCallback).showToast("payment failed");
    }

    @Test
    public void testHandlePaymentResult_JobUpdateFailure() {
        // Arrange
        ArgumentCaptor<ResultCallback<Job>> getJobCallback = ArgumentCaptor.forClass(ResultCallback.class);

        // Act
        handler.handlePaymentResult("test_job_123", true);

        // Simulate getJob success but updateJob failure
        verify(mockJobService).getJob(eq("test_job_123"), getJobCallback.capture());
        getJobCallback.getValue().onSuccess(testJob);

        ArgumentCaptor<ResultCallback<Job>> updateJobCallback = ArgumentCaptor.forClass(ResultCallback.class);
        verify(mockJobService).updateJob(eq(testJob), updateJobCallback.capture());
        updateJobCallback.getValue().onFailure("Update failed");

        // Verify failure toast was shown
        verify(mockToastCallback).showToast("payment failed");
    }
} 