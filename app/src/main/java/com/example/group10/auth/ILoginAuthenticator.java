package com.example.group10.auth;

import com.example.group10.models.Role;
import com.example.group10.util.ResultCallback;

public interface ILoginAuthenticator {
    void login(String email, String password, ResultCallback<Role> callback);
}
