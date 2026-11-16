package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CheckoutActivity extends Activity {

    LinearLayout checkoutItemsContainer;
    TextView textCheckoutTotal;
    RadioGroup radioPaymentMethod;
    Button buttonPlaceOrder;

    DatabaseReference ordersRef;
    DatabaseReference menuRef;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        checkoutItemsContainer =
                findViewById(R.id.checkoutItemsContainer);

        textCheckoutTotal =
                findViewById(R.id.textCheckoutTotal);

        radioPaymentMethod =
                findViewById(R.id.radioPaymentMethod);

        buttonPlaceOrder =
                findViewById(R.id.buttonPlaceOrder);

        ordersRef = FirebaseHelper.getOrdersReference();
        menuRef = FirebaseHelper.getMenuReference();
        mAuth = FirebaseAuth.getInstance();

        displayOrderSummary();

        buttonPlaceOrder.setOnClickListener(v -> placeOrder());
    }

    private void displayOrderSummary() {

        checkoutItemsContainer.removeAllViews();

        for (CartManager.CartItem item : CartManager.items) {

            double subtotal = item.price * item.quantity;

            TextView itemDetails = new TextView(this);

            itemDetails.setText(
                    item.name +
                            "\nQuantity: " + item.quantity +
                            "\nSubtotal: ₱" +
                            String.format(Locale.getDefault(), "%.2f", subtotal)
            );

            itemDetails.setTextSize(16);
            itemDetails.setPadding(12, 16, 12, 16);

            checkoutItemsContainer.addView(itemDetails);
        }

        textCheckoutTotal.setText(
                "Total: ₱" +
                        String.format(
                                Locale.getDefault(),
                                "%.2f",
                                CartManager.getTotal()
                        )
        );
    }

    private void placeOrder() {

        if (CartManager.items.isEmpty()) {
            Toast.makeText(this, "Your cart is empty.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedPayment =
                radioPaymentMethod.getCheckedRadioButtonId();

        if (selectedPayment != R.id.radioCash) {
            Toast.makeText(this,
                    "Online payment is not available yet. Please select Cash at Pickup.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please log in again.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        buttonPlaceOrder.setEnabled(false);

        checkFoodAvailability(user.getUid());
    }

    private void checkFoodAvailability(String uid) {

        menuRef.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                ArrayList<String> unavailableItems = new ArrayList<>();

                for (CartManager.CartItem item : CartManager.items) {

                    DataSnapshot food = snapshot.child(item.itemId);

                    Boolean available = food.child("available")
                            .getValue(Boolean.class);

                    if (!food.exists() || available == null || !available) {
                        unavailableItems.add(item.name);
                    }
                }

                if (!unavailableItems.isEmpty()) {

                    buttonPlaceOrder.setEnabled(true);

                    String message = "These items are unavailable:\n" +
                            android.text.TextUtils.join(", ", unavailableItems) +
                            "\nPlease remove them or wait until they become available.";

                    Toast.makeText(
                            CheckoutActivity.this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();

                    return;
                }

                saveOrder(uid);
            }

            @Override
            public void onCancelled(DatabaseError error) {

                buttonPlaceOrder.setEnabled(true);

                Toast.makeText(
                        CheckoutActivity.this,
                        "Could not verify food availability. Please try again.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void saveOrder(String uid) {

        DatabaseReference orderRef = ordersRef.child(uid).push();

        String orderId = orderRef.getKey();

        if (orderId == null) {
            buttonPlaceOrder.setEnabled(true);

            Toast.makeText(this, "Could not create order.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayList<Map<String, Object>> orderItems = new ArrayList<>();

        for (CartManager.CartItem item : CartManager.items) {

            Map<String, Object> itemData = new HashMap<>();

            itemData.put("itemId", item.itemId);
            itemData.put("name", item.name);
            itemData.put("price", item.price);
            itemData.put("quantity", item.quantity);
            itemData.put("subtotal", item.price * item.quantity);

            orderItems.add(itemData);
        }

        Map<String, Object> order = new HashMap<>();

        order.put("orderId", orderId);
        order.put("userId", uid);
        order.put("items", orderItems);
        order.put("total", CartManager.getTotal());
        order.put("paymentMethod", "Cash at Pickup");
        order.put("paymentStatus", "Unpaid");
        order.put("status", "Pending");
        order.put("createdAt", ServerValue.TIMESTAMP);

        orderRef.setValue(order).addOnCompleteListener(task -> {

            buttonPlaceOrder.setEnabled(true);

            if (task.isSuccessful()) {

                CartManager.clearCart();

                Toast.makeText(this,
                        "Order placed successfully!",
                        Toast.LENGTH_LONG).show();

                finish();

            } else {

                Toast.makeText(this,
                        "Order failed: " +
                                (task.getException() != null
                                        ? task.getException().getMessage()
                                        : "Unknown error."),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
