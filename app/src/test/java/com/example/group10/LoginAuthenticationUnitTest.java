package com.example.group10;

import static com.example.group10.config.AppConstants.PASSWORD_INCORRECT;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import com.example.group10.auth.LoginAuthenticator;
import com.example.group10.models.Role;
import com.example.group10.models.User;
import com.example.group10.services.IUserService;
import com.example.group10.util.PasswordUtility;
import com.example.group10.util.ResultCallback;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;

public class LoginAuthenticationUnitTest {

    @Mock
    IUserService mockUserService;

    @Before
    public void setup() {
        mockUserService = mock(IUserService.class);
    }

    /**
     * Test Case: A user provides an existing email during the forget password process.
     */
    @Test
    public void login_CorrectPassword() {
        LoginAuthenticator loginAuthenticator = new LoginAuthenticator(mockUserService);
        String password = "Pass123!";
        User expectedUser = new User("test@example.com", PasswordUtility.makeHash(password), Role.EMPLOYEE);

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onSuccess(expectedUser);
            return null;
        }).when(mockUserService).getUser(anyString(), any(ResultCallback.class));

        loginAuthenticator.login(expectedUser.getEmail(), password, new ResultCallback<Role>() {
            @Override
            public void onSuccess(Role role) {
                assertEquals(expectedUser.getRole(), role);
            }

            @Override
            public void onFailure(String error) {
                fail();
            }
        });
    }

    @Test
    public void login_IncorrectPassword() {
        LoginAuthenticator loginAuthenticator = new LoginAuthenticator(mockUserService);
        String password = "IncorrectPassword123!";
        User expectedUser = new User("test@example.com", PasswordUtility.makeHash("Pass123!"), Role.EMPLOYEE);

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onSuccess(expectedUser);
            return null;
        }).when(mockUserService).getUser(anyString(), any(ResultCallback.class));

        loginAuthenticator.login(expectedUser.getEmail(), password, new ResultCallback<Role>() {
            @Override
            public void onSuccess(Role role) {
                fail();
            }

            @Override
            public void onFailure(String error) {
                assertEquals(PASSWORD_INCORRECT, error);
            }
        });
    }
}
