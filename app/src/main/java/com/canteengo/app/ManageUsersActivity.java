package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

public class ManageUsersActivity extends Activity {

    private LinearLayout usersContainer;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        usersContainer = findViewById(R.id.usersContainer);

        usersRef = FirebaseHelper.getUsersReference();

        loadUsers();
    }

    private void loadUsers() {

        usersRef.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                usersContainer.removeAllViews();

                if (!snapshot.exists()) {
                    addMessage("No registered users found.");
                    return;
                }

                for (DataSnapshot userSnapshot :
                        snapshot.getChildren()) {

                    String fullName = userSnapshot.child("fullName")
                            .getValue(String.class);

                    String email = userSnapshot.child("email")
                            .getValue(String.class);

                    String accountType = userSnapshot.child("accountType")
                            .getValue(String.class);

                    String institutionalId =
                            userSnapshot.child("institutionalId")
                                    .getValue(String.class);

                    TextView userDetails = new TextView(
                            ManageUsersActivity.this);

                    userDetails.setText(
                            "Name: " + fullName +
                                    "\nEmail: " + email +
                                    "\nAccount Type: " + accountType +
                                    "\nInstitutional ID: " + institutionalId
                    );

                    userDetails.setTextSize(16);
                    userDetails.setPadding(12, 16, 12, 16);

                    usersContainer.addView(userDetails);

                    TextView separator = new TextView(
                            ManageUsersActivity.this);

                    separator.setText("------------------------------");

                    usersContainer.addView(separator);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                addMessage("Could not load users: " +
                        error.getMessage());
            }
        });
    }

    private void addMessage(String message) {

        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(16);
        text.setPadding(12, 16, 12, 16);

        usersContainer.addView(text);
    }
}
