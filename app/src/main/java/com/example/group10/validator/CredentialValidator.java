package com.example.group10.validator;

public class CredentialValidator {

    /**
     * Checks if an email address string is valid. An email is valid if it has
     * one @ symbol in the string, and one "." (dot) on the right side of the
     * @ symbol.
     * @param emailAddress The email to validate
     * @return True if the email is valid, false if not
     */
    public boolean isValidEmailAddress(String emailAddress) {
        String[] splitEmail = emailAddress.split("@");
        if(splitEmail.length != 2){
            return false;
        }
        String emailSuffix = splitEmail[1];
        String[] splitSuffix = emailSuffix.split("\\.");
        if(splitSuffix.length != 2){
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
        if(password.length() < 8){
            return false;
        }
        if(!password.matches("(?=.*[0-9].*)(?=.*[A-Z].*).*[\\~|\\`|\\!|\\@|\\#|\\$|\\%|\\^|\\&|\\*|\\(|\\)|\\_|\\-|\\+|\\=|\\{|\\[|\\}|\\]|\\||\\\\|\\:|\\;|\\\"|\\'|\\<|\\,|\\>|\\.|\\?|\\/].*")){
            return false;
        }
        return true;
    }

    /**
     * Checks if a role string is valid. A role is valid if it is either
     * an Employee or an Employer.
     * @param role The role to validate
     * @return True if the role is valid, false if not
     */
    public boolean isValidRole(String role) {
        return (role.equals("Employee") || role.equals("Employer"));
    }
}
