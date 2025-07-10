package com.example.group10.ui;

import static com.example.group10.config.AppConstants.ANSWER_EMPTY;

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
import com.example.group10.models.User;
import com.example.group10.services.IUserService;
import com.example.group10.services.UserService;

import com.example.group10.util.ResultCallback;
import com.example.group10.validator.CredentialValidator;

public class PasswordResetP2Activity extends AppCompatActivity implements View.OnClickListener {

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
        setContentView(R.layout.activity_password_reset_p2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        emailAddress = getIntent().getStringExtra("emailAddress");

        userService = new UserService(new UserCRUD());
        validator = new CredentialValidator();
        setupNextPageButton();
        setupBackButton();

        setSecurityQuestionText();
    }

    public void setupNextPageButton() {
        Button nextPageButton = findViewById(R.id.nextButtonPasswordResetP2);
        nextPageButton.setOnClickListener(this);
    }

    protected String getAnswer() {
        EditText answerField = findViewById(R.id.answerEditFieldPasswordResetP2);
        return answerField.getText().toString().trim();
    }

    protected void setStatusMessage(String message) {
        TextView statusLabel = findViewById(R.id.statusLabelPasswordResetP2);
        statusLabel.setText(message.trim());
    }

    protected void moveToNextPage() {
        Intent intent = new Intent(PasswordResetP2Activity.this, PasswordResetP3Activity.class);
        intent.putExtra("emailAddress", emailAddress);
        startActivity(intent);
        finish();
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonPasswordResetP2);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(PasswordResetP2Activity.this, MainActivity.class);
            PasswordResetP2Activity.this.startActivity(myIntent);
            finish();
        });
    }

    private void setSecurityQuestionText() {
        TextView securityQuestionTextView = findViewById(R.id.securityQuestionPasswordResetP2);

        userService.getUser(emailAddress, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                securityQuestionTextView.setText(user.getSecurityQuestion());
            }

            @Override
            public void onFailure(String errorMessage) {
                securityQuestionTextView.setText(errorMessage);
            }
        });
    }

    @Override
    public void onClick(View view) {
        String answer = getAnswer();

        if(answer.isEmpty()){
            setStatusMessage(ANSWER_EMPTY);
            return;
        }

        userService.verifySecurityAnswer(emailAddress, answer.trim(), new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                moveToNextPage();
            }

            @Override
            public void onFailure(String errorMessage) {
                setStatusMessage(errorMessage);
            }
        });
    }
}
