package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;

public class StudentDashboardActivity extends Activity {

    TextView textWelcome;
    Button buttonBrowseMenu;
    Button buttonMyOrders;
    Button buttonReceipts;
    Button buttonProfile;
    Button buttonLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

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

        String fullName = getSharedPreferences(
                "CanteenGoPrefs",
                MODE_PRIVATE
        ).getString("fullName", "Student");

        textWelcome.setText("Welcome, " + fullName + "!");
    }

    private void logoutUser() {

        getSharedPreferences(
                "CanteenGoPrefs",
                MODE_PRIVATE
        ).edit().clear().apply();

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
