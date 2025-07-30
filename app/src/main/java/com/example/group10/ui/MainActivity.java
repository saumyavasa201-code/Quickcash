package com.example.group10.ui;

import static com.example.group10.config.AppConstants.EMAIL_ADDRESS_EMPTY;
import static com.example.group10.config.AppConstants.EMAIL_ADDRESS_INVALID;
import static com.example.group10.config.AppConstants.PASSWORD_EMPTY;
import static com.example.group10.config.AppConstants.USER_EMAIL_KEY;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group10.R;
import com.example.group10.auth.ILoginAuthenticator;
import com.example.group10.auth.LoginAuthenticator;
import com.example.group10.crud.UserCRUD;
import com.example.group10.services.IUserService;
import com.example.group10.services.UserService;
import com.example.group10.models.Role;
import com.example.group10.util.PasswordUtility;
import com.example.group10.util.ResultCallback;
import com.example.group10.validator.CredentialValidator;
import com.google.firebase.messaging.FirebaseMessaging;

public class MainActivity extends AppCompatActivity {

    private ILoginAuthenticator authenticator;
    private EditText emailEditText;
    private EditText passwordEditText;
    private TextView statusLabel;
    private CredentialValidator validator;

    public void setAuthenticator(ILoginAuthenticator authenticator) {
        this.authenticator = authenticator;
    }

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

        IUserService userService = new UserService(new UserCRUD());
        authenticator = new LoginAuthenticator(userService);
        validator = new CredentialValidator();

        emailEditText = findViewById(R.id.emailEditField);
        passwordEditText = findViewById(R.id.passwordEditField);
        statusLabel = findViewById(R.id.statusLabel);

        FirebaseMessaging.getInstance().subscribeToTopic("jobs")
            .addOnCompleteListener(task -> {
                String msg = task.isSuccessful() ? "Subscribed to jobs topic" : "Failed to subscribe";
                Log.d("FCM", msg);
            });

        setupLoginButton();
        setupCreateAccountButton();
        setupResetPasswordButton();
    }

    /**
     * Sets up the login button to trigger the authentication process.
     */
    public void setupLoginButton() {
        Button loginButton = findViewById(R.id.loginButton);

        loginButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            if (email.isEmpty()) {
                statusLabel.setText(EMAIL_ADDRESS_EMPTY);
                return;
            }

            if (password.isEmpty()) {
                statusLabel.setText(PASSWORD_EMPTY);
                return;
            }

            if (!validator.isValidEmailAddress(email)) {
                statusLabel.setText(EMAIL_ADDRESS_INVALID);
                return;
            }

            authenticator.login(email, password, new ResultCallback<Role>() {
                @Override
                public void onSuccess(Role role) {
                    navigateToDashboard(role, email);
                }

                @Override
                public void onFailure(String errorMessage) {
                    statusLabel.setText(errorMessage);
                }
            });
        });
    }

    /**
     * Navigates the user to the DashboardActivity upon successful login.
     * @param role The role of the logged-in user, passed to the dashboard.
     */
    private void navigateToDashboard(Role role, String email) {
        // Store role and email in SharedPreferences
        getSharedPreferences("app_prefs", MODE_PRIVATE)
                .edit()
                .putString("user_role", role.name())
                .putString("user_email", email)
                .apply();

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
        Intent intent = new Intent(MainActivity.this, dashboardClass);
        intent.putExtra("USER_ROLE", role.name());
        intent.putExtra(USER_EMAIL_KEY, email);
        startActivity(intent);
        finish();
    }

    public void setupCreateAccountButton() {
        Button button = findViewById(R.id.createAccountButton);
        button.setOnClickListener(v -> {
            Intent myIntent = new Intent(MainActivity.this, SignupActivity.class);
            MainActivity.this.startActivity(myIntent);
            finish();
        });
    }

    public void setupResetPasswordButton() {
        TextView button = findViewById(R.id.forgotPasswordButton);
        button.setOnClickListener(v -> {
            Intent myIntent = new Intent(MainActivity.this, PasswordResetP1Activity.class);
            MainActivity.this.startActivity(myIntent);
            finish();
        });
    }
}