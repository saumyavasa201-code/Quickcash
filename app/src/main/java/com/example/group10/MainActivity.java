package com.example.group10;

import androidx.annotation.VisibleForTesting;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group10.auth.ILoginAuth;
import com.example.group10.auth.IUserService;
import com.example.group10.auth.UserService;
import com.example.group10.auth.LoginAuthenticator;
import com.example.group10.auth.OnAuthenticationCompleteListener;
import com.example.group10.models.Role;
import com.example.group10.util.PasswordUtility;
import com.example.group10.validator.CredentialValidator;

public class MainActivity extends AppCompatActivity {

    private ILoginAuth authenticator;
    private EditText emailEditText;
    private EditText passwordEditText;
    private TextView statusLabel;
    private CredentialValidator validator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Create the user service, then inject it into the authenticator
        IUserService userService = new UserService();
        authenticator = new LoginAuthenticator(userService);
        validator = new CredentialValidator();

        // Get references to the EditText views from the layout
        emailEditText = findViewById(R.id.emailEditField);
        passwordEditText = findViewById(R.id.passwordEditField);
        statusLabel = findViewById(R.id.statusLabel);

        setupLoginButton();
        setupCreateAccountButton();
        setupResetPasswordButton();
    }

    /**
     * Sets up the login button to trigger the authentication process.
     */
    public void setupLoginButton() {
        Button loginButton = findViewById(R.id.loginButton);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailEditText.getText().toString().trim();
                String password = PasswordUtility.makeHash(passwordEditText.getText().toString().trim());

                if (email.isEmpty()) {
                    statusLabel.setText(R.string.EMAIL_ADDRESS_EMPTY);
                    return;
                }

                if (password.isEmpty()) {
                    statusLabel.setText(R.string.PASSWORD_EMPTY);
                    return;
                }

                if (!validator.isValidEmailAddress(email)) {
                    statusLabel.setText(R.string.EMAIL_ADDRESS_INVALID);
                    return;
                }

                authenticator.login(email, password, new OnAuthenticationCompleteListener() {
                    @Override
                    public void onSuccess(Role role) {
                        statusLabel.setText("");
                        navigateToDashboard(role);
                    }

                    @Override
                    public void onEmailNotFound() {
                        statusLabel.setText(R.string.EMAIL_ADDRESS_NOT_FOUND);
                    }

                    @Override
                    public void onWrongPassword() {
                        statusLabel.setText(R.string.PASSWORD_INCORRECT);
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        statusLabel.setText("Login Failed: " + errorMessage);
                    }
                });
            }
        });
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
        Intent intent = new Intent(MainActivity.this, dashboard_class);
        intent.putExtra("USER_ROLE", role.name());
        startActivity(intent);
        finish();
    }

    public void setupCreateAccountButton() {
        Button loginButton = findViewById(R.id.createAccountButton);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(MainActivity.this, SignupActivity.class);
                MainActivity.this.startActivity(myIntent);
            }
        });
    }

    public void setupResetPasswordButton() {
        TextView loginButton = findViewById(R.id.forgotPasswordButton);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(MainActivity.this, PasswordReset.class);
                MainActivity.this.startActivity(myIntent);
            }
        });
    }

    /**
     * Injects a custom ILoginAuth implementation for testing purposes.
     * @param authenticator The authenticator to use for this activity.
     */
    @VisibleForTesting
    public void setAuthenticator(ILoginAuth authenticator) {
        this.authenticator = authenticator;
    }
}