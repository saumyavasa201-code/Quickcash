package com.example.group10.auth;

import static com.example.group10.config.AppConstants.PASSWORD_INCORRECT;
import static com.example.group10.validator.CredentialValidator.credentialsMatch;

import com.example.group10.models.Role;
import com.example.group10.models.User;
import com.example.group10.services.IUserService;
import com.example.group10.util.PasswordUtility;
import com.example.group10.util.ResultCallback;

public class LoginAuthenticator implements ILoginAuthenticator {
    IUserService userService;

    /**
     * Constructs a new LoginAuthenticator.
     *
     * @param userService The service used to fetch user data.
     */
    public LoginAuthenticator(IUserService userService){
        this.userService = userService;
    }

    /**
     * Attempts to log in a user by validating their credentials.
     * The provided password is hashed and compared to the stored hashed password.
     * If the credentials match, the user's role is returned.
     *
     * @param email    The email of the user attempting to log in.
     * @param password The plaintext password entered by the user.
     * @param callback A callback that returns the user's role on success,
     *                 or an error message on failure.
     */
    @Override
    public void login(String email, String password, ResultCallback<Role> callback){
        String hashedPassword = PasswordUtility.makeHash(password);
        userService.getUser(email, new ResultCallback<User>(){
            @Override
            public void onSuccess(User user) {
                if(credentialsMatch(user.getPassword(), hashedPassword)){
                    callback.onSuccess(user.getRole());
                }
                else {
                    callback.onFailure(PASSWORD_INCORRECT);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                callback.onFailure(errorMessage);
            }
        });
    }
}
