
package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.Toast;

public class AdminDashboardActivity extends Activity {

    Button buttonManageMenu;
    Button buttonManageOrders;
    Button buttonManagePayments;
    Button buttonManageUsers;
    Button buttonAdminLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        buttonManageMenu = findViewById(R.id.buttonManageMenu);
        buttonManageOrders = findViewById(R.id.buttonManageOrders);
        buttonManagePayments = findViewById(R.id.buttonManagePayments);
        buttonManageUsers = findViewById(R.id.buttonManageUsers);
        buttonAdminLogout = findViewById(R.id.buttonAdminLogout);

        buttonManageMenu.setOnClickListener(v ->
                openActivity(ManageMenuActivity.class));

        buttonManageOrders.setOnClickListener(v ->
                openActivity(ManageOrdersActivity.class));

        buttonManagePayments.setOnClickListener(v ->
                openActivity(ManagePaymentsActivity.class));

        buttonManageUsers.setOnClickListener(v ->
                openActivity(ManageUsersActivity.class));

        buttonAdminLogout.setOnClickListener(v -> logoutAdmin());
    }

    private void openActivity(Class<?> activityClass) {
        try {
            Intent intent = new Intent(this, activityClass);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Unable to open this page.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void logoutAdmin() {

        getSharedPreferences("CanteenGoPrefs", MODE_PRIVATE)
                .edit()
                .clear()
                .apply();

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
