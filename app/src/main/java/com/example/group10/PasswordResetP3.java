package com.example.group10;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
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

import com.example.group10.auth.IUserService;
import com.example.group10.auth.UserService;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import com.example.group10.validator.CredentialValidator;

public class PasswordResetP3 extends AppCompatActivity implements View.OnClickListener {

    CredentialValidator validator;

    IUserService userService;
    private String sanitizedEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_password_reset_p3);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        validator = new CredentialValidator();
        userService = new UserService();
        setupResetPasswordButton();
        setupBackButton();

        sanitizedEmail = getIntent().getStringExtra("sanitizedEmail");
    }

    public void setupResetPasswordButton() {
        Button resetPasswordButton = findViewById(R.id.resetPasswordButtonPasswordResetP3);
        resetPasswordButton.setOnClickListener(this);
    }

    protected String getNewPassword() {
        EditText emailField = findViewById(R.id.newPasswordEditFieldPasswordResetP3);
        return emailField.getText().toString().trim();
    }

    protected String getConfirmPassword() {
        EditText emailField = findViewById(R.id.confirmPasswordEditFieldPasswordResetP3);
        return emailField.getText().toString().trim();
    }

    protected void setStatusMessage(String message) {
        TextView statusLabel = findViewById(R.id.statusLabelPasswordResetP3);
        statusLabel.setText(message.trim());
    }

    protected void navigateOut(){
        Toast.makeText(this, "Password successfully changed", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(PasswordResetP3.this, MainActivity.class);
        PasswordResetP3.this.startActivity(intent);
    }

    protected void resetPasswordInDatabase(String newPassword) {
        if (sanitizedEmail == null || sanitizedEmail.isEmpty()) {
            setStatusMessage("Error: user reference not found");
            return;
        }

        userService.updatePassword(sanitizedEmail, newPassword, new IUserService.OnResultListener() {
            @Override
            public void onSuccess(boolean result) {
                navigateOut();
            }

            @Override
            public void onFailure(String error) {
                setStatusMessage("Failed to update password: " + error);
            }
        });
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonPasswordResetP3);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(PasswordResetP3.this, MainActivity.class);
            PasswordResetP3.this.startActivity(myIntent);
        });
    }

    @Override
    public void onClick(View view) {
        Log.d("TEST", "Clicked");
        String newPassword = getNewPassword();
        String confirmPassword = getConfirmPassword();

        String errorMessage = "";
        if (newPassword.isEmpty()) {
            errorMessage = getResources().getString(R.string.PASSWORD_EMPTY);
        } else if (!validator.isValidPassword(newPassword)) {
            errorMessage = getResources().getString(R.string.PASSWORD_INVALID);
        } else if (confirmPassword.isEmpty()) {
            errorMessage = getResources().getString(R.string.CONFIRM_PASSWORD_EMPTY);
        } else if (!newPassword.equals(confirmPassword)) {
            errorMessage = getResources().getString(R.string.PASSWORD_MISMATCH);
        }

        setStatusMessage(errorMessage);

        if (errorMessage.isEmpty()) {
            resetPasswordInDatabase(newPassword);
        }
    }

}