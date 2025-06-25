package com.example.group10.crud;

import com.example.group10.models.User;
import com.example.group10.util.ResultCallback;

import java.util.Map;

public interface IUserCRUD {
    void getUser(String email, ResultCallback<User> callback);

    void updateUser(User user, ResultCallback<User> callback);

    void deleteUser(String email, ResultCallback<User> callback);

    void createUser(User user, ResultCallback<User> callback);
}
