package com.example.group10;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

import com.example.group10.auth.ILoginAuth;
import com.example.group10.auth.IUserService;
import com.example.group10.auth.OnAuthenticationCompleteListener;
import com.example.group10.models.Role;
import com.example.group10.models.User;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;

public class UIAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.example.group10";
    private UiDevice device;

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Rule
    public MockitoRule rule = MockitoJUnit.rule();

    @Mock
    private ILoginAuth mockAuthenticator;

    @Mock
    private IUserService mockUserService;

    @Before
    public void setup() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(launcherPackage);
        assert launchIntent != null;
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launchIntent);
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void checkIfLandingPageIsDisplayed() {
        UiObject title = device.findObject(new UiSelector().text("Quick Cash"));
        assertTrue(title.exists());
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        assertTrue(emailBox.exists());
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        assertTrue(passwordBox.exists());
        UiObject forgetPasswordButton = device.findObject(new UiSelector().text("Forgot Password?"));
        assertTrue(forgetPasswordButton.exists());
        UiObject resetPasswordText = device.findObject(new UiSelector().text("Don't have an account?"));
        assertTrue(resetPasswordText.exists());
        UiObject createAccountButton = device.findObject(new UiSelector().text("Create Account"));
        assertTrue(createAccountButton.exists());
    }

    @Test
    public void checkIfMovedFromLoginToEmployeeDashboard() throws UiObjectNotFoundException {
        doAnswer(invocation -> {
            OnAuthenticationCompleteListener listener = invocation.getArgument(2);
            listener.onSuccess(Role.EMPLOYEE);
            return null;
        }).when(mockAuthenticator).login(anyString(), anyString(), any(OnAuthenticationCompleteListener.class));

        // Launch the activity and inject the mock authenticator
        ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class);
        scenario.onActivity(activity -> activity.setAuthenticator(mockAuthenticator));

        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText("test@example.com");
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        passwordBox.setText("Pass123!");
        UiObject loginButton = device.findObject(new UiSelector().text("Login"));
        loginButton.clickAndWaitForNewWindow();
        UiObject dashboardLabel = device.findObject(new UiSelector().textContains("Employee"));
        assertTrue(dashboardLabel.exists());
    }

    @Test
    public void checkIfMovedFromLoginToEmployerDashboard() throws UiObjectNotFoundException {
        doAnswer(invocation -> {
            OnAuthenticationCompleteListener listener = invocation.getArgument(2);
            listener.onSuccess(Role.EMPLOYER);
            return null;
        }).when(mockAuthenticator).login(anyString(), anyString(), any(OnAuthenticationCompleteListener.class));

        // Launch the activity and inject the mock authenticator
        ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class);
        scenario.onActivity(activity -> activity.setAuthenticator(mockAuthenticator));

        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText("test@example.com");
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        passwordBox.setText("Pass123!");
        UiObject loginButton = device.findObject(new UiSelector().text("Login"));
        loginButton.clickAndWaitForNewWindow();
        UiObject dashboardLabel = device.findObject(new UiSelector().textContains("Employer"));
        assertTrue(dashboardLabel.exists());
    }

    @Test
    public void checkIfMovedFromEmployerDashboardToLogin() throws UiObjectNotFoundException {
        ActivityScenario.launch(EmployerDashboardActivity.class);

        UiObject logoutButton = device.findObject(new UiSelector().text("Log Out"));
        logoutButton.clickAndWaitForNewWindow();

        UiObject title = device.findObject(new UiSelector().text("Quick Cash"));
        assertTrue(title.exists());
    }

    @Test
    public void checkIfMovedFromEmployeeDashboardToLogin() throws UiObjectNotFoundException {
        ActivityScenario.launch(EmployeeDashboardActivity.class);

        UiObject logoutButton = device.findObject(new UiSelector().text("Log Out"));
        logoutButton.clickAndWaitForNewWindow();

        UiObject title = device.findObject(new UiSelector().text("Quick Cash"));
        assertTrue(title.exists());
    }

    @Test
    public void checkIfMovedFromLoginToResetPassword() throws UiObjectNotFoundException {
        UiObject resetPasswordButton = device.findObject(new UiSelector().text("Forgot Password?"));
        resetPasswordButton.clickAndWaitForNewWindow();
        UiObject resetPasswordLabel = device.findObject(new UiSelector().textContains("Reset Password"));
        assertTrue(resetPasswordLabel.exists());
    }

    @Test
    public void checkIfMovedFromResetPasswordP1ToResetPasswordP2() throws UiObjectNotFoundException {
        doAnswer(invocation -> {
            IUserService.OnUserFetchedListener listener = invocation.getArgument(1);
            listener.onUserFound(new User("test@example.com", "Pass123!", Role.EMPLOYEE));
            return null;
        }).when(mockUserService).findUserByEmail(anyString(), any(IUserService.OnUserFetchedListener.class));

        ActivityScenario<PasswordReset> scenario = ActivityScenario.launch(PasswordReset.class);
        scenario.onActivity(activity -> activity.userService = mockUserService);

        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText("test@example.com");
        UiObject resetPasswordButton = device.findObject(new UiSelector().text("Next"));
        resetPasswordButton.clickAndWaitForNewWindow();
        UiObject resetPasswordLabel = device.findObject(new UiSelector().textContains("Answer security question"));
        assertTrue(resetPasswordLabel.exists());
    }

    @Test
    public void checkIfMovedFromResetPasswordP3ToLogin() throws UiObjectNotFoundException {
        doAnswer(invocation -> {
            IUserService.OnResultListener listener = invocation.getArgument(2);
            listener.onSuccess(true);
            return null;
        }).when(mockUserService).updatePassword(anyString(), anyString(), any(IUserService.OnResultListener.class));

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), PasswordResetP3.class);
        intent.putExtra("sanitizedEmail", "test@example_com");
        ActivityScenario<PasswordResetP3> scenario = ActivityScenario.launch(intent);
        scenario.onActivity(activity -> activity.userService = mockUserService);

        UiObject newPasswordEditText = device.findObject(new UiSelector().text("New Password"));
        newPasswordEditText.setText("Pass123!");
        UiObject confirmPasswordEditText = device.findObject(new UiSelector().text("Confirm Password"));
        confirmPasswordEditText.setText("Pass123!");
        UiObject resetPasswordButton = device.findObject(new UiSelector().resourceId("com.example.group10:id/resetPasswordButtonPasswordResetP3"));
        resetPasswordButton.clickAndWaitForNewWindow();

        UiObject title = device.findObject(new UiSelector().text("Quick Cash"));
        assertTrue(title.exists());
    }

    @Test
    public void checkIfMovedFromResetPasswordP2ToResetPasswordP3() throws UiObjectNotFoundException {
        doAnswer(invocation -> {
            IUserService.OnVerifySecurityAnswerListener listener = invocation.getArgument(2);
            listener.OnSecurityAnswerCorrect();
            return null;
        }).when(mockUserService).verifySecurityAnswer(anyString(), anyString(), any(IUserService.OnVerifySecurityAnswerListener.class));

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), PasswordResetP2.class);
        intent.putExtra("sanitizedEmail", "test@example_com");
        ActivityScenario<PasswordResetP2> scenario = ActivityScenario.launch(intent);
        scenario.onActivity(activity -> activity.userService = mockUserService);

        UiObject answerBox = device.findObject(new UiSelector().text("Answer"));
        answerBox.setText("Valid answer");
        UiObject resetPasswordButton = device.findObject(new UiSelector().text("Next"));
        resetPasswordButton.clickAndWaitForNewWindow();
        UiObject resetPasswordLabel = device.findObject(new UiSelector().textContains("Enter a new password below"));
        assertTrue(resetPasswordLabel.exists());
    }

    @Test
    public void checkIfMovedFromLoginToCreateAccount() throws UiObjectNotFoundException {
        UiObject createAccountButton = device.findObject(new UiSelector().text("Create Account"));
        createAccountButton.clickAndWaitForNewWindow();
        UiObject createAccountLabel = device.findObject(new UiSelector().textContains("SIGN UP"));
        assertTrue(createAccountLabel.exists());
    }
}
