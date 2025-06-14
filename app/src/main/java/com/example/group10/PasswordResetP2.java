package com.example.group10;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group10.auth.IUserService;
import com.example.group10.auth.UserService;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import com.example.group10.validator.CredentialValidator;

public class PasswordResetP2 extends AppCompatActivity implements View.OnClickListener {

    CredentialValidator validator;
    IUserService userService;
    private String sanitizedEmail;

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
        userService = new UserService();
        validator = new CredentialValidator();
        setupNextPageButton();
        setupBackButton();

        sanitizedEmail = getIntent().getStringExtra("sanitizedEmail");
        setSecurityQuestionText(); // Update the security question when page loads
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
        Intent intent = new Intent(PasswordResetP2.this, PasswordResetP3.class);
        intent.putExtra("sanitizedEmail", sanitizedEmail);
        startActivity(intent);
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonPasswordResetP2);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(PasswordResetP2.this, MainActivity.class);
            PasswordResetP2.this.startActivity(myIntent);
        });
    }

    private void setSecurityQuestionText() {
        TextView securityQuestionTextView = findViewById(R.id.securityQuestionPasswordResetP2);

        userService.getSecurityQuestion(sanitizedEmail, new IUserService.OnGetSecurityAnswerListener() {
            @Override
            public void OnFoundSecurityQuestion(String string) {
                securityQuestionTextView.setText(string);
            }

            @Override
            public void OnSecurityQuestionNull() {
                securityQuestionTextView.setText("No Security Question");
            }

            @Override
            public void onFailure(String error) {
                securityQuestionTextView.setText("Security Question Not Found");
            }
        });
    }

    @Override
    public void onClick(View view) {
        String answer = getAnswer();

        if(answer.isEmpty()){
            setStatusMessage(getResources().getString(R.string.ANSWER_EMPTY));
            return;
        }

        userService.verifySecurityAnswer(sanitizedEmail, answer.trim(), new IUserService.OnVerifySecurityAnswerListener() {
            @Override
            public void OnSecurityAnswerCorrect() {
                moveToNextPage();
            }

            @Override
            public void OnSecurityAnswerIncorrect() {
                setStatusMessage(getResources().getString(R.string.ANSWER_INCORRECT));
            }

            @Override
            public void onFailure(String error) {
                setStatusMessage("Database error");
            }
        });
    }
}
