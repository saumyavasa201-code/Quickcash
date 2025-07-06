package com.example.group10.crud;

import com.example.group10.models.Application;
import com.example.group10.util.ResultCallback;

public interface IApplicationCRUD {

    void getApplication(String applicationID, ResultCallback<Application> callback);

    void updateApplication(Application application, ResultCallback<Application> callback);

    void deleteApplication(String applicationID, ResultCallback<Application> callback);

    void createApplication(Application application, ResultCallback<Application> callback);
}

