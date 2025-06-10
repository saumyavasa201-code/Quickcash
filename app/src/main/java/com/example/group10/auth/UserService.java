package com.example.group10.auth;

import androidx.annotation.NonNull;

import com.example.group10.R;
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
}