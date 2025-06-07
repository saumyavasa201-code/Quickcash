package com.example.group10;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;
import android.content.Context;
import android.content.Intent;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

public class UIAutomatorTest {

    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "ca.dal.cs.csci3130.a2";
    private UiDevice device;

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
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        assertTrue(emailBox.exists());
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        assertTrue(passwordBox.exists());
        UiObject roleSpinner = device.findObject(new UiSelector().text("Select your role"));
        assertTrue(roleSpinner.exists());
        UiObject loginButton = device.findObject(new UiSelector().text("Login"));
        assertTrue(loginButton.exists());
        UiObject forgotPasswordButton = device.findObject(new UiSelector().text("Forgot Password?"));
        assertTrue(forgotPasswordButton.exists());
        UiObject CreateNewAccountButton = device.findObject(new UiSelector().text("Create Account"));
        assertTrue(CreateNewAccountButton.exists());
    }

    @Test
    public void checkIfMoved2ResetP1() throws UiObjectNotFoundException {
        UiObject forgotPasswordButton = device.findObject(new UiSelector().text("Forgot Password?"));
        assertTrue(forgotPasswordButton.exists());
        forgotPasswordButton.clickAndWaitForNewWindow();
        UiObject resetP1EmailLabel = device.findObject(new UiSelector().textContains("Enter your email"));
        assertTrue(resetP1EmailLabel.exists());
    }

    @Test
    public void checkIfMoved2ResetP2() throws UiObjectNotFoundException {
        UiObject forgotPasswordButton = device.findObject(new UiSelector().text("Forgot Password?"));
        assertTrue(forgotPasswordButton.exists());
        forgotPasswordButton.clickAndWaitForNewWindow();
        UiObject resetP1EmailLabel = device.findObject(new UiSelector().textContains("Enter your email"));
        assertTrue(resetP1EmailLabel.exists());
        resetP1EmailLabel.setText("abc.123@dal.ca");
        UiObject resetP1NextButton = device.findObject(new UiSelector().text("Next"));
        assertTrue(resetP1NextButton.exists());
        resetP1NextButton.clickAndWaitForNewWindow();
        UiObject resetP2QuestionLabel = device.findObject(new UiSelector().textContains("Answer your security question"));
        assertTrue(resetP2QuestionLabel.exists());
    }
}
