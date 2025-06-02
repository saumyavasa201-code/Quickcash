package com.example.group10;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.group10.validator.CredentialValidator;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class ValidatorUnitTest {
    CredentialValidator validator;

    @Before
    public void setup() {
        validator = new CredentialValidator();
    }

    @Test
    public void checkIfEmailIsValid() {
        assertTrue(validator.isValidEmailAddress("test@example.com"));
    }

    @Test
    public void checkIfEmailIsNotValid() {
        assertFalse(validator.isValidEmailAddress("testexample.com"));
    }

    @Test
    public void checkIfPasswordIsValid() {
        assertTrue(validator.isValidPassword("Pass123!"));
    }

    @Test
    public void checkIfPasswordIsNotValid() {
        //Not enough characters
        assertFalse(validator.isValidPassword("Pass12!"));
        //No capitalized character
        assertFalse(validator.isValidPassword("pass123!"));
        //No symbol
        assertFalse(validator.isValidPassword("Pass1234"));
        //No number
        assertFalse(validator.isValidPassword("Pass!!!!"));
    }

    @Test
    public void checkIfRoleIsValid() {
        assertTrue(validator.isValidRole("Employer"));
        assertTrue(validator.isValidRole("Employee"));
    }

    @Test
    public void checkIfRoleIsNotValid() {
        assertFalse(validator.isValidRole("Select your role"));
    }
}
