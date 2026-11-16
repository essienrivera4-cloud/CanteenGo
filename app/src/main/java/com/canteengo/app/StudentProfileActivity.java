package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;

public class StudentProfileActivity extends Activity {

    TextView textProfileName;
    TextView textProfileUsername;
    TextView textProfileEmail;
    TextView textProfileID;
    TextView textProfileType;

    Button buttonBackProfile;

    DatabaseReference usersRef;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_profile);

        textProfileName = findViewById(R.id.textProfileName);
        textProfileUsername = findViewById(R.id.textProfileUsername);
        textProfileEmail = findViewById(R.id.textProfileEmail);
        textProfileID = findViewById(R.id.textProfileID);
        textProfileType = findViewById(R.id.textProfileType);

        buttonBackProfile = findViewById(R.id.buttonBackProfile);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseHelper.getUsersReference();

        buttonBackProfile.setOnClickListener(v -> finish());

        loadProfile();
    }

    private void loadProfile() {

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this,
                    "Please log in again.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        usersRef.child(user.getUid()).get()
                .addOnSuccessListener(snapshot -> {

                    String name = snapshot.child("fullName")
                            .getValue(String.class);

                    String username = snapshot.child("username")
                            .getValue(String.class);

                    String email = snapshot.child("email")
                            .getValue(String.class);

                    String schoolID = snapshot.child("institutionalId")
                            .getValue(String.class);

                    String accountType = snapshot.child("accountType")
                            .getValue(String.class);

                    textProfileName.setText(
                            "Full Name: " + (name == null ? "Not available" : name));

                    textProfileUsername.setText(
                            "Username: " + (username == null ? "Not set" : username));

                    textProfileEmail.setText(
                            "Email: " + (email == null ? "Not available" : email));

                    textProfileID.setText(
                            "School ID: " + (schoolID == null ? "Not available" : schoolID));

                    textProfileType.setText(
                            "Account Type: " + (accountType == null ? "Not available" : accountType));
                })
                .addOnFailureListener(error -> {

                    Toast.makeText(this,
                            "Could not load profile.",
                            Toast.LENGTH_SHORT).show();
                });
    }
}
