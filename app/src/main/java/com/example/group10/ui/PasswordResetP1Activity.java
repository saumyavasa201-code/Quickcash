package com.example.group10.ui;

import static com.example.group10.config.AppConstants.EMAIL_ADDRESS_EMPTY;
import static com.example.group10.config.AppConstants.EMAIL_ADDRESS_INVALID;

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

import com.example.group10.R;
import com.example.group10.crud.UserCRUD;
import com.example.group10.services.IUserService;
import com.example.group10.services.UserService;
import com.example.group10.models.User;

import com.example.group10.util.ResultCallback;
import com.example.group10.validator.CredentialValidator;

public class PasswordResetP1Activity extends AppCompatActivity {

    CredentialValidator validator;

    public IUserService userService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_password_reset_p1);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        userService = new UserService(new UserCRUD());
        validator = new CredentialValidator();
        setupNextPageButton();
        setupBackButton();
    }

    public void setupNextPageButton() {
        Button nextPageButton = findViewById(R.id.nextButtonPasswordResetP1);
        nextPageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String emailAddress = getEmailAddress();

                String errorMessage = validateFields();

                setStatusMessage(errorMessage);

                if (errorMessage.isEmpty()) {
                    checkIfEmailExists(emailAddress);
                }
            }
        });
    }

    protected String getEmailAddress() {
        EditText emailField = findViewById(R.id.emailEditFieldPasswordResetP1);
        return emailField.getText().toString().trim();
    }

    protected void setStatusMessage(String message) {
        TextView statusLabel = findViewById(R.id.statusLabelPasswordResetP1);
        statusLabel.setText(message.trim());
    }

    private void checkIfEmailExists(String emailAddress) {
        userService.getUser(emailAddress, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                moveToNextPage(user.getEmail());
            }

            @Override
            public void onFailure(String errorMessage) {
                setStatusMessage(errorMessage);
            }
        });
    }

    protected void moveToNextPage(String emailAddress) {
        Intent intent = new Intent(PasswordResetP1Activity.this, PasswordResetP2Activity.class);
        intent.putExtra("emailAddress", emailAddress);
        startActivity(intent);
        finish();
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonPasswordResetP1);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(PasswordResetP1Activity.this, MainActivity.class);
                PasswordResetP1Activity.this.startActivity(myIntent);
                finish();
            }
        });
    }

    public String validateFields() {
        String emailAddress = getEmailAddress();

        if (emailAddress.isEmpty()) { return EMAIL_ADDRESS_EMPTY; }
        if (!validator.isValidEmailAddress(emailAddress)) { return EMAIL_ADDRESS_INVALID; }
        return "";
    }
}
