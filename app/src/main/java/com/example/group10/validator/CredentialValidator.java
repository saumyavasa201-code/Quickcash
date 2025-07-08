package com.example.group10.validator;

import com.example.group10.models.JobCategory;
import com.example.group10.models.Role;

public class CredentialValidator {

    final String AT_LEAST_ONE_NUMBER = ".*[0-9].*";
    final String AT_LEAST_ONE_CAPITAL = ".*[A-Z].*";
    final String AT_LEAST_ONE_SYMBOL = ".*[\\~|\\`|\\!|\\@|\\#|\\$|\\%|\\^|\\&|\\*|\\(|\\)|\\_|\\-|\\+|\\=|\\{|\\[|\\}|\\]|\\||\\\\|\\:|\\;|\\\"|\\'|\\<|\\,|\\>|\\.|\\?|\\/].*";
    final String HAS_ONE_DOT = "\\.";
    final String VALID_NAME = "^[A-Za-zÀ-ÖØ-öø-ÿ' -]{1,50}$";

    /**
     * Checks if an email address string is valid. An email is valid if it has
     * one @ symbol in the string, and one "." (dot) on the right side of the
     * @ symbol.
     * @param emailAddress The email to validate
     * @return True if the email is valid, false if not
     */
    public boolean isValidEmailAddress(String emailAddress) {
        String[] splitEmail = emailAddress.split("@");
        if (splitEmail.length != 2) {
            return false;
        }
        String emailSuffix = splitEmail[1];
        String[] splitSuffix = emailSuffix.split(HAS_ONE_DOT);
        if (splitSuffix.length != 2) {
            return false;
        }
        return true;
    }

    /**
     * Checks if a password string is valid. A password string is valid
     * if it has at least 8 characters, at least one number, at least one
     * capital letter, and at least 1 symbol.
     * @param password The password to validate
     * @return True if the password is valid, false if not
     */
    public boolean isValidPassword(String password) {
        return password.length() >= 8 &&
                password.matches(AT_LEAST_ONE_NUMBER) &&
                password.matches(AT_LEAST_ONE_CAPITAL) &&
                password.matches(AT_LEAST_ONE_SYMBOL);
    }

    /**
     * Checks if a role string is valid. A role is valid if it is either
     * an Employee or an Employer.
     * @param role The role to validate
     * @return True if the role is valid, false if not
     */
    public boolean isValidRole(String role) {
        return (role.equalsIgnoreCase(Role.EMPLOYEE.name()) ||
                role.equalsIgnoreCase(Role.EMPLOYER.name()));
    }

    /**
     * Checks if a name string is valid. A name is valid, if it's not empty
     * or doesn't have invalid special characters (anything other than hyphen
     * or apostrophe is not allowed)
     *
     * @param name The name to validate
     * @return True if the name is valid, false if not
     */
    public boolean isValidName(String name){
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return name.matches(VALID_NAME);
    }
    /**
     * Checks if a security question is valid. A question is valid if it's not empty.
    * @param question The security question to validate
    * @return True if the question is valid, false if not
    */
    public boolean isValidSecurityQuestion(String question) {
        return question != null && !question.trim().isEmpty();
    }

    /**
    * Checks if a security answer is valid. An answer is valid if it's not empty.
    * @param answer The security answer to validate
    * @return True if the answer is valid, false if not
    */
    public boolean isValidSecurityAnswer(String answer) {
        return answer != null && !answer.trim().isEmpty();
    }

    /**
     * Checks if confirm password matches password
     * @param firstCredential The entry for the first field
     * @param secondCredential The entry for the second field
     */
    public static boolean credentialsMatch(String firstCredential, String secondCredential){
        return firstCredential.trim().equals(secondCredential.trim());
    }

    /**
     * Checks if a job title string is valid and it's not empty,
     * @param jobTitle job title
     * @return True if the job title is valid, false if not
     */
    public boolean isValidJobTitle(String jobTitle) {
        return jobTitle != null && !jobTitle.trim().isEmpty();
    }

    /**
     * Checks if a job description string is valid. A job description is valid if it's not empty,
     * @param jobDescription The job description to validate
     * @return True if the job description is valid, false if not
     */
    public boolean isValidJobDescription(String jobDescription) {

        return jobDescription != null && !jobDescription.trim().isEmpty();
    }

    /**
     * Checks if a location string is valid. A location is valid if it's not empty,
     * @param location The location to validate
     * @return True if the location is valid, false if not
     */
    public boolean isValidLocation(String location) {
        return location != null && !location.trim().isEmpty();
    }

    /**
     * Checks if a job category is valid. A job category is valid if it's not null
     * @param jobCategory The job category to validate
     * @return True if the job category is valid, false if not
     */
    public boolean isValidJobCategory(JobCategory jobCategory) {
        return jobCategory != null;
    }

    /**
     * Checks if a wage string is valid. A wage is valid if it's not empty,
     * can be a double, and not negative.
     * @param wage The wage to validate
     * @return True if the wage is valid, false if not
     */
    public boolean isValidWage(String wage) {
        if(wage == null || wage.trim().isEmpty()){
            return false;
        }
        try
        {
            double wageNum = Double.parseDouble(wage.trim());
            return wageNum >= 0;
        }
        catch (NumberFormatException e){
            return false;
        }
    }

    /**
     * Checks if a positions string is valid. A positions value is valid if it's not empty,
     * @param positions The number of positions to validate
     * @return True if the positions value is valid, false if not
     */
    public boolean isValidPositions(String positions) {
        if(positions == null || positions.trim().isEmpty()){
            return false;
        }
        try{
            int positionsVal = Integer.parseInt(positions.trim());
            return positionsVal > 0;
        }
        catch (NumberFormatException e){
            return false;
        }


    }
}
