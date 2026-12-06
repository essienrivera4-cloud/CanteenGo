package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Locale;

import okhttp3.*;

public class ManagePaymentsActivity extends Activity {

    private LinearLayout paymentsContainer;
    private OkHttpClient client;

    private static final MediaType JSON =
            MediaType.get("application/json; charset=utf-8");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_payments);

        paymentsContainer = findViewById(R.id.paymentsContainer);
        client = new OkHttpClient();

        loadPayments();
    }

    private void loadPayments() {

        Request request = new Request.Builder()
                .url(ApiConfig.BASE_URL + "/api/orders")
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        addMessage("Could not connect to the server."));
            }

            @Override
            public void onResponse(Call call, Response response)
                    throws IOException {

                if (!response.isSuccessful()) {
                    int code = response.code();
                    response.close();

                    runOnUiThread(() ->
                            addMessage("Failed to load payments. Server error: "
                                    + code));
                    return;
                }

                String responseData = response.body() != null
                        ? response.body().string()
                        : "[]";

                response.close();

                try {
                    JSONArray orders = new JSONArray(responseData);

                    runOnUiThread(() -> displayPayments(orders));

                } catch (Exception e) {
                    runOnUiThread(() ->
                            addMessage("Error reading payment information."));
                }
            }
        });
    }

    private void displayPayments(JSONArray orders) {

        paymentsContainer.removeAllViews();

        if (orders.length() == 0) {
            addMessage("No payments found.");
            return;
        }

        for (int i = 0; i < orders.length(); i++) {

            try {
                JSONObject order = orders.getJSONObject(i);

                String orderId = order.optString("orderId", "N/A");
                String studentUid = order.optString("userId", "N/A");
                String paymentMethod =
                        order.optString("paymentMethod", "N/A");
                String paymentStatus =
                        order.optString("paymentStatus", "Unpaid");

                double total = order.optDouble("total", 0.0);

                displayPayment(
                        orderId,
                        studentUid,
                        paymentMethod,
                        paymentStatus,
                        total
                );

            } catch (Exception e) {
                addMessage("Could not display one payment record.");
            }
        }
    }

    private void displayPayment(
            String orderId,
            String studentUid,
            String paymentMethod,
            String paymentStatus,
            double total) {

        TextView details = new TextView(this);

        details.setText(
                "Order ID: " + orderId +
                        "\nStudent UID: " + studentUid +
                        "\nPayment Method: " + paymentMethod +
                        "\nPayment Status: " + paymentStatus +
                        "\nTotal: ₱" +
                        String.format(Locale.getDefault(), "%.2f", total)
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
            markPaidButton.setClickable(true);
            markPaidButton.setFocusable(true);

            paymentsContainer.addView(markPaidButton);

            markPaidButton.setOnClickListener(v -> {
                markPaidButton.setEnabled(false);
                markPaidButton.setText("UPDATING...");

                updatePaymentStatus(orderId, markPaidButton);
            });
        }

        TextView separator = new TextView(this);
        separator.setText("--------------------------------");
        separator.setGravity(Gravity.CENTER);

        paymentsContainer.addView(separator);
    }

    private void updatePaymentStatus(
            String orderId,
            TextView markPaidButton) {

        try {
            JSONObject json = new JSONObject();
            json.put("paymentStatus", "Paid");

            RequestBody body = RequestBody.create(
                    json.toString(),
                    JSON
            );

            Request request = new Request.Builder()
                    .url(ApiConfig.BASE_URL
                            + "/api/orders/" + orderId
                            + "/payment-status")
                    .put(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> {
                        markPaidButton.setEnabled(true);
                        markPaidButton.setText("MARK AS PAID");

                        Toast.makeText(
                                ManagePaymentsActivity.this,
                                "Could not connect to the server.",
                                Toast.LENGTH_LONG
                        ).show();
                    });
                }

                @Override
                public void onResponse(Call call, Response response)
                        throws IOException {

                    boolean successful = response.isSuccessful();
                    String message = response.body() != null
                            ? response.body().string()
                            : "";

                    response.close();

                    runOnUiThread(() -> {
                        if (successful) {
                            Toast.makeText(
                                    ManagePaymentsActivity.this,
                                    "Payment marked as paid!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadPayments();

                        } else {
                            markPaidButton.setEnabled(true);
                            markPaidButton.setText("MARK AS PAID");

                            Toast.makeText(
                                    ManagePaymentsActivity.this,
                                    "Payment update failed: " + message,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });
                }
            });

        } catch (Exception e) {
            markPaidButton.setEnabled(true);
            markPaidButton.setText("MARK AS PAID");

            Toast.makeText(
                    this,
                    "Error updating payment.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void addMessage(String message) {

        paymentsContainer.removeAllViews();

        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(16);
        text.setPadding(12, 16, 12, 16);

        paymentsContainer.addView(text);
    }
}
