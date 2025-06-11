package com.example.group10;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group10.auth.Authenticator;
import com.example.group10.auth.DatabaseService;
import com.example.group10.auth.FirebaseService;
import com.example.group10.auth.FirebaseAuthenticator;
import com.example.group10.auth.OnAuthenticationCompleteListener;
import com.example.group10.models.Role;

public class SignupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        this.loadRoleSpinner();
    }

    public void loadRoleSpinner(){
        Spinner roleSpinner=(Spinner) findViewById(R.id.roleSpinner);
        //Create ArrayAdapter using string array and default spinner layout
        ArrayAdapter<CharSequence> roleAdapter=ArrayAdapter.createFromResource(this,R.array.rolesList, android.R.layout.simple_spinner_item);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(roleAdapter);
    }

    public void setupSignupButton() {
        Button signupButton = findViewById(R.id.signupButton);

        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
    }
}