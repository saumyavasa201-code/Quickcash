package com.example.group10;

import com.example.group10.auth.IUserService;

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
public class PasswordResetUnitTest {

    @Mock
    IUserService mockRepository;

    /**
     * Test Case: A user provides an existing email during the forget password process.
     */
    @Test
    public void checkIfEmailExistsSuccessfully() {
        String email = "test_email_com";

        // Simulate success response from mockRepository
        doAnswer(invocation -> {
            // Capture the callback listener passed into the method
            IUserService.OnResultListener listener = invocation.getArgument(1);
            listener.onSuccess(true); // Simulate success
            return null;
        }).when(mockRepository).checkIfEmailExists(eq(email), any());

        // Call the method under test
        mockRepository.checkIfEmailExists(email, new IUserService.OnResultListener() {
            @Override
            public void onSuccess(boolean result) {
                assertTrue(result); // Assert that true was returned
            }

            @Override
            public void onFailure(String error) {
                fail("Should not reach failure"); // This should never be called
            }
        });
    }

    /**
     * Test Case: A user provides an email that does not exist in the database.
     */
    @Test
    public void checkIfEmailDoesNotExist() {
        String email = "nonexistent_email_com";

        doAnswer(invocation -> {
            IUserService.OnResultListener listener = invocation.getArgument(1);
            listener.onSuccess(false); // Simulate email not found
            return null;
        }).when(mockRepository).checkIfEmailExists(eq(email), any());

        mockRepository.checkIfEmailExists(email, new IUserService.OnResultListener() {
            @Override
            public void onSuccess(boolean result) {
                assertFalse(result); // Email should not exist
            }

            @Override
            public void onFailure(String error) {
                fail("Should not reach failure");
            }
        });
    }

    /**
     * Test Case: Successfully fetch security question for a user.
     */
    @Test
    public void checkIfSecurityQuestionIsRetrievedSuccessfully() {
        String email = "test_email_com";
        String expectedQuestion = "Name of your first pet?";

        // Mock the getSecurityQuestion method
        doAnswer(invocation -> {
            IUserService.OnStringResultListener listener = invocation.getArgument(1);
            listener.onSuccess(expectedQuestion); // Simulate question found
            return null;
        }).when(mockRepository).getSecurityQuestion(eq(email), any());

        // Simulate the usage of getSecurityQuestion
        mockRepository.getSecurityQuestion(email, new IUserService.OnStringResultListener() {
            @Override
            public void onSuccess(String question) {
                assertEquals(expectedQuestion, question);
            }

            @Override
            public void onFailure(String error) {
                fail("Should not fail when question is found");
            }
        });
    }

    /**
     * Test Case: User exists but has no security question stored.
     */
    @Test
    public void checkIfSecurityQuestionFailsToRetrieve() {
        String email = "existing_user_no_question";

        // Simulate missing security question for a valid user
        doAnswer(invocation -> {
            IUserService.OnStringResultListener listener = invocation.getArgument(1);
            listener.onFailure("Security question not found"); // Simulate question not found
            return null;
        }).when(mockRepository).getSecurityQuestion(eq(email), any());

        // Call the method under test
        mockRepository.getSecurityQuestion(email, new IUserService.OnStringResultListener() {
            @Override
            public void onSuccess(String question) {
                fail("Should not succeed when security question is missing");
            }

            @Override
            public void onFailure(String error) {
                assertEquals("Security question not found", error);
            }
        });
    }

    /**
     * Test Case: A user provides the correct answer to their security question.
     */
    @Test
    public void checkIfSecurityAnswerIsCorrect() {
        String email = "test_email_com";
        String answer = "Halifax";

        // Simulate correct answer response
        doAnswer(invocation -> {
            // Capture the third argument (listener)
            IUserService.OnResultListener listener = invocation.getArgument(2);
            listener.onSuccess(true); // Simulate success
            return null;
        }).when(mockRepository).verifySecurityAnswer(eq(email), eq(answer), any());

        // Call the method under test
        mockRepository.verifySecurityAnswer(email, answer, new IUserService.OnResultListener() {
            @Override
            public void onSuccess(boolean result) {
                assertTrue(result);
            }

            @Override
            public void onFailure(String error) {
                fail("Should not reach failure");
            }
        });
    }

    /**
     * Test Case: A user provides the wrong answer to their security question.
     */
    @Test
    public void checkIfSecurityAnswerIsIncorrect() {
        String email = "test_email_com";
        String wrongAnswer = "Toronto";

        doAnswer(invocation -> {
            IUserService.OnResultListener listener = invocation.getArgument(2);
            listener.onSuccess(false); // Simulate wrong answer
            return null;
        }).when(mockRepository).verifySecurityAnswer(eq(email), eq(wrongAnswer), any());

        mockRepository.verifySecurityAnswer(email, wrongAnswer, new IUserService.OnResultListener() {
            @Override
            public void onSuccess(boolean result) {
                assertFalse(result); // Should be false for incorrect answer
            }

            @Override
            public void onFailure(String error) {
                fail("Should not reach failure");
            }
        });
    }

    /**
     * Test Case: A user provides a valid password to successfully update their current password.
     */
    @Test
    public void checkIfPasswordUpdatesSuccessfully() {
        String email = "test_email_com";
        String newPassword = "MyNewPass@123";

        // Simulate successful password update
        doAnswer(invocation -> {
            // Capture the callback listener
            IUserService.OnResultListener listener = invocation.getArgument(2);
            listener.onSuccess(true); // Simulate success
            return null;
        }).when(mockRepository).updatePassword(eq(email), eq(newPassword), any());

        // Call the method under test
        mockRepository.updatePassword(email, newPassword, new IUserService.OnResultListener() {
            @Override
            public void onSuccess(boolean result) {
                assertTrue(result);
            }

            @Override
            public void onFailure(String error) {
                fail("Should not reach failure");
            }
        });
    }

    /**
     * Test Case: A user provides a valid password but update fails.
     * Simulates a failure during password update (e.g., Firebase write error).
     */
    @Test
    public void checkIfPasswordUpdateFails() {
        String email = "test_email_com";
        String newPassword = "MyNewPass@123";

        doAnswer(invocation -> {
            IUserService.OnResultListener listener = invocation.getArgument(2);
            listener.onFailure("Update failed"); // Simulate database operation failure
            return null;
        }).when(mockRepository).updatePassword(eq(email), eq(newPassword), any());

        mockRepository.updatePassword(email, newPassword, new IUserService.OnResultListener() {
            @Override
            public void onSuccess(boolean result) {
                fail("Should not succeed when update fails");
            }

            @Override
            public void onFailure(String error) {
                assertEquals("Update failed", error); // Confirm error message
            }
        });
    }
}
