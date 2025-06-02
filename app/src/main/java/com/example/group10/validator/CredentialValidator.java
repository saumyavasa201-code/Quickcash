package com.example.group10.validator;

public class CredentialValidator {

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

    public boolean isValidPassword(String password) {
        if(password.length() < 8){
            return false;
        }
        if(!password.matches("(?=.*[0-9].*)(?=.*[A-Z].*).*[\\~|\\`|\\!|\\@|\\#|\\$|\\%|\\^|\\&|\\*|\\(|\\)|\\_|\\-|\\+|\\=|\\{|\\[|\\}|\\]|\\||\\\\|\\:|\\;|\\\"|\\'|\\<|\\,|\\>|\\.|\\?|\\/].*")){
            return false;
        }
        return true;
    }

    public boolean isValidRole(String role) {
        return (role.equals("Employee") || role.equals("Employer"));
    }
}
