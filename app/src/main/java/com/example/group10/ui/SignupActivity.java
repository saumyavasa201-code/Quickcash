package com.example.group10.ui;

import static com.example.group10.config.AppConstants.CONFIRM_PASSWORD_EMPTY;
import static com.example.group10.config.AppConstants.CONFIRM_PASSWORD_MISMATCH;
import static com.example.group10.config.AppConstants.EMAIL_ADDRESS_EMPTY;
import static com.example.group10.config.AppConstants.EMAIL_ADDRESS_INVALID;
import static com.example.group10.config.AppConstants.FIRST_NAME_EMPTY;
import static com.example.group10.config.AppConstants.FIRST_NAME_INVALID;
import static com.example.group10.config.AppConstants.LAST_NAME_EMPTY;
import static com.example.group10.config.AppConstants.LAST_NAME_INVALID;
import static com.example.group10.config.AppConstants.PASSWORD_EMPTY;
import static com.example.group10.config.AppConstants.PASSWORD_INVALID;
import static com.example.group10.config.AppConstants.ROLE_NOT_SELECTED;
import static com.example.group10.config.AppConstants.SECURITY_ANSWER_EMPTY;
import static com.example.group10.config.AppConstants.SECURITY_QUESTION_EMPTY;
import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;
import static com.example.group10.validator.CredentialValidator.credentialsMatch;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group10.R;
import com.example.group10.crud.UserCRUD;
import com.example.group10.models.User;
import com.example.group10.services.UserService;
import com.example.group10.models.Role;
import com.example.group10.util.ResultCallback;
import com.example.group10.validator.CredentialValidator;

public class SignupActivity extends AppCompatActivity {

