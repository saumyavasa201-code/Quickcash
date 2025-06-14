package com.example.group10.auth;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.group10.R;
import com.example.group10.models.Role;
import com.example.group10.models.User;
import com.example.group10.util.PasswordUtility;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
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

    private final FirebaseDatabase database;
    private final DatabaseReference databaseReference;

    public UserService() {
        // Updated google-services.json, so no need for url anymore
        database= FirebaseDatabase.getInstance();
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
    public void getSecurityQuestion(String sanitizedEmail, OnGetSecurityAnswerListener listener) {
        // Access the user security question in the database
        databaseReference.child("users").child(sanitizedEmail).child("securityQuestion")
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        // If found, return the security question
                        String question = snapshot.getValue(String.class);
                        if(question != null){
                            listener.OnFoundSecurityQuestion(question);
                        } else {
                            listener.OnSecurityQuestionNull();
                        }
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
    public void verifySecurityAnswer(String sanitizedEmail, String answer, OnVerifySecurityAnswerListener listener) {
        // Retrieve and compare the stored security answer
        databaseReference.child(sanitizedEmail).child("securityAnswer").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Check if the given answer matches the stored one
                    boolean isCorrect = answer.equals(snapshot.getValue(String.class));
                    if (isCorrect) {
                        listener.OnSecurityAnswerCorrect();
                    } else {
                        listener.OnSecurityAnswerIncorrect();
                    }
                } else {
                    listener.onFailure("Security question not found");
                }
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

    // Create a new user in database reference "users"
    public void registerUser(String firstName, String lastName, String email, String password,
                             String securityQuestion, String securityAnswer, Role role) {

        String userId = email.replace(".", "_"); // Firebase doesn’t like dots in keys
        String hashedPassword= PasswordUtility.makeHash(password);

        User user = new User(firstName, lastName, email, hashedPassword, securityQuestion, securityAnswer, role);
        databaseReference.child(userId).setValue(user)
                .addOnSuccessListener(aVoid -> {
                    Log.d("CUSTOM_AUTH", "User registered successfully.");
                })
                .addOnFailureListener(e -> {
                    Log.e("CUSTOM_AUTH", "User registration failed.", e);
                });
    }
}