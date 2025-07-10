package com.example.group10.UIAutomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.group10.ui.MainActivity;
import com.example.group10.ui.PasswordResetP2Activity;
import com.example.group10.models.Role;
import com.example.group10.models.User;
import com.example.group10.services.IUserService;
import com.example.group10.util.PasswordUtility;
import com.example.group10.util.ResultCallback;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;

public class PasswordResetP2UIAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.example.group10";
    private UiDevice device;

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Rule
    public MockitoRule rule = MockitoJUnit.rule();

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

        doAnswer(invocation -> {
            ResultCallback<User> callback = invocation.getArgument(2);
            callback.onSuccess(new User("John",
                    "Smith",
                    "test_example.com",
                    PasswordUtility.makeHash("Pass123!"),
                    "Pet's first name",
                    "Fido",
                    Role.EMPLOYEE));
            return null;
        }).when(mockUserService).verifySecurityAnswer(anyString(), anyString(), any(ResultCallback.class));

        Intent intent = new Intent(context, PasswordResetP2Activity.class);
        intent.putExtra("emailAddress", "test@example.com");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        ActivityScenario<PasswordResetP2Activity> scenario = ActivityScenario.launch(intent);
        scenario.onActivity(activity -> activity.setUserService(mockUserService));

        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void checkIfLandingPageIsDisplayed() {
        UiObject resetPasswordLabel = device.findObject(new UiSelector().textContains("Answer security question"));
        assertTrue(resetPasswordLabel.exists());
    }

    @Test
    public void checkIfMovedFromResetPasswordP2ToResetPasswordP3() throws UiObjectNotFoundException {
        UiObject answerBox = device.findObject(new UiSelector().text("Answer"));
        answerBox.setText("Fido");
        UiObject resetPasswordButton = device.findObject(new UiSelector().text("Next"));
        resetPasswordButton.clickAndWaitForNewWindow();
        UiObject resetPasswordLabel = device.findObject(new UiSelector().textContains("Enter a new password below"));
        assertTrue(resetPasswordLabel.exists());
    }
}
