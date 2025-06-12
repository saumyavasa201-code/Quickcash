package com.example.group10.auth;

import androidx.annotation.NonNull;

import com.example.group10.models.User;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

/**
 * An implementation of the IUserService that uses Firebase Realtime Database.
 */
public class UserService implements IUserService {

    private final DatabaseReference databaseReference;

    public UserService() {
        //TODO: Convert firebase url to string. (Throwing errors when I attempt to do this)
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://group10userdatabase-default-rtdb.firebaseio.com");
        databaseReference = database.getReference("users");
    }

    @Override
    public void findUserByEmail(String email, OnUserFetchedListener listener) {
        Query query = databaseReference.orderByChild("email").equalTo(email);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    listener.onUserNotFound();
                    return;
                }
                // Assuming email is unique, there should only be one result
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    User user = userSnapshot.getValue(User.class);
                    if (user != null) {
                        listener.onUserFound(user);
                    } else {
                        // This case handles potential data corruption or null user entries
                        listener.onError("Failed to parse user data.");
                    }
                    return; // Exit after processing the first user
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                listener.onError(error.getMessage());
            }
        });
    }

    @Override
    public void checkIfEmailExists(String sanitizedEmail, OnResultListener listener) {
        // Check if a user node exists for the given sanitized email
        databaseReference.child(sanitizedEmail).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Pass true if user exists, false otherwise
                listener.onSuccess(snapshot.exists());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle potential errors from Firebase
                listener.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void getSecurityQuestion(String sanitizedEmail, OnStringResultListener listener) {
        // Access the user security question in the database
        databaseReference.child("users").child(sanitizedEmail).child("securityQuestion")
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        // If found, return the security question
                        String question = snapshot.getValue(String.class);
                        listener.onSuccess(question != null ? question : "Security question not found.");
                    } else {
                        // If not found, report failure
                        listener.onFailure("Security question not found.");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    // Handle database read failure
                    listener.onFailure("Database error: " + error.getMessage());
                }
            });
    }

    @Override
    public void verifySecurityAnswer(String sanitizedEmail, String answer, OnResultListener listener) {
        // Retrieve and compare the stored security answer
        databaseReference.child(sanitizedEmail).child("securityAnswer").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Check if the given answer matches the stored one
                boolean isCorrect = answer.equals(snapshot.getValue(String.class));
                listener.onSuccess(isCorrect);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle Firebase read error
                listener.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void updatePassword(String sanitizedEmail, String newPassword, OnResultListener listener) {
        // Attempt to update the user password in the database
        databaseReference.child(sanitizedEmail).child("password").setValue(newPassword)
                // Notify success
                .addOnSuccessListener(aVoid -> listener.onSuccess(true))
                // Notify failure
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }
}