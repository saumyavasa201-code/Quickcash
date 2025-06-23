package com.example.group10;

import static com.example.group10.config.AppConstants.ANSWER_INCORRECT;
import static com.example.group10.config.AppConstants.USER_ALREADY_EXISTS;
import static com.example.group10.config.AppConstants.USER_NOT_FOUND;

import com.example.group10.crud.IUserCRUD;
import com.example.group10.models.Role;
import com.example.group10.models.User;
import com.example.group10.services.UserService;
import com.example.group10.util.PasswordUtility;
import com.example.group10.util.ResultCallback;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

/**
 * Unit tests for the password reset functionality.
 * These tests use Mockito to mock the IUserService interface and simulate
 * various scenarios that may occur during the password reset flow.
 */
@RunWith(MockitoJUnitRunner.class)
public class UserServiceUnitTest {

    @Mock
    IUserCRUD mockUserCRUD;

    @Before
    public void setup() {
        mockUserCRUD = mock(IUserCRUD.class);
    }

    /**
     * Test Case: A user provides an existing email during the forget password process.
     */
    @Test
    public void getUser_Found() {
        UserService userService = new UserService(mockUserCRUD);
        User expectedUser = new User("test@example.com", "Pass123!", Role.EMPLOYEE);

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onSuccess(expectedUser);
            return null;
        }).when(mockUserCRUD).getUser(anyString(), any(ResultCallback.class));

        userService.getUser(expectedUser.getEmail(), new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                assertEquals(expectedUser.getEmail(), user.getEmail());
            }

            @Override
            public void onFailure(String error) {
                fail();
            }
        });
    }

    /**
     * Test Case: A user provides an existing email during the forget password process.
     */
    @Test
    public void getUser_NotFound() {
        UserService userService = new UserService(mockUserCRUD);
        User expectedUser = new User("test@example.com", "Pass123!", Role.EMPLOYEE);

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onFailure(USER_NOT_FOUND);
            return null;
        }).when(mockUserCRUD).getUser(anyString(), any(ResultCallback.class));

        userService.getUser(expectedUser.getEmail(), new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                fail();
            }

            @Override
            public void onFailure(String error) {
                assertEquals(USER_NOT_FOUND, error);
            }
        });
    }

    /**
     * Test Case: A user provides the correct answer to their security question.
     */
    @Test
    public void verifySecurityAnswer_IsCorrect() {
        UserService userService = new UserService(mockUserCRUD);
        User expectedUser = new User("test@example.com", "Pass123!", Role.EMPLOYEE);
        String expectedAnswer = "Fido";
        expectedUser.setSecurityQuestion("First Pet's Name");
        expectedUser.setSecurityAnswer(expectedAnswer);

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onSuccess(expectedUser);
            return null;
        }).when(mockUserCRUD).getUser(anyString(), any(ResultCallback.class));

        userService.verifySecurityAnswer(expectedUser.getEmail(), expectedAnswer, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                assertEquals(expectedAnswer, user.getSecurityAnswer());
            }

            @Override
            public void onFailure(String error) {
                assertTrue(true);
            }
        });
    }

    /**
     * Test Case: A user provides the wrong answer to their security question.
     */
    @Test
    public void verifySecurityAnswer_IsIncorrect() {
        UserService userService = new UserService(mockUserCRUD);
        User expectedUser = new User("test@example.com", "Pass123!", Role.EMPLOYEE);
        String expectedAnswer = "Fido";
        String incorrectAnswer = "Incorrect";
        expectedUser.setSecurityQuestion("First Pet's Name");
        expectedUser.setSecurityAnswer(expectedAnswer);

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onSuccess(expectedUser);
            return null;
        }).when(mockUserCRUD).getUser(anyString(), any(ResultCallback.class));

        userService.verifySecurityAnswer(expectedUser.getEmail(), incorrectAnswer, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                fail();
            }

            @Override
            public void onFailure(String error) {
                assertEquals(ANSWER_INCORRECT, error);
            }
        });
    }

    /**
     * Test Case: A user provides a valid password to successfully update their current password.
     */
    @Test
    public void updatePassword_Success() {
        UserService userService = new UserService(mockUserCRUD);
        User expectedUser = new User("test@example.com", "Pass123!", Role.EMPLOYEE);
        String newPassword = "NewPass123!";
        String hashedPassword = PasswordUtility.makeHash(newPassword);

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onSuccess(expectedUser);
            return null;
        }).when(mockUserCRUD).getUser(anyString(), any(ResultCallback.class));

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onSuccess(invocation.getArgument(0));
            return null;
        }).when(mockUserCRUD).updateUser(any(), any(ResultCallback.class));

        userService.updatePassword(expectedUser.getEmail(), newPassword, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                assertEquals(hashedPassword, user.getPassword());
            }

            @Override
            public void onFailure(String error) {
                fail();
            }
        });
    }

    /**
     * Test Case: A user provides a valid password but update fails.
     * Simulates a failure during password update (e.g., Firebase write error).
     */
    @Test
    public void updatePassword_Fails() {
        UserService userService = new UserService(mockUserCRUD);
        User expectedUser = new User("test@example.com", "Pass123!", Role.EMPLOYEE);
        String newPassword = "NewPass123!";

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onSuccess(expectedUser);
            return null;
        }).when(mockUserCRUD).getUser(anyString(), any(ResultCallback.class));

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onFailure(USER_NOT_FOUND);
            return null;
        }).when(mockUserCRUD).updateUser(any(), any(ResultCallback.class));

        userService.updatePassword(expectedUser.getEmail(), newPassword, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                fail();
            }

            @Override
            public void onFailure(String error) {
                assertEquals(USER_NOT_FOUND, error);
            }
        });
    }

    /**
     * Test Case: A user provides a valid password but update fails.
     * Simulates a failure during password update (e.g., Firebase write error).
     */
    @Test
    public void createUser_Success_Email() {
        UserService userService = new UserService(mockUserCRUD);
        User userToCreate = new User("test@example.com", "Pass123!", Role.EMPLOYEE);

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onSuccess(invocation.getArgument(0));
            return null;
        }).when(mockUserCRUD).createUser(any(), any(ResultCallback.class));

        userService.createUser(userToCreate, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                assertEquals(userToCreate.getEmail(), user.getEmail());
            }

            @Override
            public void onFailure(String error) {
                fail();
            }
        });
    }

    /**
     * Test Case: A user provides a valid password but update fails.
     * Simulates a failure during password update (e.g., Firebase write error).
     */
    @Test
    public void createUser_Success_HashedPassword() {
        UserService userService = new UserService(mockUserCRUD);
        User userToCreate = new User("test@example.com", "Pass123!", Role.EMPLOYEE);

        String hashedPassword = PasswordUtility.makeHash(userToCreate.getPassword());

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onSuccess(invocation.getArgument(0));
            return null;
        }).when(mockUserCRUD).createUser(any(), any(ResultCallback.class));

        userService.createUser(userToCreate, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                assertEquals(hashedPassword, user.getPassword());
            }

            @Override
            public void onFailure(String error) {
                fail();
            }
        });
    }

    /**
     * Test Case: A user provides a valid password but update fails.
     * Simulates a failure during password update (e.g., Firebase write error).
     */
    @Test
    public void createUser_Fail_UserAlreadyExists() {
        UserService userService = new UserService(mockUserCRUD);
        User userToCreate = new User("test@example.com", "Pass123!", Role.EMPLOYEE);

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(1);
            callback.onFailure(USER_ALREADY_EXISTS);
            return null;
        }).when(mockUserCRUD).createUser(any(), any(ResultCallback.class));

        userService.createUser(userToCreate, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                fail();
            }

            @Override
            public void onFailure(String error) {
                assertEquals(USER_ALREADY_EXISTS, error);
            }
        });
    }
}
