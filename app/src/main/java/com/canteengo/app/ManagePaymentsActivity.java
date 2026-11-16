package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

public class ManagePaymentsActivity extends Activity {

    private LinearLayout paymentsContainer;
    private DatabaseReference ordersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_payments);

        paymentsContainer = findViewById(R.id.paymentsContainer);
        ordersRef = FirebaseHelper.getOrdersReference();

        loadPayments();
    }

    private void loadPayments() {

        ordersRef.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                paymentsContainer.removeAllViews();

                if (!snapshot.exists()) {
                    addMessage("No payments found.");
                    return;
                }

                for (DataSnapshot userSnapshot : snapshot.getChildren()) {

                    String studentUid = userSnapshot.getKey();

                    for (DataSnapshot orderSnapshot :
                            userSnapshot.getChildren()) {

                        displayPayment(studentUid, orderSnapshot);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                addMessage("Could not load payments: " +
                        error.getMessage());
            }
        });
    }

    private void displayPayment(
            String studentUid,
            DataSnapshot orderSnapshot) {

        String orderId = orderSnapshot.child("orderId")
                .getValue(String.class);

        String paymentMethod = orderSnapshot.child("paymentMethod")
                .getValue(String.class);

        String paymentStatus = orderSnapshot.child("paymentStatus")
                .getValue(String.class);

        Double total = orderSnapshot.child("total")
                .getValue(Double.class);

        TextView details = new TextView(this);

        details.setText(
                "Order ID: " + orderId +
                        "\nStudent UID: " + studentUid +
                        "\nPayment Method: " + paymentMethod +
                        "\nPayment Status: " + paymentStatus +
                        "\nTotal: ₱" +
                        String.format(
                                Locale.getDefault(),
                                "%.2f",
                                total != null ? total : 0.0
                        )
        );

        details.setTextSize(16);
        details.setPadding(12, 16, 12, 12);

        paymentsContainer.addView(details);

        if ("Cash at Pickup".equals(paymentMethod)
                && !"Paid".equals(paymentStatus)) {

            TextView markPaidButton = new TextView(this);

            markPaidButton.setText("MARK AS PAID");
            markPaidButton.setTextSize(14);
            markPaidButton.setTextColor(0xFFFFFFFF);
            markPaidButton.setBackgroundColor(0xFF16834A);
            markPaidButton.setGravity(Gravity.CENTER);
            markPaidButton.setPadding(12, 16, 12, 16);

            paymentsContainer.addView(markPaidButton);

            DatabaseReference orderRef = ordersRef
                    .child(studentUid)
                    .child(orderSnapshot.getKey());

            markPaidButton.setOnClickListener(v -> {

                Map<String, Object> updates = new HashMap<>();
                updates.put("paymentStatus", "Paid");

                orderRef.updateChildren(updates)
                        .addOnSuccessListener(unused ->
                                Toast.makeText(
                                        this,
                                        "Payment marked as paid!",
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
        }

        TextView separator = new TextView(this);
        separator.setText("------------------------------");
        paymentsContainer.addView(separator);
    }

    private void addMessage(String message) {
        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(16);
        paymentsContainer.addView(text);
    }
}