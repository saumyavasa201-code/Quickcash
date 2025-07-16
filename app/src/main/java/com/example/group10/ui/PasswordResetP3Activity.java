package com.example.group10.ui;

import static com.example.group10.config.AppConstants.CONFIRM_PASSWORD_EMPTY;
import static com.example.group10.config.AppConstants.CONFIRM_PASSWORD_MISMATCH;
import static com.example.group10.config.AppConstants.PASSWORD_EMPTY;
import static com.example.group10.config.AppConstants.PASSWORD_INVALID;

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

import com.example.group10.R;
import com.example.group10.crud.UserCRUD;
import com.example.group10.models.User;
import com.example.group10.services.IUserService;
import com.example.group10.services.UserService;

import com.example.group10.util.ResultCallback;
import com.example.group10.validator.CredentialValidator;

public class PasswordResetP3Activity extends AppCompatActivity implements View.OnClickListener {

    CredentialValidator validator;

    private IUserService userService;
    private String emailAddress;

    public void setUserService(IUserService userService) {
        this.userService = userService;
    }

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
        userService = new UserService(new UserCRUD());
        setupResetPasswordButton();
        setupBackButton();

        emailAddress = getIntent().getStringExtra("emailAddress");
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
        Intent intent = new Intent(PasswordResetP3Activity.this, MainActivity.class);
        PasswordResetP3Activity.this.startActivity(intent);
        finish();
    }

    protected void resetPasswordInDatabase(String newPassword) {
        if (emailAddress == null || emailAddress.isEmpty()) {
            setStatusMessage("Error: user reference not found");
            return;
        }

        userService.updatePassword(emailAddress, newPassword, new ResultCallback<User>() {
            @Override
            public void onSuccess(User result) {
                navigateOut();
            }

            @Override
            public void onFailure(String errorMessage) {
                setStatusMessage(errorMessage);
            }
        });
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonPasswordResetP3);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(PasswordResetP3Activity.this, MainActivity.class);
            PasswordResetP3Activity.this.startActivity(myIntent);
            finish();
        });
    }

    public String validateFields() {
        String newPassword = getNewPassword();
        String confirmPassword = getConfirmPassword();

        if (newPassword.isEmpty()) { return PASSWORD_EMPTY; }
        if (!validator.isValidPassword(newPassword)) { return PASSWORD_INVALID; }
        if (confirmPassword.isEmpty()) { return CONFIRM_PASSWORD_EMPTY; }
        if (!newPassword.equals(confirmPassword)) { return CONFIRM_PASSWORD_MISMATCH; }
        return "";
    }

    @Override
    public void onClick(View view) {
        String errorMessage = validateFields();

        if (errorMessage.isEmpty()) {
            resetPasswordInDatabase(getNewPassword());
        } else{
            setStatusMessage(errorMessage);
        }
    }

}