package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import java.util.Locale;

public class CartActivity extends Activity {

    LinearLayout cartItemsContainer;
    TextView textCartTotal;
    Button buttonCheckout;
    Button buttonClearCart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartItemsContainer = findViewById(R.id.cartItemsContainer);
        textCartTotal = findViewById(R.id.textCartTotal);
        buttonCheckout = findViewById(R.id.buttonCheckout);
        buttonClearCart = findViewById(R.id.buttonClearCart);

        displayCart();

        buttonClearCart.setOnClickListener(v -> {
            if (CartManager.items.isEmpty()) {
                Toast.makeText(this, "Your cart is already empty.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            CartManager.clearCart();
            displayCart();

            Toast.makeText(this, "Cart cleared.",
                    Toast.LENGTH_SHORT).show();
        });

        buttonCheckout.setOnClickListener(v -> {
            if (CartManager.items.isEmpty()) {
                Toast.makeText(this, "Your cart is empty.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(
                    CartActivity.this,
                    CheckoutActivity.class
            );

            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (cartItemsContainer != null) {
            displayCart();
        }
    }

    private void displayCart() {

        cartItemsContainer.removeAllViews();

        if (CartManager.items.isEmpty()) {

            TextView emptyMessage = new TextView(this);
            emptyMessage.setText("Your cart is empty.");
            emptyMessage.setTextSize(16);
            emptyMessage.setPadding(12, 20, 12, 20);

            cartItemsContainer.addView(emptyMessage);

        } else {

            for (CartManager.CartItem item : new java.util.ArrayList<>(CartManager.items)) {

                LinearLayout itemLayout = new LinearLayout(this);
                itemLayout.setOrientation(LinearLayout.VERTICAL);
                itemLayout.setPadding(12, 16, 12, 16);
                itemLayout.setBackgroundColor(Color.WHITE);

                TextView itemDetails = new TextView(this);

                double subtotal = item.price * item.quantity;

                itemDetails.setText(
                        item.name +
                                "\nPrice: ₱" + String.format(Locale.getDefault(), "%.2f", item.price) +
                                "\nQuantity: " + item.quantity +
                                "\nSubtotal: ₱" + String.format(Locale.getDefault(), "%.2f", subtotal)
                );

                itemDetails.setTextSize(16);
                itemDetails.setTextColor(Color.BLACK);

                itemLayout.addView(itemDetails);

                LinearLayout controls = new LinearLayout(this);
                controls.setOrientation(LinearLayout.HORIZONTAL);
                controls.setGravity(Gravity.CENTER_VERTICAL);

                Button decreaseButton = new Button(this);
                decreaseButton.setText("-");

                Button increaseButton = new Button(this);
                increaseButton.setText("+");

                Button removeButton = new Button(this);
                removeButton.setText("Remove");

                controls.addView(decreaseButton);
                controls.addView(increaseButton);
                controls.addView(removeButton);

                itemLayout.addView(controls);

                decreaseButton.setOnClickListener(v -> {
                    CartManager.decreaseQuantity(item);
                    displayCart();
                });

                increaseButton.setOnClickListener(v -> {
                    CartManager.increaseQuantity(item);
                    displayCart();
                });

                removeButton.setOnClickListener(v -> {
                    CartManager.removeItem(item);
                    displayCart();

                    Toast.makeText(this, "Item removed.",
                            Toast.LENGTH_SHORT).show();
                });

                cartItemsContainer.addView(itemLayout);
            }
        }

        textCartTotal.setText(
                "Total: ₱" + String.format(
                        Locale.getDefault(),
                        "%.2f",
                        CartManager.getTotal()
                )
        );
    }
}