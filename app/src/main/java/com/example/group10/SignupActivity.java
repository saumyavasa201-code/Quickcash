package com.example.group10;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.toolbox.Authenticator;
import com.example.group10.auth.IUserService;
import com.example.group10.auth.UserService;
import com.example.group10.auth.OnAuthenticationCompleteListener;
import com.example.group10.models.Role;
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
        firebaseService=new UserService();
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
        Class dashboard_class;
        if(role == Role.EMPLOYEE){
            dashboard_class = EmployeeDashboardActivity.class;
        }
        else if(role == Role.EMPLOYER) {
            dashboard_class = EmployerDashboardActivity.class;
        }
        else{
            return;
        }
        Intent intent = new Intent(SignupActivity.this, dashboard_class);
        intent.putExtra("USER_ROLE", role.name());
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
        String errorMessage="";
        if(firstName.isEmpty()){
            errorMessage="First name is empty";
        } else if(lastName.isEmpty()){
            errorMessage="Last name is empty";
        } else if(!credentialValidator.isValidName(firstName)){
            errorMessage="First name is invalid";
        } else if(!credentialValidator.isValidName(lastName)){
            errorMessage="Last name is invalid";
        }
        return errorMessage;
    }

    /**
     * Validates the email address field.
     *
     * @param emailAddress User's email address.
     * @return Error message string, empty if no error.
     */
    private String validateEMail(String emailAddress){
        String errorMessage="";
        if(emailAddress.isEmpty()){
            errorMessage="Email address is empty";
        } else if (!credentialValidator.isValidEmailAddress(emailAddress)) {
            errorMessage="Email address is invalid";
        }
        return errorMessage;
    }

    /**
     * Validates the password field.
     *
     * @param password User's password.
     * @return Error message string, empty if no error.
     */
    private String validatePassword(String password){
        String errorMessage="";
        if(password.isEmpty()){
            errorMessage="Password is empty";
        } else if(!credentialValidator.isValidPassword(password)){
            errorMessage="Password is invalid";
        }
        return errorMessage;
    }

    /**
     * Validates the selected role.
     *
     * @param role User-selected role.
     * @return Error message string, empty if no error.
     */
    private String validateRole(String role){
        String errorMessage="";
        if(!credentialValidator.isValidRole(role)){
            errorMessage="No role selected";
        }
        return errorMessage;
    }

    /**
     * Validates confirm password against original password.
     *
     * @param confirmPassword User's confirm password.
     * @param password        User's original password.
     * @return Error message string, empty if no error.
     */
    private String validateConfirmPassword(String confirmPassword, String password){
        String errorMessage="";
        if(confirmPassword.isEmpty()){
            errorMessage="Confirm password is empty";
        } else if(!credentialValidator.confirmPasswordmatchesPassword(confirmPassword,password)){
            errorMessage="Confirm password and password doesn't match";
        }
        return errorMessage;
    }

    /**
     * Validates security question and answer fields.
     *
     * @param securityQuestion User's security question.
     * @param securityAnswer   User's security answer.
     * @return Error message string, empty if no error.
     */
    private String validateSecurityInformation(String securityQuestion, String securityAnswer){
        String errorMessage="";
        if(!credentialValidator.isValidSecurityQuestion(securityQuestion)){
            errorMessage="Security question is empty";
        } else if(!credentialValidator.isValidSecurityAnswer(securityAnswer)){
            errorMessage="Security answer is empty";
        }
        return errorMessage;
    }

    /**
     * Performs input validation for all form fields.
     *
     * @param emailAddress     User's email.
     * @param password         User's password.
     * @param firstName        User's first name.
     * @param lastName         User's last name.
     * @param securityQuestion User's security question.
     * @param securityAnswer   User's security answer.
     * @param confirmPassword  User's confirmed password.
     * @param role             User's selected role.
     * @return Error message string, empty if all fields are valid.
     */
    private String inputValidationButton(String emailAddress, String password,
                                         String firstName, String lastName,
                                         String securityQuestion, String securityAnswer,
                                         String confirmPassword, String role){
        String errorMessage="";
        errorMessage = validateEMail(emailAddress);
        if (!errorMessage.isEmpty()) return errorMessage;

        errorMessage = validatePassword(password);
        if (!errorMessage.isEmpty()) return errorMessage;

        errorMessage = validateName(firstName, lastName);
        if (!errorMessage.isEmpty()) return errorMessage;

        errorMessage = validateSecurityInformation(securityQuestion, securityAnswer);
        if (!errorMessage.isEmpty()) return errorMessage;

        errorMessage = validateConfirmPassword(confirmPassword, password);
        if (!errorMessage.isEmpty()) return errorMessage;

        errorMessage = validateRole(role);
        return errorMessage;
    }

    /**
     * Sets up the signup button click listener to perform validation and register the user.
     */
    public void setupSignupButton() {
        Button signupButton = findViewById(R.id.signupButton);
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String emailAddress = getEmailAddress();
                String password = getPassword();
                String role = getRole();
                String firstName = getFirstName();
                String lastName = getLastName();
                String securityQuestion = getSecurityQuestion();
                String securityAnswer = getSecurityAnswer();
                String confirmPassword = getConfirmPassword();
                String errorMessage = inputValidationButton(emailAddress,password,firstName
                ,lastName,securityQuestion,securityAnswer, confirmPassword,role);
                setStatusMessage(errorMessage);
                if (!errorMessage.isEmpty()) {
                    return;
                }
                Role roleObject= Role.valueOf(getRole().toUpperCase());
                firebaseService.registerUser(firstName,lastName,emailAddress,password,securityQuestion,securityAnswer,roleObject);
                navigateToDashboard(roleObject);
            }
        });
    }
}