    CredentialValidator credentialValidator=new CredentialValidator();
    UserService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        firebaseService=new UserService(new UserCRUD());
        this.loadRoleSpinner();
        this.setupSignupButton();
    }

    /**
     * Load role spinner from rolesList array in values
     */
    public void loadRoleSpinner(){
        Spinner roleSpinner=(Spinner) findViewById(R.id.roleSpinner);
        //Create ArrayAdapter using string array and default spinner layout
        ArrayAdapter<CharSequence> roleAdapter=ArrayAdapter.createFromResource(this,R.array.rolesList, android.R.layout.simple_spinner_item);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(roleAdapter);
    }

    /**
     * @return Email address input as a trimmed string.
     */
    protected String getEmailAddress() {
        EditText emailBox = findViewById(R.id.emailEditField);
        return emailBox.getText().toString().trim();
    }

    /**
     * @return Password input as a trimmed string.
     */
    protected String getPassword() {
        EditText passwordBox = findViewById(R.id.passwordEditField);
        return passwordBox.getText().toString().trim();
    }

    /**
     * @return Confirm password input as a trimmed string.
     */
    protected String getConfirmPassword() {
        EditText confirmPasswordBox = findViewById(R.id.confirmpasswordEditField);
        return confirmPasswordBox.getText().toString().trim();
    }

    /**
     * @return Selected role from the role spinner as a trimmed string.
     */
    protected String getRole() {
        Spinner roleSpinner = findViewById(R.id.roleSpinner);
        return roleSpinner.getSelectedItem().toString().trim();
    }

    /**
     * @return First name input as a trimmed string.
     */
    protected String getFirstName(){
        EditText firstName = findViewById(R.id.firstnameEditField);
        return firstName.getText().toString().trim();
    }

    /**
     * @return Last name input as a trimmed string.
     */
    protected String getLastName(){
        EditText lastName = findViewById(R.id.lastnameEditField);
        return lastName.getText().toString().trim();
    }

    /**
     * @return Security question input as a trimmed string.
     */
    protected String getSecurityQuestion(){
        EditText securityQuestion = findViewById(R.id.securityQuestionEditField);
        return securityQuestion.getText().toString().trim();
    }

    /**
     * @return Security answer input as a trimmed string.
     */
    protected String getSecurityAnswer(){
        EditText securityAnswer= findViewById(R.id.securityAnswerEditField);
        return securityAnswer.getText().toString().trim();
    }

    /**
     * Sets a message on the status label TextView.
     * @param message Status message to be displayed.
     */
    protected void setStatusMessage(String message) {
        TextView statusLabel = findViewById(R.id.statusLabel);
        statusLabel.setText(message.trim());
    }

    /**
     * Navigates the user to the DashboardActivity upon successful login.
     * @param role The role of the logged-in user, passed to the dashboard.
     */
    private void navigateToDashboard(Role role) {
        Class<?> dashboardClass;
        if(role == Role.EMPLOYEE){
            dashboardClass = EmployeeDashboardActivity.class;
        }
        else if(role == Role.EMPLOYER) {
            dashboardClass = ReviewApplicationsActivity.class;
        }
        else{
            return;
        }
        Intent intent = new Intent(SignupActivity.this, dashboardClass);
        intent.putExtra(USER_EMAIL_KEY, getEmailAddress());
        startActivity(intent);
        finish();
    }

    /**
     * Validates first name and last name fields.
     *
     * @param firstName User's first name.
     * @param lastName  User's last name.
     * @return Error message string, empty if no error.
     */
    private String validateName(String firstName, String lastName){
        if(firstName.isEmpty()){
            return FIRST_NAME_EMPTY;
        } else if(lastName.isEmpty()){
            return LAST_NAME_EMPTY;
        } else if(!credentialValidator.isValidName(firstName)){
            return FIRST_NAME_INVALID;
        } else if(!credentialValidator.isValidName(lastName)){
            return LAST_NAME_INVALID;
        }
        return "";
    }

    /**
     * Validates the email address field.
     *
     * @param emailAddress User's email address.
     * @return Error message string, empty if no error.
     */
    private String validateEmail(String emailAddress){
        if(emailAddress.isEmpty()){
            return EMAIL_ADDRESS_EMPTY;
        } else if (!credentialValidator.isValidEmailAddress(emailAddress)) {
            return EMAIL_ADDRESS_INVALID;
        }
        return "";
    }

    /**
     * Validates the password field.
     *
     * @param password User's password.
     * @return Error message string, empty if no error.
     */
    private String validatePassword(String password){
        if(password.isEmpty()){
            return PASSWORD_EMPTY;
        } else if(!credentialValidator.isValidPassword(password)){
            return PASSWORD_INVALID;
        }
        return "";
    }

    /**
     * Validates the selected role.
     *
     * @param role User-selected role.
     * @return Error message string, empty if no error.
     */
    private String validateRole(String role){
        if(!credentialValidator.isValidRole(role)){
            return ROLE_NOT_SELECTED;
        }
        return "";
    }

    /**
     * Validates confirm password against original password.
     *
     * @param confirmPassword User's confirm password.
     * @param password        User's original password.
     * @return Error message string, empty if no error.
     */
    private String validateConfirmPassword(String confirmPassword, String password){
        if(confirmPassword.isEmpty()){
            return CONFIRM_PASSWORD_EMPTY;
        } else if(!credentialsMatch(confirmPassword,password)){
            return CONFIRM_PASSWORD_MISMATCH;
        }
        return "";
    }

    /**
     * Validates security question and answer fields.
     *
     * @param securityQuestion User's security question.
     * @param securityAnswer   User's security answer.
     * @return Error message string, empty if no error.
     */
    private String validateSecurityInformation(String securityQuestion, String securityAnswer){
        if(!credentialValidator.isValidSecurityQuestion(securityQuestion)){
            return SECURITY_QUESTION_EMPTY;
        } else if(!credentialValidator.isValidSecurityAnswer(securityAnswer)){
            return SECURITY_ANSWER_EMPTY;
        }
        return "";
    }

    /**
     * Performs input validation for all form fields.
     */
    private String validateFields(){
        String error;

        error = validateEmail(getEmailAddress());
        if (!error.isEmpty()) return error;

        error = validatePassword(getPassword());
        if (!error.isEmpty()) return error;

        error = validateName(getFirstName(), getLastName());
        if (!error.isEmpty()) return error;

        error = validateSecurityInformation(getSecurityQuestion(), getSecurityAnswer());
        if (!error.isEmpty()) return error;

        error = validateConfirmPassword(getConfirmPassword(), getPassword());
        if (!error.isEmpty()) return error;

        return validateRole(getRole());
    }

    /**
     * Sets up the signup button click listener to perform validation and register the user.
     */
    public void setupSignupButton() {
        Button signupButton = findViewById(R.id.signupButton);
        signupButton.setOnClickListener(v -> {
            String errorMessage = validateFields();
            setStatusMessage(errorMessage);
            if (!errorMessage.isEmpty()) {
                return;
            }

            User user = new User(
                    getFirstName(),
                    getLastName(),
                    getEmailAddress(),
                    getPassword(),
                    getSecurityQuestion(),
                    getSecurityAnswer(),
                    Role.valueOf(getRole().toUpperCase()));

            Role roleObject= Role.valueOf(getRole().toUpperCase());
            firebaseService.createUser(user, new ResultCallback<User>(){

                @Override
                public void onSuccess(User result) {
                    Intent myIntent = new Intent(SignupActivity.this, MainActivity.class);
                    SignupActivity.this.startActivity(myIntent);
                    finish();
                }

                @Override
                public void onFailure(String errorMessage) {
                    setStatusMessage(errorMessage);
                }
            });

        });
    }
}