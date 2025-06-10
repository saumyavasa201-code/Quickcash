package com.example.group10.auth;

import com.example.group10.models.User;

/**
 * Defines a contract for a service that retrieves user data from a database.
 * This abstraction allows us to decouple the authenticator from the concrete
 * Firebase implementation, making it easier to test.
 */
public interface DatabaseService {
    /**
     * A listener for when the user data has been fetched.
     */
    interface OnUserFetchedListener {
        void onUserFound(User user);
        void onUserNotFound();
        void onError(String errorMessage);
    }

    /**
     * Finds a user by their email address in the database.
     * @param email The email to search for.
     * @param listener The listener to be notified of the result.
     */
    void findUserByEmail(String email, OnUserFetchedListener listener);
}