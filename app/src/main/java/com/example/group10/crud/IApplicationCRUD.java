package com.example.group10.crud;

import com.example.group10.models.Application;
import com.example.group10.util.ResultCallback;

import java.util.List;

public interface IApplicationCRUD {

    void getApplication(String applicationID, ResultCallback<Application> callback);

    void updateApplication(Application application, ResultCallback<Application> callback);

    void deleteApplication(String applicationID, ResultCallback<Application> callback);

    void createApplication(Application application, ResultCallback<Application> callback);

    void hasUserApplied(String jobId, String userEmail, ResultCallback<Boolean> callback);

    void isUserAccepted(String jobId, String userEmail, ResultCallback<Boolean> callback);

    void getApplicationsByJobId(String jobId, ResultCallback<List<Application>> callback);

    void getApplicationsByEmail(String email, ResultCallback<List<Application>> callback);
}
