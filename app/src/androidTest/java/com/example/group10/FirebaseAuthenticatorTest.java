package com.example.group10;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;

import com.example.group10.models.Role;
import com.example.group10.models.User;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import com.example.group10.auth.Authenticator;
import com.example.group10.auth.DatabaseService;
import com.example.group10.auth.FirebaseService;
import com.example.group10.auth.FirebaseAuthenticator;
import com.example.group10.auth.OnAuthenticationCompleteListener;
import com.example.group10.models.Role;

@RunWith(MockitoJUnitRunner.class)
public class FirebaseAuthenticatorTest {

    @Mock
    private DatabaseService mockDatabaseService;
    @Mock
    private OnAuthenticationCompleteListener mockListener;

    @Captor
    private ArgumentCaptor<DatabaseService.OnUserFetchedListener> listenerCaptor;

    private FirebaseAuthenticator authenticator;
    private User testUser;

    @Before
    public void setUp() {
        // Inject the mocked service into the authenticator
        authenticator = new FirebaseAuthenticator(mockDatabaseService);
        testUser = new User("test@example.com", "correctPassword123!", Role.EMPLOYEE);
    }

    @Test
    public void login_withCorrectCredentials_shouldCallOnSuccess() {
        // Call the login method
        authenticator.login("test@example.com", "correctPassword123!", mockListener);

        // Verify that findUserByEmail was called and capture its listener
        verify(mockDatabaseService).findUserByEmail(anyString(), listenerCaptor.capture());

        // Simulate the database finding the user successfully
        listenerCaptor.getValue().onUserFound(testUser);

        // Verify that the authenticator's listener was called with success
        verify(mockListener).onSuccess(Role.EMPLOYEE);
    }

    @Test
    public void login_withIncorrectPassword_shouldCallOnWrongPassword() {
        authenticator.login("test@example.com", "wrongPassword", mockListener);
        verify(mockDatabaseService).findUserByEmail(anyString(), listenerCaptor.capture());

        // Simulate the database finding the user
        listenerCaptor.getValue().onUserFound(testUser);

        // Verify that the listener was called with onWrongPassword
        verify(mockListener).onWrongPassword();
    }

    @Test
    public void login_withNonExistentEmail_shouldCallOnEmailNotFound() {
        authenticator.login("unknown@example.com", "anyPassword", mockListener);
        verify(mockDatabaseService).findUserByEmail(anyString(), listenerCaptor.capture());

        // Simulate the database not finding the user
        listenerCaptor.getValue().onUserNotFound();

        verify(mockListener).onEmailNotFound();
    }

    @Test
    public void login_withDatabaseError_shouldCallOnFailure() {
        String errorMessage = "Database query failed";
        authenticator.login("test@example.com", "anyPassword", mockListener);
        verify(mockDatabaseService).findUserByEmail(anyString(), listenerCaptor.capture());

        // Simulate a database error
        listenerCaptor.getValue().onError(errorMessage);

        verify(mockListener).onFailure(errorMessage);
    }
}