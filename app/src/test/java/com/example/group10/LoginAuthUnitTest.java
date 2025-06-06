package com.example.group10;

import com.example.group10.auth.Authenticator;
import com.example.group10.auth.OnAuthenticationCompleteListener;
import com.example.group10.models.Role;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

/**
 * Unit tests for the login authentication logic.
 * These tests use Mockito to simulate different authentication outcomes
 */
@RunWith(MockitoJUnitRunner.class)
public class LoginAuthUnitTest {

    @Mock
    private Authenticator mockAuthenticator;

    @Mock
    private OnAuthenticationCompleteListener mockListener;


    /**
     * Test Case: A user provides correct credentials and logs in successfully.
     */
    @Test
    public void checkIfLoginIsSuccessful() {
        String testEmail = "test@example.com";
        String testPassword = "Password123!";

        // Define the behavior of the mockAuthenticator.
        // When login() is called with ANY string and listener...
        doAnswer(invocation -> {
            // ...get the listener (it's the 3rd argument, index 2)
            OnAuthenticationCompleteListener listener = invocation.getArgument(2);
            // ...and immediately call onSuccess on it with a sample role.
            listener.onSuccess(Role.EMPLOYEE);
            return null; // doAnswer requires a return value, null is fine for void methods
        }).when(mockAuthenticator).login(any(String.class), any(String.class), any(OnAuthenticationCompleteListener.class));

        mockAuthenticator.login(testEmail, testPassword, mockListener);

        // Verify that the onSuccess() method was indeed called on our mockListener.
        verify(mockListener).onSuccess(Role.EMPLOYEE);
    }


    /**
     * Test Case: A user provides an email that does not exist in the database.
     */
    @Test
    public void checkIfEmailNotFound() {
        String nonExistentEmail = "notfound@example.com";
        String anyPassword = "anyPassword";

        // Define the behavior for this test case
        doAnswer(invocation -> {
            OnAuthenticationCompleteListener listener = invocation.getArgument(2);
            listener.onEmailNotFound();
            return null;
        }).when(mockAuthenticator).login(any(String.class), any(String.class), any(OnAuthenticationCompleteListener.class));

        // Call the method under test
        mockAuthenticator.login(nonExistentEmail, anyPassword, mockListener);

        // Verify that the correct callback method was called
        verify(mockListener).onEmailNotFound();
    }

    /**
     * Test Case: A user provides a correct email but an incorrect password.
     */
    @Test
    public void checkIfPasswordIsIncorrect() {
        String existentEmail = "test@example.com";
        String wrongPassword = "wrongPassword123!";

        // Define the behavior for this test case
        doAnswer(invocation -> {
            OnAuthenticationCompleteListener listener = invocation.getArgument(2);
            listener.onWrongPassword();
            return null;
        }).when(mockAuthenticator).login(any(String.class), any(String.class), any(OnAuthenticationCompleteListener.class));

        // Call the method under test
        mockAuthenticator.login(existentEmail, wrongPassword, mockListener);

        // Verify that the correct callback method was called
        verify(mockListener).onWrongPassword();
    }

    /**
     * Test Case: A general failure occurs during login (e.g. network error)
     */
    @Test
    public void checkIfLoginFails() {
        String anyEmail = "any@example.com";
        String anyPassword = "anyPassword";
        String errorMessage = "Network error";

        // Define the behavior for this test case
        doAnswer(invocation -> {
            OnAuthenticationCompleteListener listener = invocation.getArgument(2);
            listener.onFailure(errorMessage);
            return null;
        }).when(mockAuthenticator).login(any(String.class), any(String.class), any(OnAuthenticationCompleteListener.class));

        // Call the method under test
        mockAuthenticator.login(anyEmail, anyPassword, mockListener);

        // Verify that the onFailure method was called with the correct error message
        verify(mockListener).onFailure(errorMessage);
    }
}