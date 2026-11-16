package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class ManageMenuActivity extends Activity {

    EditText editFoodName, editFoodDescription, editFoodPrice;
    Button buttonAddFood;
    LinearLayout foodListContainer;

    DatabaseReference menuRef;
    String editingItemId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_menu);

        menuRef = FirebaseHelper.getMenuReference();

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

    private void addFoodItem() {

        String name = editFoodName.getText().toString().trim();
        String description = editFoodDescription.getText().toString().trim();
        String priceText = editFoodPrice.getText().toString().trim();

        if (!validateFields(name, description, priceText)) return;

        double price = Double.parseDouble(priceText);
        String itemId = menuRef.push().getKey();

        if (itemId == null) {
            Toast.makeText(this, "Could not create food item.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> foodItem = new HashMap<>();
        foodItem.put("itemId", itemId);
        foodItem.put("name", name);
        foodItem.put("description", description);
        foodItem.put("price", price);
        foodItem.put("available", true);
        foodItem.put("createdAt", ServerValue.TIMESTAMP);

        buttonAddFood.setEnabled(false);

        menuRef.child(itemId).setValue(foodItem)
                .addOnCompleteListener(task -> {
                    buttonAddFood.setEnabled(true);

                    if (task.isSuccessful()) {
                        clearFields();
                        Toast.makeText(this, "Food item added!",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to add food item.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void updateFoodItem() {

        String name = editFoodName.getText().toString().trim();
        String description = editFoodDescription.getText().toString().trim();
        String priceText = editFoodPrice.getText().toString().trim();

        if (!validateFields(name, description, priceText)) return;

        double price = Double.parseDouble(priceText);

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("description", description);
        updates.put("price", price);

        buttonAddFood.setEnabled(false);

        menuRef.child(editingItemId).updateChildren(updates)
                .addOnCompleteListener(task -> {
                    buttonAddFood.setEnabled(true);

                    if (task.isSuccessful()) {
                        clearFields();
                        Toast.makeText(this, "Food item updated!",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to update food item.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean validateFields(
            String name, String description, String priceText) {

        if (name.isEmpty() || description.isEmpty() || priceText.isEmpty()) {
            Toast.makeText(this, "Please complete all fields.",
                    Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            double price = Double.parseDouble(priceText);

            if (price <= 0) {
                Toast.makeText(this, "Enter a valid price.",
                        Toast.LENGTH_SHORT).show();
                return false;
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid food price.",
                    Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void editFoodItem(
            String itemId, String name, String description, double price) {

        editingItemId = itemId;

        editFoodName.setText(name);
        editFoodDescription.setText(description);
        editFoodPrice.setText(String.valueOf(price));

        buttonAddFood.setText("Save Changes");
    }

    private void clearFields() {

        editFoodName.setText("");
        editFoodDescription.setText("");
        editFoodPrice.setText("");

        editingItemId = null;
        buttonAddFood.setText("Add Food");
    }

    private void changeAvailability(String itemId, boolean currentlyAvailable) {

        boolean newAvailability = !currentlyAvailable;

        menuRef.child(itemId).child("available")
                .setValue(newAvailability)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {
                        String message = newAvailability
                                ? "Food is now Available."
                                : "Food is now Sold Out.";

                        Toast.makeText(this, message,
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to update availability.",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadFoodItems() {

        menuRef.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                foodListContainer.removeAllViews();

                for (DataSnapshot food : snapshot.getChildren()) {

                    String itemId = food.getKey();

                    String name = food.child("name")
                            .getValue(String.class);

                    String description = food.child("description")
                            .getValue(String.class);

                    Object priceValue = food.child("price").getValue();

                    double price = priceValue instanceof Number
                            ? ((Number) priceValue).doubleValue() : 0.0;

                    Boolean availableValue = food.child("available")
                            .getValue(Boolean.class);

                    boolean available = availableValue == null
                            || availableValue;

                    if (itemId == null || name == null) continue;

                    if (description == null) description = "";

                    TextView foodDetails = new TextView(ManageMenuActivity.this);

                    foodDetails.setText(
                            name + "\n" +
                                    description + "\n" +
                                    "Price: ₱" + String.format("%.2f", price) +
                                    "\nStatus: " + (available ? "Available" : "Sold Out")
                    );

                    foodDetails.setTextSize(16);
                    foodDetails.setPadding(12, 16, 12, 8);

                    Button editButton = new Button(ManageMenuActivity.this);
                    editButton.setText("Edit");

                    String finalDescription = description;

                    editButton.setOnClickListener(v ->
                            editFoodItem(itemId, name, finalDescription, price)
                    );

                    Button availabilityButton =
                            new Button(ManageMenuActivity.this);

                    availabilityButton.setText(
                            available ? "Mark as Sold Out" : "Mark as Available"
                    );

                    availabilityButton.setOnClickListener(v ->
                            changeAvailability(itemId, available)
                    );

                    Button deleteButton = new Button(ManageMenuActivity.this);
                    deleteButton.setText("Delete");

                    deleteButton.setOnClickListener(v ->
                            menuRef.child(itemId).removeValue()
                                    .addOnSuccessListener(unused ->
                                            Toast.makeText(
                                                    ManageMenuActivity.this,
                                                    "Food item deleted.",
                                                    Toast.LENGTH_SHORT
                                            ).show()
                                    )
                    );

                    foodListContainer.addView(foodDetails);
                    foodListContainer.addView(editButton);
                    foodListContainer.addView(availabilityButton);
                    foodListContainer.addView(deleteButton);
                }
            }

            @Override
            public void onCancelled(
                    com.google.firebase.database.DatabaseError error) {

                Toast.makeText(
                        ManageMenuActivity.this,
                        "Could not load food items.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}
