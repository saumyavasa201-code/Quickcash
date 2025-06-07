package com.example.group10;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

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

public class MainActivity extends AppCompatActivity {

    private ILoginAuth authenticator;
    private EditText emailEditText;
    private EditText passwordEditText;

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

        // Get references to the EditText views from the layout
        emailEditText = findViewById(R.id.emailEditField);
        passwordEditText = findViewById(R.id.passwordEditField);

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
                String password = passwordEditText.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Email and password cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }

                Toast.makeText(MainActivity.this, "Logging in...", Toast.LENGTH_SHORT).show();

                authenticator.login(email, password, new OnAuthenticationCompleteListener() {
                    @Override
                    public void onSuccess(Role role) {
                        navigateToDashboard(role);
                    }

                    @Override
                    public void onEmailNotFound() {
                        Toast.makeText(MainActivity.this, "Error: Email not found", Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onWrongPassword() {
                        Toast.makeText(MainActivity.this, "Error: Incorrect password", Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        Toast.makeText(MainActivity.this, "Login Failed: " + errorMessage, Toast.LENGTH_LONG).show();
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
        Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
        intent.putExtra("USER_ROLE", role.name());
        startActivity(intent);
        finish();
    }

    public void setupCreateAccountButton() {
        Button loginButton = findViewById(R.id.createAccountButton);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(MainActivity.this, CreateAccountPlaceholderActivity.class);
                MainActivity.this.startActivity(myIntent);
            }
        });
    }

    public void setupResetPasswordButton() {
        TextView loginButton = findViewById(R.id.forgotPasswordButton);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(MainActivity.this, ResetPasswordPlaceholderActivity.class);
                MainActivity.this.startActivity(myIntent);
            }
        });
    }
}