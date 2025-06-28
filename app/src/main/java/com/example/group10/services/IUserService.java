package com.example.group10.services;

import com.example.group10.models.User;
import com.example.group10.util.ResultCallback;

/**
 * Defines a contract for a service that retrieves user data.
 * This abstraction decouples the authenticator from the concrete data source
 * implementation, making it easier to test.
 */
public interface IUserService {

    /**
     * Finds a user by their email address and returns them.
     * @param email The email to search for.
     * @param callback The listener to be notified of the result.
     */
    void getUser(String email, ResultCallback<User> callback);

    /**
     * Verifies that the security question was answered correctly.
     * @param email The email to search for in database.
     * @param callback The listener to be notified of the result.
     */
    void verifySecurityAnswer(String email, String answer, ResultCallback<User> callback);

    /**
     * Updates user password given a new password.
     * @param email The email to search for in database.
     * @param newPassword The new password to override the current password.
     * @param callback The listener to be notified of the result.
     */
    void updatePassword(String email, String newPassword, ResultCallback<User> callback);

    /**
     * Creates a new user in the database
     * @param newUser the new user we are creating
     * @param callback The listener to be notified of the result.
     */
    void createUser(User newUser, ResultCallback<User> callback);
}