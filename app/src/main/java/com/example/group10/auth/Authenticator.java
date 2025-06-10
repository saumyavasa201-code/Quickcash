package com.example.group10.auth;

/**
 * Defines the contract for an authentication service.
 * Using an interface allows us to swap out implementations, used for testing.
 */
public interface Authenticator {
    /**
     * Authenticates a user with the given credentials.
     *
     * @param email The user's email.
     * @param password The user's password.
     * @param listener The listener to be notified of the authentication result.
     */
    void login(String email, String password, OnAuthenticationCompleteListener listener);
}
