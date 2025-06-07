package com.example.group10.auth;

import com.example.group10.models.User;

/**
 * An implementation of the ILoginAuth interface.
 */
public class LoginAuthenticator implements ILoginAuth {

    private final IUserService userService;

    public LoginAuthenticator(IUserService userService) {
        this.userService = userService;
    }

    /**
     * Authenticates a user by checking their credentials. It uses the IUserService
     * to find the user, then compares the provided password.
     *
     * @param email The user's email.
     * @param password The user's password.
     * @param listener The listener to be notified of the authentication result.
     */
    @Override
    public void login(String email, String password, OnAuthenticationCompleteListener listener) {
        //TODO
    }
}