package com.example.group10.validator;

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
     * @param confirmPassword The entry for confirm password field
     * @param password The entry for password field
     * @return True if both matches else return false
     */
    public boolean confirmPasswordmatchesPassword(String confirmPassword, String password){
        return confirmPassword.trim().equals(password.trim());
    }
}
