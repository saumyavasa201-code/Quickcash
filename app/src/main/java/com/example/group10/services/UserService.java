package com.example.group10.services;

import static com.example.group10.config.AppConstants.ANSWER_INCORRECT;

import com.example.group10.crud.ApplicationCRUD;
import com.example.group10.crud.IUserCRUD;
import com.example.group10.crud.UserCRUD;
import com.example.group10.models.User;
import com.example.group10.util.PasswordUtility;
import com.example.group10.util.ResultCallback;


public class UserService implements IUserService {

    private final IUserCRUD userCRUD;

    private static UserService instance;

    /**
     * Constructs a new UserService.
     *
     * @param userCRUD The CRUD interface used for accessing user data.
     */
    public UserService(IUserCRUD userCRUD) {
        this.userCRUD = userCRUD;
    }

    public static UserService getInstance() {
        if (instance == null) {
            instance = new UserService(UserCRUD.getInstance());
        }
        return instance;
    }

    /**
     * Retrieves a user by their email address.
     *
     * @param email    The email address of the user.
     * @param callback A callback that returns the user object or an error message.
     */
    @Override
    public void getUser(String email, ResultCallback<User> callback) {
        userCRUD.getUser(email, callback);
    }


    /**
     * Verifies a user's answer to their security question.
     *
     * @param email    The email address of the user.
     * @param answer   The security answer provided by the user.
     * @param callback A callback that returns the user if the answer is correct,
     *                 or an error message if it is incorrect or if the user lookup fails.
     */
    @Override
    public void verifySecurityAnswer(String email, String answer, ResultCallback<User> callback) {
        userCRUD.getUser(email, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                boolean answersMatch = answer.equals(user.getSecurityAnswer());
                if(answersMatch){
                    callback.onSuccess(user);
                } else{
                    callback.onFailure(ANSWER_INCORRECT);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                callback.onFailure(errorMessage);
            }
        });
    }

    /**
     * Updates the password for the user associated with the given email address.
     *
     * @param email       The email address of the user.
     * @param newPassword The new password to be set. This will be hashed before storage.
     * @param callback    A callback that returns the updated user or an error message.
     */
    @Override
    public void updatePassword(String email, String newPassword, ResultCallback<User> callback) {
        userCRUD.getUser(email, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                user.setPassword(PasswordUtility.makeHash(newPassword));
                userCRUD.updateUser(user, callback);
            }

            @Override
            public void onFailure(String errorMessage) {
                callback.onFailure(errorMessage);
            }
        });
    }

    /**
     * Creates a new user. The email will be sanitized and the password will be hashed
     * before the user is saved to the database.
     *
     * @param newUser  The user object to be created.
     * @param callback A callback that returns the created user or an error message.
     */
    @Override
    public void createUser(User newUser, ResultCallback<User> callback) {
        newUser.setPassword(PasswordUtility.makeHash(newUser.getPassword()));
        userCRUD.createUser(newUser, callback);
    }
}