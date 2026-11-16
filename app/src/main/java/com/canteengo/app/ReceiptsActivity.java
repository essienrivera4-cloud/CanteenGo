package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReceiptsActivity extends Activity {

    private LinearLayout receiptsContainer;
    private DatabaseReference ordersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipts);

        receiptsContainer = findViewById(R.id.receiptsContainer);

        String uid = FirebaseAuth.getInstance()
                .getCurrentUser().getUid();

        ordersRef = FirebaseHelper.getOrdersReference().child(uid);

        loadReceipts();
    }

    private void loadReceipts() {

        ordersRef.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                receiptsContainer.removeAllViews();

                boolean hasReceipts = false;

                for (DataSnapshot order : snapshot.getChildren()) {

                    String paymentStatus = order.child("paymentStatus")
                            .getValue(String.class);

                    if (!"Paid".equals(paymentStatus)) {
                        continue;
                    }

                    hasReceipts = true;

                    String orderId = order.child("orderId")
                            .getValue(String.class);

                    String paymentMethod = order.child("paymentMethod")
                            .getValue(String.class);

                    Object totalValue = order.child("total").getValue();

                    double total = totalValue instanceof Number
                            ? ((Number) totalValue).doubleValue() : 0.0;

                    Object timestamp = order.child("createdAt").getValue();

                    String date = "Date unavailable";

                    if (timestamp instanceof Number) {
                        SimpleDateFormat formatter =
                                new SimpleDateFormat(
                                        "MMM dd, yyyy - hh:mm a",
                                        Locale.getDefault()
                                );

                        date = formatter.format(
                                new Date(((Number) timestamp).longValue())
                        );
                    }

                    TextView receipt = new TextView(ReceiptsActivity.this);
                    StringBuilder details = new StringBuilder();

                    details.append("CANTEENGO RECEIPT\n");
                    details.append("Order ID: ").append(orderId);
                    details.append("\nDate: ").append(date);
                    details.append("\nPayment Method: ")
                            .append(paymentMethod);
                    details.append("\nPayment Status: PAID");
                    details.append("\n\nORDER ITEMS:\n");

                    for (DataSnapshot item :
                            order.child("items").getChildren()) {

                        String name = item.child("name")
                                .getValue(String.class);

                        Object quantity = item.child("quantity").getValue();
                        Object subtotal = item.child("subtotal").getValue();

                        int itemQuantity = quantity instanceof Number
                                ? ((Number) quantity).intValue() : 0;

                        double itemSubtotal = subtotal instanceof Number
                                ? ((Number) subtotal).doubleValue() : 0.0;

                        details.append(name)
                                .append(" x")
                                .append(itemQuantity)
                                .append(" - ₱")
                                .append(String.format(
                                        Locale.getDefault(),
                                        "%.2f",
                                        itemSubtotal
                                ))
                                .append("\n");
                    }

                    details.append("\nTOTAL: ₱")
                            .append(String.format(
                                    Locale.getDefault(),
                                    "%.2f",
                                    total
                            ));

                    receipt.setText(details.toString());
                    receipt.setTextSize(16);
                    receipt.setPadding(20, 20, 20, 20);
                    receipt.setBackgroundColor(0xFFF2F2F2);

                    receiptsContainer.addView(receipt);

                    TextView separator = new TextView(ReceiptsActivity.this);
                    separator.setText("\n------------------------------\n");
                    receiptsContainer.addView(separator);
                }

                if (!hasReceipts) {
                    addMessage("No paid receipts available yet.");
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                addMessage("Could not load receipts: " +
                        error.getMessage());
            }
        });
    }

    private void addMessage(String message) {
        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(16);
        text.setPadding(12, 16, 12, 16);
        receiptsContainer.addView(text);
    }
}
