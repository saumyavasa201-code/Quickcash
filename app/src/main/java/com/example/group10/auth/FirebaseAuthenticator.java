package com.example.group10.auth;

import androidx.annotation.NonNull;

import com.example.group10.models.Role;
import com.example.group10.models.User;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

/**
 * An implementation of the Authenticator interface that uses Firebase Realtime Database.
 */
public class FirebaseAuthenticator implements Authenticator {

    private final DatabaseReference databaseReference;

    public FirebaseAuthenticator() {
        // TODO: Replace with our actual Firebase URL
        FirebaseDatabase database = FirebaseDatabase.getInstance("https:");
        databaseReference = database.getReference("users");
    }

    /**
     * Authenticates a user by checking their credentials against the Firebase database.
     *
     * NOTE: This method is currently empty, used for TDD
     * @param email The user's email.
     * @param password The user's password.
     * @param listener The listener to be notified of the authentication result.
     */
    @Override
    public void login(String email, String password, OnAuthenticationCompleteListener listener) {
        // TODO: Implement authentication logic.
    }
}
