
package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class CheckoutActivity extends Activity {

    LinearLayout checkoutItemsContainer;
    TextView textCheckoutTotal;
    RadioGroup radioPaymentMethod;
    Button buttonPlaceOrder;

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    private static final MediaType JSON =
            MediaType.get("application/json; charset=utf-8");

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
                            String.format(
                                    Locale.getDefault(),
                                    "%.2f",
                                    subtotal
                            )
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
            Toast.makeText(this,
                    "Your cart is empty.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedPayment =
                radioPaymentMethod.getCheckedRadioButtonId();

        if (selectedPayment != R.id.radioCash) {
            Toast.makeText(this,
                    "Please select Cash at Pickup.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        // Retrieve the logged-in MongoDB user ID
        String uid = getSharedPreferences(
                "CanteenGoPrefs",
                MODE_PRIVATE
        ).getString("uid", "");

        if (uid.isEmpty()) {
            Toast.makeText(this,
                    "Please log in again.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        buttonPlaceOrder.setEnabled(false);

        try {

            JSONObject order = new JSONObject();
            JSONArray orderItems = new JSONArray();

            order.put("userId", uid);

            for (CartManager.CartItem item : CartManager.items) {

                JSONObject itemData = new JSONObject();

                itemData.put("itemId", item.itemId);
                itemData.put("quantity", item.quantity);

                orderItems.put(itemData);
            }

            order.put("items", orderItems);

            order.put("paymentMethod", "Cash at Pickup");

            RequestBody body = RequestBody.create(
                    order.toString(),
                    JSON
            );

            Request request = new Request.Builder()
                    .url(ApiConfig.BASE_URL + "/api/orders")
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {

                    runOnUiThread(() -> {
                        buttonPlaceOrder.setEnabled(true);

                        Toast.makeText(
                                CheckoutActivity.this,
                                "Connection error: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });
                }

                @Override
                public void onResponse(Call call, Response response)
                        throws IOException {

                    String responseBody = response.body() != null
                            ? response.body().string()
                            : "";

                    boolean successful = response.isSuccessful();
                    String message = "Order failed.";

                    try {
                        JSONObject result = new JSONObject(responseBody);

                        if (successful) {
                            message = "Order placed successfully!";
                        } else {
                            message = result.optString(
                                    "message",
                                    "Could not place your order."
                            );
                        }

                    } catch (Exception e) {
                        if (successful) {
                            message = "Order placed successfully!";
                        }
                    }

                    final String finalMessage = message;

                    runOnUiThread(() -> {

                        buttonPlaceOrder.setEnabled(true);

                        Toast.makeText(
                                CheckoutActivity.this,
                                finalMessage,
                                Toast.LENGTH_LONG
                        ).show();

                        if (successful) {
                            CartManager.clearCart();
                            finish();
                        }
                    });

                    response.close();
                }
            });

        } catch (Exception e) {

            buttonPlaceOrder.setEnabled(true);

            Toast.makeText(this,
                    "Unable to prepare order: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }
}
