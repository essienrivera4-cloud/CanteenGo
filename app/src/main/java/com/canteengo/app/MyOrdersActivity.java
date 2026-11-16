package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DatabaseError;

import java.util.Locale;

public class MyOrdersActivity extends Activity {

    private LinearLayout ordersContainer;
    private DatabaseReference ordersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_orders);

        ordersContainer = findViewById(R.id.ordersContainer);

        String uid = FirebaseAuth.getInstance()
                .getCurrentUser().getUid();

        ordersRef = FirebaseHelper.getOrdersReference().child(uid);

        loadOrders();
    }

    private void loadOrders() {

        ordersRef.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                ordersContainer.removeAllViews();

                if (!snapshot.exists()) {
                    addMessage("You have no orders yet.");
                    return;
                }

                for (DataSnapshot orderSnapshot : snapshot.getChildren()) {

                    String orderId = orderSnapshot.child("orderId")
                            .getValue(String.class);

                    String status = orderSnapshot.child("status")
                            .getValue(String.class);

                    String payment = orderSnapshot.child("paymentMethod")
                            .getValue(String.class);

                    Double total = orderSnapshot.child("total")
                            .getValue(Double.class);

                    TextView orderDetails = new TextView(
                            MyOrdersActivity.this);

                    orderDetails.setText(
                            "Order ID: " + orderId +
                                    "\nStatus: " + status +
                                    "\nPayment: " + payment +
                                    "\nTotal: ₱" +
                                    String.format(
                                            Locale.getDefault(),
                                            "%.2f",
                                            total != null ? total : 0.0
                                    )
                    );

                    orderDetails.setTextSize(16);
                    orderDetails.setPadding(16, 20, 16, 20);

                    ordersContainer.addView(orderDetails);

                    TextView separator = new TextView(
                            MyOrdersActivity.this);

                    separator.setText("------------------------------");
                    ordersContainer.addView(separator);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                addMessage("Could not load orders: " +
                        error.getMessage());
            }
        });
    }

    private void addMessage(String message) {
        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(16);
        text.setPadding(12, 16, 12, 16);
        ordersContainer.addView(text);
    }
}