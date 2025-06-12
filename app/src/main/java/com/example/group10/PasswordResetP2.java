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

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import com.example.group10.validator.CredentialValidator;

public class PasswordResetP2 extends AppCompatActivity implements View.OnClickListener {

    CredentialValidator validator;
    private DatabaseReference database;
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
        validator = new CredentialValidator();
        this.setupNextPageButton();
        setupBackButton();

        database = FirebaseDatabase.getInstance().getReference("users");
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

        database.child(sanitizedEmail).child("securityQuestion")
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String question = snapshot.getValue(String.class);
                        if (question != null) {
                            securityQuestionTextView.setText(question);
                        } else {
                            securityQuestionTextView.setText("Security question not found");
                        }
                    } else {
                        securityQuestionTextView.setText("Security question not found");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    securityQuestionTextView.setText("Error loading question");
                }
            });
    }

    @Override
    public void onClick(View view) {
        String answer = getAnswer();

        database.child(sanitizedEmail).child("securityAnswer")
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String correctAnswer = snapshot.getValue(String.class);
                        if (correctAnswer != null && correctAnswer.equalsIgnoreCase(answer.trim())) {
                            moveToNextPage();
                        } else {
                            setStatusMessage("Incorrect answer - please try again");
                        }
                    } else {
                        setStatusMessage("User record not found");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    setStatusMessage("Database error: " + error.getMessage());
                }
            });
    }
}
