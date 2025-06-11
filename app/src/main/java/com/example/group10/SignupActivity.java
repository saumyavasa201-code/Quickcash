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

    public void loadRoleSpinner(){
        Spinner roleSpinner=(Spinner) findViewById(R.id.roleSpinner);
        //Create ArrayAdapter using string array and default spinner layout
        ArrayAdapter<CharSequence> roleAdapter=ArrayAdapter.createFromResource(this,R.array.rolesList, android.R.layout.simple_spinner_item);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(roleAdapter);
    }

    protected String getEmailAddress() {
        EditText emailBox = findViewById(R.id.emailEditField);
        return emailBox.getText().toString().trim();
    }

    protected String getPassword() {
        EditText passwordBox = findViewById(R.id.passwordEditField);
        return passwordBox.getText().toString().trim();
    }

    protected String getConfirmPassword() {
        EditText confirmPasswordBox = findViewById(R.id.confirmpasswordEditField);
        return confirmPasswordBox.getText().toString().trim();
    }

    protected String getRole() {
        Spinner roleSpinner = findViewById(R.id.roleSpinner);
        return roleSpinner.getSelectedItem().toString().trim();
    }

    protected String getFirstName(){
        EditText firstName = findViewById(R.id.firstnameEditField);
        return firstName.getText().toString().trim();
    }

    protected String getLastName(){
        EditText lastName = findViewById(R.id.lastnameEditField);
        return lastName.getText().toString().trim();
    }

    protected String getSecurityQuestion(){
        EditText securityQuestion = findViewById(R.id.securityQuestionEditField);
        return securityQuestion.getText().toString().trim();
    }

    protected String getSecurityAnswer(){
        EditText securityAnswer= findViewById(R.id.securityAnswerEditField);
        return securityAnswer.getText().toString().trim();
    }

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

    private String inputValidationButton(String emailAddress, String password,
                                         String firstName, String lastName,
                                         String securityQuestion, String securityAnswer,
                                         String confirmPassword, String role){
        String errorMessage="";
        if(emailAddress.isEmpty()){
            errorMessage="Email address is empty";
        } else if(password.isEmpty()){
            errorMessage="Password is empty";
        } else if(firstName.isEmpty()){
            errorMessage="First name is empty";
        } else if(lastName.isEmpty()){
            errorMessage="Last name is empty";
        } else if(!credentialValidator.isValidSecurityQuestion(securityQuestion)){
            errorMessage="Security question is empty";
        } else if(!credentialValidator.isValidSecurityQuestion(securityAnswer)){
            errorMessage="Security answer is empty";
        } else if(confirmPassword.isEmpty()){
            errorMessage="Confirm password is empty";
        }else if (!credentialValidator.isValidEmailAddress(emailAddress)) {
            errorMessage="Email address is invalid";
        } else if(!credentialValidator.isValidPassword(password)){
            errorMessage="Password is invalid";
        } else if(!credentialValidator.isValidRole(role)){
            errorMessage="No role selected";
        } else if(!credentialValidator.isValidName(firstName)){
            errorMessage="First name is invalid";
        } else if(!credentialValidator.isValidName(lastName)){
            errorMessage="Last name is invalid";
        } else if(!credentialValidator.confirmPasswordmatchesPassword(confirmPassword,password)){
            errorMessage="Confirm password and password doesn't match";
        }
        return errorMessage;
    }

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