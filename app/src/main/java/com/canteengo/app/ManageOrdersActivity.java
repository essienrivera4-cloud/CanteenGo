package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.*;

public class ManageOrdersActivity extends Activity {

    private LinearLayout adminOrdersContainer;

    private final OkHttpClient client = new OkHttpClient();

    private static final MediaType JSON =
            MediaType.get("application/json; charset=utf-8");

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

        loadAllOrders();
    }

    private void loadAllOrders() {

        adminOrdersContainer.removeAllViews();
        addMessage("Loading orders...");

        Request request = new Request.Builder()
                .url(ApiConfig.BASE_URL + "/api/orders")
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    adminOrdersContainer.removeAllViews();
                    addMessage("Could not connect to the server.");
                });
            }

            @Override
            public void onResponse(Call call, Response response)
                    throws IOException {

                String responseBody = response.body() != null
                        ? response.body().string()
                        : "";

                if (!response.isSuccessful()) {
                    runOnUiThread(() -> {
                        adminOrdersContainer.removeAllViews();
                        addMessage("Could not load orders.");
                    });
                    return;
                }

                try {
                    JSONArray orders = new JSONArray(responseBody);

                    runOnUiThread(() -> {
                        adminOrdersContainer.removeAllViews();

                        if (orders.length() == 0) {
                            addMessage("No orders have been placed yet.");
                            return;
                        }

                        for (int i = 0; i < orders.length(); i++) {
                            try {
                                displayOrder(orders.getJSONObject(i));
                            } catch (Exception e) {
                                addMessage("Could not display an order.");
                            }
                        }
                    });

                } catch (Exception e) {
                    runOnUiThread(() -> {
                        adminOrdersContainer.removeAllViews();
                        addMessage("Invalid order data received.");
                    });
                }
            }
        });
    }

    private void displayOrder(JSONObject order) {

        String orderId = order.optString("orderId", "N/A");
        String studentUid = order.optString("userId", "N/A");
        String status = order.optString("status", "Pending");
        String payment = order.optString("paymentMethod", "N/A");
        String paymentStatus = order.optString("paymentStatus", "Unpaid");
        double total = order.optDouble("total", 0.0);

        TextView orderDetails = new TextView(this);

        orderDetails.setText(
                "Order ID: " + orderId +
                        "\nStudent UID: " + studentUid +
                        "\nPayment: " + payment +
                        "\nPayment Status: " + paymentStatus +
                        "\nTotal: ₱" + String.format("%.2f", total)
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
                android.R.layout.simple_spinner_dropdown_item
        );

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

        updateButton.setOnClickListener(v -> {

            String newStatus = statusSpinner
                    .getSelectedItem().toString();

            updateOrderStatus(orderId, newStatus);
        });

        TextView separator = new TextView(this);
        separator.setText("------------------------------");
        adminOrdersContainer.addView(separator);
    }

    private void updateOrderStatus(String orderId, String newStatus) {

        try {
            JSONObject json = new JSONObject();
            json.put("status", newStatus);

            RequestBody body = RequestBody.create(
                    json.toString(),
                    JSON
            );

            Request request = new Request.Builder()
                    .url(ApiConfig.BASE_URL +
                            "/api/orders/" + orderId + "/status")
                    .put(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() ->
                            Toast.makeText(
                                    ManageOrdersActivity.this,
                                    "Could not update order.",
                                    Toast.LENGTH_SHORT
                            ).show()
                    );
                }

                @Override
                public void onResponse(Call call, Response response)
                        throws IOException {

                    boolean success = response.isSuccessful();

                    runOnUiThread(() -> {
                        Toast.makeText(
                                ManageOrdersActivity.this,
                                success
                                        ? "Order status updated!"
                                        : "Update failed.",
                                Toast.LENGTH_SHORT
                        ).show();

                        if (success) {
                            loadAllOrders();
                        }
                    });

                    response.close();
                }
            });

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Something went wrong.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void addMessage(String message) {
        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(16);
        text.setPadding(12, 16, 12, 16);
        adminOrdersContainer.addView(text);
    }
}