package com.example.group10;

import static com.example.group10.validator.CredentialValidator.credentialsMatch;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.group10.models.Role;
import com.example.group10.validator.CredentialValidator;
import com.example.group10.models.JobCategory;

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
    public void checkIfPasswordWithNotEnoughCharactersIsNotValid() {
        assertFalse(validator.isValidPassword("Pass12!"));
    }

    @Test
    public void checkIfPasswordWithNoCapitalizedLetterIsNotValid() {
        assertFalse(validator.isValidPassword("pass123!"));
    }

    @Test
    public void checkIfPasswordWithNoSymbolIsNotValid() {
        assertFalse(validator.isValidPassword("Pass1234"));
    }

    @Test
    public void checkIfPasswordWithNoNumberIsNotValid() {
        assertFalse(validator.isValidPassword("Pass!!!!"));
    }

    @Test
    public void checkIfEmployeeRoleIsValid() {
        assertTrue(validator.isValidRole(Role.EMPLOYEE.name()));
    }

    @Test
    public void checkIfEmployerRoleIsValid() {
        assertTrue(validator.isValidRole(Role.EMPLOYER.name()));
    }

    @Test
    public void checkIfRoleIsNotValid() {
        assertFalse(validator.isValidRole("Select your role"));
    }

    //Signup validator tests
    @Test
    public void checkIfNameIsValid(){ assertTrue(validator.isValidName("Saumya"));}

    @Test
    public void checkIfEmptyNameIsNotValid(){assertFalse(validator.isValidName("     "));}

    @Test
    public void checkIfNameWithLeadingCharacterIsNotValid(){assertFalse(validator.isValidName("!Saumya"));}

    @Test
    public void checkIfNameWithInvalidCharacterIsNotValid(){assertFalse(validator.isValidName("Sau!mya"));}

    @Test
    public void checkIfSecurityQuestionIsValid() {
        assertTrue(validator.isValidSecurityQuestion("What city were you born in?"));
    }

    @Test
    public void checkIfEmptySecurityQuestionIsNotValid() {
        assertFalse(validator.isValidSecurityQuestion(""));
    }

    @Test
    public void checkIfSecurityAnswerIsValid() {
        assertTrue(validator.isValidSecurityAnswer("Halifax"));
    }

    @Test
    public void checkIfEmptySecurityAnswerIsNotValid() {
        assertFalse(validator.isValidSecurityAnswer(""));
    }

    @Test
    public void checkIfPasswordAndConfirmPasswordDontMatch(){
        assertFalse(credentialsMatch("Pass@1234","Pass@5678"));
    }

    @Test
    public void checkIfPasswordAndConfirmPasswordMatch(){
        assertTrue(credentialsMatch("Pass@1234","Pass@1234"));
    }

    // job posting validator tests
    @Test
    public void checkIfJobTitleIsValid() {
        assertTrue(validator.isValidJobTitle("Software Developer"));
    }

    @Test
    public void checkIfEmptyJobTitleIsNotValid() {
        assertFalse(validator.isValidJobTitle(""));
    }

    @Test
    public void checkIfJobDescriptionIsValid() {
        assertTrue(validator.isValidJobDescription("This is a job description"));
    }

    @Test
    public void checkIfEmptyJobDescriptionIsNotValid() {
        assertFalse(validator.isValidJobDescription(""));
    }

    @Test
    public void checkIfLocationIsValid() {
        assertTrue(validator.isValidLocation("Halifax, NS"));
    }

    @Test
    public void checkIfEmptyLocationIsNotValid() {
        assertFalse(validator.isValidLocation(""));
    }

    @Test
    public void checkIfJobCategoryIsValid() {
        assertTrue(validator.isValidJobCategory(JobCategory.Technology));
    }

    @Test
    public void checkIfWageIsValid() {
        assertTrue(validator.isValidWage("20.00"));
    }

    @Test
    public void checkIfWageIsNotValid() {
        assertFalse(validator.isValidWage("invalid wage"));
    }

    @Test
    public void checkIfPositionsIsValid() {
        assertTrue(validator.isValidPositions("3"));
    }

    @Test
    public void checkIfPositionsIsNotValid() {
        assertFalse(validator.isValidPositions("invalid position"));
    }
}