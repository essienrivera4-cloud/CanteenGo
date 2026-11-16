
package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends Activity {

    Button buttonManageMenu;
    Button buttonManageOrders;
    Button buttonManagePayments;
    Button buttonManageUsers;
    Button buttonAdminLogout;

    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        mAuth = FirebaseAuth.getInstance();

        buttonManageMenu = findViewById(R.id.buttonManageMenu);
        buttonManageOrders = findViewById(R.id.buttonManageOrders);
        buttonManagePayments = findViewById(R.id.buttonManagePayments);
        buttonManageUsers = findViewById(R.id.buttonManageUsers);
        buttonAdminLogout = findViewById(R.id.buttonAdminLogout);

        buttonManageMenu.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    ManageMenuActivity.class
            );
            startActivity(intent);
        });

        Button buttonManageOrders = findViewById(R.id.buttonManageOrders);

        buttonManageOrders.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    ManageOrdersActivity.class
            );
            startActivity(intent);
        });

        Button buttonManagePayments = findViewById(R.id.buttonManagePayments);

        buttonManagePayments.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    ManagePaymentsActivity.class
            );
            startActivity(intent);
        });

        Button buttonManageUsers = findViewById(R.id.buttonManageUsers);

        buttonManageUsers.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    ManageUsersActivity.class
            );
            startActivity(intent);
        });

        buttonAdminLogout.setOnClickListener(v -> logoutAdmin());
    }

    private void logoutAdmin() {

        mAuth.signOut();

        Intent intent = new Intent(
                AdminDashboardActivity.this,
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
