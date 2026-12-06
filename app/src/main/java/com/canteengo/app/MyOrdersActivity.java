package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Locale;

import okhttp3.*;

public class MyOrdersActivity extends Activity {

    private LinearLayout ordersContainer;
    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_orders);

        ordersContainer = findViewById(R.id.ordersContainer);

        String uid = getSharedPreferences("CanteenGoPrefs", MODE_PRIVATE)
                .getString("uid", null);

        if (uid == null || uid.isEmpty()) {
            Toast.makeText(this, "Please log in again.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadOrders(uid);
    }

    private void loadOrders(String uid) {

        String url = ApiConfig.BASE_URL + "/api/orders/" + uid;

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        addMessage("Could not connect to the server.")
                );
            }

            @Override
            public void onResponse(Call call, Response response)
                    throws IOException {

                if (!response.isSuccessful()) {
                    response.close();

                    runOnUiThread(() ->
                            addMessage("Could not load your orders.")
                    );
                    return;
                }

                String result = response.body() != null
                        ? response.body().string()
                        : "[]";

                response.close();

                try {
                    JSONArray orders = new JSONArray(result);

                    runOnUiThread(() -> displayOrders(orders));

                } catch (Exception e) {
                    runOnUiThread(() ->
                            addMessage("Error reading orders.")
                    );
                }
            }
        });
    }

    private void displayOrders(JSONArray orders) {

        ordersContainer.removeAllViews();

        if (orders.length() == 0) {
            addMessage("You have no orders yet.");
            return;
        }

        for (int i = 0; i < orders.length(); i++) {

            try {
                JSONObject order = orders.getJSONObject(i);

                String orderId = order.optString("orderId", "N/A");
                String status = order.optString("status", "N/A");
                String payment = order.optString("paymentMethod", "N/A");
                double total = order.optDouble("total", 0.0);

                TextView orderDetails = new TextView(this);

                orderDetails.setText(
                        "Order ID: " + orderId +
                                "\nStatus: " + status +
                                "\nPayment: " + payment +
                                "\nTotal: ₱" +
                                String.format(Locale.getDefault(), "%.2f", total)
                );

                orderDetails.setTextSize(16);
                orderDetails.setPadding(16, 20, 16, 20);

                ordersContainer.addView(orderDetails);

                TextView separator = new TextView(this);
                separator.setText("------------------------------");

                ordersContainer.addView(separator);

            } catch (Exception e) {
                addMessage("Unable to display an order.");
            }
        }
    }

    private void addMessage(String message) {

        ordersContainer.removeAllViews();

        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(16);
        text.setPadding(12, 16, 12, 16);

        ordersContainer.addView(text);
    }
}
