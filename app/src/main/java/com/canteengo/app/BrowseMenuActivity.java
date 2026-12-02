package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.graphics.Color;
import android.view.ViewGroup;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class BrowseMenuActivity extends Activity {

    private LinearLayout studentFoodList;
    private Button buttonViewCart;
    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse_menu);

        studentFoodList = findViewById(R.id.studentFoodList);
        buttonViewCart = findViewById(R.id.buttonViewCart);

        buttonViewCart.setOnClickListener(v -> {
            Intent intent = new Intent(
                    BrowseMenuActivity.this,
                    CartActivity.class
            );
            startActivity(intent);
        });

        loadFoodItems();
    }

    private void loadFoodItems() {

        studentFoodList.removeAllViews();
        addMessage("Loading menu...");

        Request request = new Request.Builder()
                .url(ApiConfig.BASE_URL + "/api/menu")
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    studentFoodList.removeAllViews();
                    addMessage("Could not connect to the menu. Please try again.");
                });
            }

            @Override
            public void onResponse(Call call, Response response)
                    throws IOException {

                if (!response.isSuccessful()) {
                    runOnUiThread(() -> {
                        studentFoodList.removeAllViews();
                        addMessage("Unable to load menu. Please try again.");
                    });
                    response.close();
                    return;
                }

                String responseData = response.body() != null
                        ? response.body().string() : "[]";

                response.close();

                try {
                    JSONArray menuArray = new JSONArray(responseData);

                    runOnUiThread(() -> {
                        studentFoodList.removeAllViews();

                        if (menuArray.length() == 0) {
                            addMessage("No food items available yet.");
                            return;
                        }

                        for (int i = 0; i < menuArray.length(); i++) {
                            try {
                                JSONObject food = menuArray.getJSONObject(i);

                                String itemId = food.optString("itemId", "");
                                String name = food.optString("name", "");
                                String description =
                                        food.optString("description", "");

                                double price = food.optDouble("price", 0.0);

                                boolean available =
                                        food.optBoolean("available", true);

                                if (itemId.isEmpty() || name.isEmpty()) {
                                    continue;
                                }

                                addFoodItem(
                                        itemId,
                                        name,
                                        description,
                                        price,
                                        available
                                );

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                        if (studentFoodList.getChildCount() == 0) {
                            addMessage("No valid food items found.");
                        }
                    });

                } catch (Exception e) {
                    runOnUiThread(() -> {
                        studentFoodList.removeAllViews();
                        addMessage("There was a problem reading the menu.");
                    });
                }
            }
        });
    }

    private void addFoodItem(
            String itemId,
            String name,
            String description,
            double price,
            boolean available) {

        TextView foodDetails = new TextView(this);

        foodDetails.setText(
                name + "\n" +
                        description +
                        "\nPrice: ₱" + String.format("%.2f", price) +
                        "\nStatus: " + (available ? "AVAILABLE" : "SOLD OUT")
        );

        foodDetails.setTextSize(17);
        foodDetails.setTextColor(Color.BLACK);
        foodDetails.setPadding(16, 20, 16, 12);

        Button addButton = new Button(this);

        if (available) {
            addButton.setText("Add to Cart");
            addButton.setEnabled(true);

            addButton.setOnClickListener(v -> {
                CartManager.addItem(itemId, name, price);

                Toast.makeText(
                        BrowseMenuActivity.this,
                        name + " added to cart!",
                        Toast.LENGTH_SHORT
                ).show();
            });

        } else {
            addButton.setText("SOLD OUT");
            addButton.setEnabled(false);
        }

        studentFoodList.addView(foodDetails);
        studentFoodList.addView(addButton);
    }

    private void addMessage(String message) {
        TextView textView = new TextView(this);
        textView.setText(message);
        textView.setTextSize(16);
        textView.setTextColor(Color.BLACK);
        textView.setPadding(12, 20, 12, 20);

        studentFoodList.addView(textView);
    }
}