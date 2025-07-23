package com.example.group10.payment;

import android.content.Context;

import com.example.group10.models.Job;
import com.example.group10.models.JobStatus;
import com.example.group10.services.JobService;
import com.example.group10.util.ResultCallback;

public class PaymentResultHandler {
    private final JobService jobService;
    private final ToastCallback toastCallback;

    public interface ToastCallback {
        void showToast(String message);
    }

    public PaymentResultHandler(JobService jobService, ToastCallback toastCallback) {
        this.jobService = jobService;
        this.toastCallback = toastCallback;
    }

    public void handlePaymentResult(String jobId, boolean paymentSuccess) {
        if (paymentSuccess) {
            jobService.getJob(jobId, new ResultCallback<Job>() {
                @Override
                public void onSuccess(Job job) {
                    job.setStatus(JobStatus.PAID);
                    jobService.updateJob(job, new ResultCallback<Job>() {
                        @Override
                        public void onSuccess(Job updatedJob) {
                            toastCallback.showToast("payment successful");
                        }

                        @Override
                        public void onFailure(String errorMessage) {
                            toastCallback.showToast("payment failed");
                        }
                    });
                }

                @Override
                public void onFailure(String errorMessage) {
                    toastCallback.showToast("payment failed");
                }
            });
        } else {
            toastCallback.showToast("payment failed");
        }
    }
} 