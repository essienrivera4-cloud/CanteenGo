package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;

public class StudentDashboardActivity extends Activity {

    TextView textWelcome;
    Button buttonBrowseMenu, buttonMyOrders;
    Button buttonReceipts, buttonProfile, buttonLogout;

    FirebaseAuth mAuth;
    DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseHelper.getUsersReference();

        textWelcome = findViewById(R.id.textWelcome);
        buttonBrowseMenu = findViewById(R.id.buttonBrowseMenu);
        buttonMyOrders = findViewById(R.id.buttonMyOrders);
        buttonReceipts = findViewById(R.id.buttonReceipts);
        buttonProfile = findViewById(R.id.buttonProfile);
        buttonLogout = findViewById(R.id.buttonLogout);

        loadUserProfile();

        buttonBrowseMenu.setOnClickListener(v -> {
            Intent intent = new Intent(
                    StudentDashboardActivity.this,
                    BrowseMenuActivity.class
            );
            startActivity(intent);
        });

        buttonMyOrders.setOnClickListener(v -> {
            Intent intent = new Intent(
                    StudentDashboardActivity.this,
                    MyOrdersActivity.class
            );
            startActivity(intent);
        });

        buttonReceipts.setOnClickListener(v -> {
            Intent intent = new Intent(
                    StudentDashboardActivity.this,
                    ReceiptsActivity.class
            );
            startActivity(intent);
        });

        buttonProfile.setOnClickListener(v -> {
            Intent intent = new Intent(
                    StudentDashboardActivity.this,
                    StudentProfileActivity.class
            );
            startActivity(intent);
        });

        buttonLogout.setOnClickListener(v -> logoutUser());
    }

    private void loadUserProfile() {

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            logoutUser();
            return;
        }

        usersRef.child(user.getUid()).child("fullName").get()
                .addOnSuccessListener(snapshot -> {

                    String name = snapshot.getValue(String.class);

                    if (name != null && !name.isEmpty()) {
                        textWelcome.setText("Hello, " + name + "!");
                    }
                });
    }

    private void logoutUser() {

        mAuth.signOut();

        Intent intent = new Intent(
                StudentDashboardActivity.this,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}