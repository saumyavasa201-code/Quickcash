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

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DatabaseError;

import com.example.group10.validator.CredentialValidator;

public class PasswordReset extends AppCompatActivity implements View.OnClickListener {

    private DatabaseReference database;
    CredentialValidator validator;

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
        validator = new CredentialValidator();
        this.setupNextPageButton();
        setupBackButton();

        database = FirebaseDatabase.getInstance().getReference("users");
    }

    public void setupNextPageButton() {
        Button nextPageButton = findViewById(R.id.nextButtonPasswordResetP1);
        nextPageButton.setOnClickListener(this);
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
        String sanitizedEmail = emailAddress.replace(".", "_");

        database.child(sanitizedEmail).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    moveToNextPage(sanitizedEmail);
                } else {
                    setStatusMessage("Email does not exist");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                setStatusMessage("Database error: " + databaseError.getMessage());
            }
        });
    }

    protected void moveToNextPage(String sanitizedEmail) {
        Intent intent = new Intent(PasswordReset.this, PasswordResetP2.class);
        intent.putExtra("sanitizedEmail", sanitizedEmail);
        startActivity(intent);
    }

    public void setupBackButton() {
        TextView backButton = findViewById(R.id.backButtonPasswordResetP1);
        backButton.setOnClickListener(v -> {
            Intent myIntent = new Intent(PasswordReset.this, MainActivity.class);
            PasswordReset.this.startActivity(myIntent);
        });
    }

    @Override
    public void onClick(View view) {
        String emailAddress = getEmailAddress();
        System.out.println(emailAddress);

        String errorMessage = "";
        if (emailAddress.isEmpty()) {
            errorMessage = getResources().getString(R.string.EMAIL_ADDRESS_EMPTY);
        } else if (!validator.isValidEmailAddress(emailAddress)) {
            errorMessage = getResources().getString(R.string.EMAIL_ADDRESS_INVALID);
        }

        //TODO: pass checkIfEmailExistsP1() in PasswordResetEspressoTest.java

        setStatusMessage(errorMessage);

        if (errorMessage.isEmpty()) {
            checkIfEmailExists(emailAddress);
        }
    }
}
