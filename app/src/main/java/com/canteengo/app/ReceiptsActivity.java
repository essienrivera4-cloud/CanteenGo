package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import okhttp3.*;

public class ReceiptsActivity extends Activity {

    private LinearLayout receiptsContainer;
    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipts);

        receiptsContainer = findViewById(R.id.receiptsContainer);

        String uid = getSharedPreferences("CanteenGoPrefs", MODE_PRIVATE)
                .getString("uid", null);

        if (uid == null || uid.isEmpty()) {
            addMessage("Please log in again.");
            return;
        }

        loadReceipts(uid);
    }

    private void loadReceipts(String uid) {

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
                            addMessage("Could not load receipts.")
                    );
                    return;
                }

                String result = response.body() != null
                        ? response.body().string()
                        : "[]";

                response.close();

                try {
                    JSONArray orders = new JSONArray(result);

                    runOnUiThread(() -> displayReceipts(orders));

                } catch (Exception e) {
                    runOnUiThread(() ->
                            addMessage("Error reading receipts.")
                    );
                }
            }
        });
    }

    private void displayReceipts(JSONArray orders) {

        receiptsContainer.removeAllViews();

        boolean hasReceipts = false;

        for (int i = 0; i < orders.length(); i++) {

            try {
                JSONObject order = orders.getJSONObject(i);

                String paymentStatus =
                        order.optString("paymentStatus", "");

                if (!"Paid".equalsIgnoreCase(paymentStatus)) {
                    continue;
                }

                hasReceipts = true;

                String orderId = order.optString("orderId", "N/A");
                String paymentMethod =
                        order.optString("paymentMethod", "N/A");

                double total = order.optDouble("total", 0.0);

                String date = "Date unavailable";
                Object createdAt = order.opt("createdAt");

                if (createdAt instanceof Number) {
                    date = new SimpleDateFormat(
                            "MMM dd, yyyy - hh:mm a",
                            Locale.getDefault()
                    ).format(new Date(
                            ((Number) createdAt).longValue()
                    ));
                } else if (createdAt instanceof String) {
                    date = (String) createdAt;
                }

                StringBuilder details = new StringBuilder();

                details.append("CANTEENGO RECEIPT\n");
                details.append("Order ID: ").append(orderId);
                details.append("\nDate: ").append(date);
                details.append("\nPayment Method: ")
                        .append(paymentMethod);
                details.append("\nPayment Status: PAID");
                details.append("\n\nORDER ITEMS:\n");

                JSONArray items = order.optJSONArray("items");

                if (items != null) {
                    for (int j = 0; j < items.length(); j++) {

                        JSONObject item = items.getJSONObject(j);

                        String name = item.optString("name", "Food item");
                        int quantity = item.optInt("quantity", 0);
                        double subtotal = item.optDouble("subtotal", 0.0);

                        details.append(name)
                                .append(" x")
                                .append(quantity)
                                .append(" - ₱")
                                .append(String.format(
                                        Locale.getDefault(),
                                        "%.2f",
                                        subtotal
                                ))
                                .append("\n");
                    }
                }

                details.append("\nTOTAL: ₱")
                        .append(String.format(
                                Locale.getDefault(),
                                "%.2f",
                                total
                        ));

                TextView receipt = new TextView(this);
                receipt.setText(details.toString());
                receipt.setTextSize(16);
                receipt.setPadding(20, 20, 20, 20);
                receipt.setBackgroundColor(0xFFF2F2F2);

                receiptsContainer.addView(receipt);

                TextView separator = new TextView(this);
                separator.setText("\n------------------------------\n");

                receiptsContainer.addView(separator);

            } catch (Exception e) {
                // Skip an order that cannot be displayed.
            }
        }

        if (!hasReceipts) {
            addMessage("No paid receipts available yet.");
        }
    }

    private void addMessage(String message) {

        receiptsContainer.removeAllViews();

        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(16);
        text.setPadding(12, 16, 12, 16);

        receiptsContainer.addView(text);
    }
}
