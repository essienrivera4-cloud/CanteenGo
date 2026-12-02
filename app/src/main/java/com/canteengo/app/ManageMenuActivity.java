
package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ManageMenuActivity extends Activity {

    private EditText editFoodName, editFoodDescription, editFoodPrice;
    private Button buttonAddFood;
    private LinearLayout foodListContainer;

    private final OkHttpClient client = new OkHttpClient();

    private static final MediaType JSON =
            MediaType.parse("application/json; charset=utf-8");

    private final String MENU_URL = ApiConfig.BASE_URL + "/api/menu";

    private String editingItemId = null;
    private boolean editingItemAvailable = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_menu);

        editFoodName = findViewById(R.id.editFoodName);
        editFoodDescription = findViewById(R.id.editFoodDescription);
        editFoodPrice = findViewById(R.id.editFoodPrice);
        buttonAddFood = findViewById(R.id.buttonAddFood);
        foodListContainer = findViewById(R.id.foodListContainer);

        buttonAddFood.setOnClickListener(v -> {
            if (editingItemId == null) {
                addFoodItem();
            } else {
                updateFoodItem();
            }
        });

        loadFoodItems();
    }

    // ADD FOOD
    private void addFoodItem() {

        String name = editFoodName.getText().toString().trim();
        String description = editFoodDescription.getText().toString().trim();
        String priceText = editFoodPrice.getText().toString().trim();

        if (!validateFields(name, description, priceText)) return;

        try {
            JSONObject food = new JSONObject();
            food.put("name", name);
            food.put("description", description);
            food.put("price", Double.parseDouble(priceText));
            food.put("available", true);

            sendRequest("POST", MENU_URL, food, "Food item added!");

        } catch (Exception e) {
            showToast("Could not prepare food item.");
        }
    }

    // UPDATE FOOD
    private void updateFoodItem() {

        String name = editFoodName.getText().toString().trim();
        String description = editFoodDescription.getText().toString().trim();
        String priceText = editFoodPrice.getText().toString().trim();

        if (!validateFields(name, description, priceText)) return;

        try {
            JSONObject food = new JSONObject();
            food.put("name", name);
            food.put("description", description);
            food.put("price", Double.parseDouble(priceText));
            food.put("available", editingItemAvailable);

            sendRequest(
                    "PUT",
                    MENU_URL + "/" + editingItemId,
                    food,
                    "Food item updated!"
            );

        } catch (Exception e) {
            showToast("Could not prepare food item.");
        }
    }

    // LOAD FOOD ITEMS
    private void loadFoodItems() {

        Request request = new Request.Builder()
                .url(MENU_URL)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                showToast("Could not connect to the server.");
            }

            @Override
            public void onResponse(Call call, Response response)
                    throws IOException {

                try (Response res = response) {

                    if (!res.isSuccessful()) {
                        showToast("Failed to load food items.");
                        return;
                    }

                    String result = res.body().string();
                    JSONArray foodArray = new JSONArray(result);

                    runOnUiThread(() -> {
                        try {
                            displayFoodItems(foodArray);
                        } catch (Exception e) {
                            showToast("Could not display food items.");
                        }
                    });
                } catch (Exception e) {
                    showToast("Invalid menu response.");
                }
            }
        });
    }

    // DISPLAY FOOD ITEMS
    private void displayFoodItems(JSONArray foodArray)
            throws Exception {

        foodListContainer.removeAllViews();

        for (int i = 0; i < foodArray.length(); i++) {

            JSONObject food = foodArray.getJSONObject(i);

            String itemId = food.optString("itemId", "");
            String name = food.optString("name", "");
            String description = food.optString("description", "");
            double price = food.optDouble("price", 0);
            boolean available = food.optBoolean("available", true);

            if (itemId.isEmpty() || name.isEmpty()) continue;

            TextView foodDetails =
                    new TextView(ManageMenuActivity.this);

            foodDetails.setText(
                    name + "\n" +
                            description + "\n" +
                            "Price: ₱" + String.format("%.2f", price) +
                            "\nStatus: " +
                            (available ? "Available" : "Sold Out")
            );

            foodDetails.setTextSize(16);
            foodDetails.setPadding(12, 16, 12, 8);

            Button editButton =
                    new Button(ManageMenuActivity.this);

            editButton.setText("Edit");

            editButton.setOnClickListener(v ->
                    editFoodItem(
                            itemId, name, description,
                            price, available
                    )
            );

            Button availabilityButton =
                    new Button(ManageMenuActivity.this);

            availabilityButton.setText(
                    available ? "Mark as Sold Out" : "Mark as Available"
            );

            availabilityButton.setOnClickListener(v ->
                    changeAvailability(
                            itemId, name, description,
                            price, available
                    )
            );

            Button deleteButton =
                    new Button(ManageMenuActivity.this);

            deleteButton.setText("Delete");

            deleteButton.setOnClickListener(v ->
                    deleteFoodItem(itemId)
            );

            foodListContainer.addView(foodDetails);
            foodListContainer.addView(editButton);
            foodListContainer.addView(availabilityButton);
            foodListContainer.addView(deleteButton);
        }
    }

    // EDIT FOOD DETAILS
    private void editFoodItem(
            String itemId,
            String name,
            String description,
            double price,
            boolean available) {

        editingItemId = itemId;
        editingItemAvailable = available;

        editFoodName.setText(name);
        editFoodDescription.setText(description);
        editFoodPrice.setText(String.valueOf(price));

        buttonAddFood.setText("Save Changes");
    }

    // CHANGE AVAILABILITY
    private void changeAvailability(
            String itemId,
            String name,
            String description,
            double price,
            boolean currentlyAvailable) {

        try {
            JSONObject food = new JSONObject();

            food.put("name", name);
            food.put("description", description);
            food.put("price", price);
            food.put("available", !currentlyAvailable);

            sendRequest(
                    "PUT",
                    MENU_URL + "/" + itemId,
                    food,
                    currentlyAvailable
                            ? "Food is now Sold Out."
                            : "Food is now Available."
            );

        } catch (Exception e) {
            showToast("Could not update availability.");
        }
    }

    // DELETE FOOD
    private void deleteFoodItem(String itemId) {

        sendRequest(
                "DELETE",
                MENU_URL + "/" + itemId,
                null,
                "Food item deleted!"
        );
    }

    // SEND API REQUEST
    private void sendRequest(
            String method,
            String url,
            JSONObject data,
            String successMessage) {

        Request.Builder builder = new Request.Builder()
                .url(url);

        if ("POST".equals(method) || "PUT".equals(method)) {

            RequestBody body = RequestBody.create(
                    JSON,
                    data.toString()
            );

            if ("POST".equals(method)) {
                builder.post(body);
            } else {
                builder.put(body);
            }

        } else if ("DELETE".equals(method)) {
            builder.delete();
        }

        buttonAddFood.setEnabled(false);

        client.newCall(builder.build()).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {

                runOnUiThread(() -> {
                    buttonAddFood.setEnabled(true);
                    showToast("Server connection failed.");
                });
            }

            @Override
            public void onResponse(Call call, Response response)
                    throws IOException {

                try (Response res = response) {

                    runOnUiThread(() -> {
                        buttonAddFood.setEnabled(true);

                        if (res.isSuccessful()) {
                            clearFields();
                            showToast(successMessage);
                            loadFoodItems();
                        } else {
                            showToast("Request failed. Check your backend.");
                        }
                    });
                }
            }
        });
    }

    // VALIDATE INPUTS
    private boolean validateFields(
            String name,
            String description,
            String priceText) {

        if (name.isEmpty() || description.isEmpty() || priceText.isEmpty()) {
            showToast("Please complete all fields.");
            return false;
        }

        try {
            double price = Double.parseDouble(priceText);

            if (price <= 0) {
                showToast("Enter a valid price.");
                return false;
            }

        } catch (NumberFormatException e) {
            showToast("Invalid food price.");
            return false;
        }

        return true;
    }

    // CLEAR INPUTS
    private void clearFields() {

        editFoodName.setText("");
        editFoodDescription.setText("");
        editFoodPrice.setText("");

        editingItemId = null;
        editingItemAvailable = true;

        buttonAddFood.setText("Add Food");
    }

    private void showToast(String message) {
        runOnUiThread(() ->
                Toast.makeText(
                        ManageMenuActivity.this,
                        message,
                        Toast.LENGTH_SHORT
                ).show()
        );
    }
}
