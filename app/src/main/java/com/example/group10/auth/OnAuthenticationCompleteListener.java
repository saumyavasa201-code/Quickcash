package com.example.group10.auth;

import com.example.group10.models.Role;

/**
 * A listener interface for receiving the result of an authentication attempt.
 * This callback approach is used to handle asynchronous operations like
 * network requests to a database.
 */
public interface OnAuthenticationCompleteListener {
    /**
     * Called when authentication is successful.
     * @param role The role of the authenticated user.
     */
    void onSuccess(Role role);

    /**
     * Called when the provided email does not exist in the database.
     */
    void onEmailNotFound();

    /**
     * Called when the email exists, but the provided password is incorrect.
     */
    void onWrongPassword();

    /**
     * Called for any other general failure during the authentication process.
     * @param errorMessage A message describing the error.
     */
    void onFailure(String errorMessage);
}
