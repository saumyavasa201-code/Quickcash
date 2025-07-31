package com.example.group10.crud;

import static com.example.group10.config.AppConstants.USER_ALREADY_EXISTS;
import static com.example.group10.config.AppConstants.USER_NOT_FOUND;

import com.example.group10.models.User;
import com.example.group10.util.ResultCallback;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class UserCRUD implements IUserCRUD {

    private final DatabaseReference databaseReference;

    private static UserCRUD instance;

    public UserCRUD() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference("users");
    }

    public static UserCRUD getInstance() {
        if (instance == null) {
            instance = new UserCRUD();
        }
        return instance;
    }

    @Override
    public void getUser(String email, ResultCallback<User> callback) {
        databaseReference.child(sanitizeEmail(email)).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    User user = snapshot.getValue(User.class);
                    callback.onSuccess(user);
                } else {
                    callback.onFailure(USER_NOT_FOUND);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void updateUser(User user, ResultCallback<User> callback) {
        databaseReference.child(sanitizeEmail(user.getEmail())).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    databaseReference.child(sanitizeEmail(user.getEmail())).setValue(user)
                            .addOnSuccessListener(aVoid -> callback.onSuccess(user))
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                } else {
                    callback.onFailure(USER_NOT_FOUND);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void deleteUser(String email, ResultCallback<User> callback) {
        databaseReference.child(sanitizeEmail(email)).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    User user = snapshot.getValue(User.class);
                    databaseReference.child(sanitizeEmail(email)).removeValue()
                            .addOnSuccessListener(aVoid -> callback.onSuccess(user))
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                } else {
                    callback.onFailure(USER_NOT_FOUND);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }

    @Override
    public void createUser(User user, ResultCallback<User> callback) {
        databaseReference.child(sanitizeEmail(user.getEmail())).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    callback.onFailure(USER_ALREADY_EXISTS);
                } else {
                    databaseReference.child(sanitizeEmail(user.getEmail())).setValue(user)
                            .addOnSuccessListener(aVoid -> callback.onSuccess(user))
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onFailure(error.getMessage());
            }
        });
    }


    /**
     * Replaces all periods in an email address with underscores to conform to Firebase key constraints.
     *
     * @param emailAddress The original email address.
     * @return A sanitized email address with periods replaced.
     */
    private String sanitizeEmail(String emailAddress){
        return emailAddress.replace(".", "_");
    }
}
