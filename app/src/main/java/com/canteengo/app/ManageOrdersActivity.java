package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class ManageOrdersActivity extends Activity {

    private LinearLayout adminOrdersContainer;
    private DatabaseReference ordersRef;

    private final String[] orderStatuses = {
            "Pending",
            "Confirmed",
            "Preparing",
            "Ready for Pickup",
            "Completed",
            "Cancelled"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_orders);

        adminOrdersContainer =
                findViewById(R.id.adminOrdersContainer);

        ordersRef = FirebaseHelper.getOrdersReference();

        loadAllOrders();
    }

    private void loadAllOrders() {

        ordersRef.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                adminOrdersContainer.removeAllViews();

                if (!snapshot.exists()) {
                    addMessage("No orders have been placed yet.");
                    return;
                }

                for (DataSnapshot userSnapshot : snapshot.getChildren()) {

                    String studentUid = userSnapshot.getKey();

                    for (DataSnapshot orderSnapshot :
                            userSnapshot.getChildren()) {

                        displayOrder(studentUid, orderSnapshot);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                addMessage("Could not load orders: " +
                        error.getMessage());
            }
        });
    }

    private void displayOrder(
            String studentUid,
            DataSnapshot orderSnapshot) {

        String orderId = orderSnapshot.child("orderId")
                .getValue(String.class);

        String status = orderSnapshot.child("status")
                .getValue(String.class);

        String payment = orderSnapshot.child("paymentMethod")
                .getValue(String.class);

        String paymentStatus = orderSnapshot.child("paymentStatus")
                .getValue(String.class);

        Double total = orderSnapshot.child("total")
                .getValue(Double.class);

        TextView orderDetails = new TextView(this);

        orderDetails.setText(
                "Order ID: " + orderId +
                        "\nStudent UID: " + studentUid +
                        "\nPayment: " + payment +
                        "\nPayment Status: " + paymentStatus +
                        "\nTotal: ₱" + (total != null ? total : 0.0)
        );

        orderDetails.setTextSize(16);
        orderDetails.setPadding(12, 16, 12, 8);

        adminOrdersContainer.addView(orderDetails);

        Spinner statusSpinner = new Spinner(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                orderStatuses
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        statusSpinner.setAdapter(adapter);

        int selectedPosition = 0;

        for (int i = 0; i < orderStatuses.length; i++) {
            if (orderStatuses[i].equals(status)) {
                selectedPosition = i;
                break;
            }
        }

        statusSpinner.setSelection(selectedPosition);

        adminOrdersContainer.addView(statusSpinner);

        TextView updateButton = new TextView(this);

        updateButton.setText("UPDATE ORDER STATUS");
        updateButton.setTextSize(14);
        updateButton.setTextColor(0xFFFFFFFF);
        updateButton.setBackgroundColor(0xFF16834A);
        updateButton.setGravity(Gravity.CENTER);
        updateButton.setPadding(12, 16, 12, 16);

        adminOrdersContainer.addView(updateButton);

        DatabaseReference orderRef = ordersRef
                .child(studentUid)
                .child(orderSnapshot.getKey());

        updateButton.setOnClickListener(v -> {

            String newStatus = statusSpinner
                    .getSelectedItem().toString();

            Map<String, Object> updates = new HashMap<>();
            updates.put("status", newStatus);

            orderRef.updateChildren(updates)
                    .addOnSuccessListener(unused ->
                            Toast.makeText(
                                    this,
                                    "Order status updated!",
                                    Toast.LENGTH_SHORT
                            ).show()
                    )
                    .addOnFailureListener(error ->
                            Toast.makeText(
                                    this,
                                    "Update failed: " +
                                            error.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show()
                    );
        });

        TextView separator = new TextView(this);
        separator.setText("------------------------------");
        adminOrdersContainer.addView(separator);
    }

    private void addMessage(String message) {
        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(16);
        text.setPadding(12, 16, 12, 16);
        adminOrdersContainer.addView(text);
    }
}
