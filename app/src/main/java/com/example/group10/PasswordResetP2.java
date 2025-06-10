package com.example.group10;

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

import com.example.group10.validator.CredentialValidator;

public class PasswordResetP2 extends AppCompatActivity implements View.OnClickListener {

    CredentialValidator validator;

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
        this.setupNextPageButton();
        validator = new CredentialValidator();

        setupBackButton();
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
        startActivity(intent);
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonPasswordResetP2);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(PasswordResetP2.this, MainActivity.class);
                PasswordResetP2.this.startActivity(myIntent);
            }
        });
    }

    @Override
    public void onClick(View view) {
        String answer = getAnswer();

        String errorMessage = "";
        if (answer.isEmpty()) {
            errorMessage = getResources().getString(R.string.ANSWER_EMPTY);
        }

        //TODO: check if answer matches answer in database

        setStatusMessage(errorMessage);

        if (errorMessage.isEmpty()) {
            // small delay to test if error message is empty before moving to next page
            view.postDelayed(this::moveToNextPage, 500);
        }
    }
}
