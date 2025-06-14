package com.example.group10.auth;

import com.example.group10.models.User;

/**
 * Defines a contract for a service that retrieves user data.
 * This abstraction decouples the authenticator from the concrete data source
 * implementation, making it easier to test.
 */
public interface IUserService {
    /**
     * A listener for when the user data has been fetched.
     */
    interface OnUserFetchedListener {
        void onUserFound(User user);
        void onUserNotFound();
        void onError(String errorMessage);
    }

    /**
     * Finds a user by their email address.
     * @param email The email to search for.
     * @param listener The listener to be notified of the result.
     */
    void findUserByEmail(String email, OnUserFetchedListener listener);

    /**
     * Checks if user specified email exists in database.
     * @param sanitizedEmail The email to search for in database.
     * @param listener The listener to be notified of the result.
     */
    void checkIfEmailExists(String sanitizedEmail, OnResultListener listener);

    interface OnGetSecurityAnswerListener {
        void OnFoundSecurityQuestion(String string);
        void OnSecurityQuestionNull();
        void onFailure(String error);
    }

    /**
     * Ensures that the security question was retrieved correctly.
     * @param sanitizedEmail The email to search for in database.
     * @param listener The listener to be notified of the result.
     */
    void getSecurityQuestion(String sanitizedEmail, OnGetSecurityAnswerListener listener);

    /**
     * Callback interface for reporting the results of operations.
     * onSuccess is called with a string result on success (storing security question).
     * onFailure is called with an error message if the operation fails.
     */
    interface OnVerifySecurityAnswerListener {
        void OnSecurityAnswerCorrect();
        void OnSecurityAnswerIncorrect();
        void onFailure(String error);
    }

    /**
     * Verifies that the security question was answered correctly.
     * @param sanitizedEmail The email to search for in database.
     * @param listener The listener to be notified of the result.
     */
    void verifySecurityAnswer(String sanitizedEmail, String answer, OnVerifySecurityAnswerListener listener);

    /**
     * Updates user password given a new password.
     * @param sanitizedEmail The email to search for in database.
     * @param newPassword The new password to override the current password.
     * @param listener The listener to be notified of the result.
     */
    void updatePassword(String sanitizedEmail, String newPassword, OnResultListener listener);

    /**
     * Callback interface for reporting the results of operations.
     * onSuccess is called with a boolean result if the operation succeeds.
     * onFailure is called with an error message if the operation fails.
     */
    interface OnResultListener {
        void onSuccess(boolean result);

        void onFailure(String error);
    }
}