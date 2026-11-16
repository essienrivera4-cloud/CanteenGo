package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.graphics.Color;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DatabaseError;

public class BrowseMenuActivity extends Activity {

    LinearLayout studentFoodList;
    Button buttonViewCart;
    DatabaseReference menuRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse_menu);

        studentFoodList = findViewById(R.id.studentFoodList);
        buttonViewCart = findViewById(R.id.buttonViewCart);

        menuRef = FirebaseHelper.getMenuReference();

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

        menuRef.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                studentFoodList.removeAllViews();

                if (!snapshot.exists()) {
                    addMessage("No food items available yet.");
                    return;
                }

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

                    if (itemId == null || name == null) {
                        continue;
                    }

                    TextView foodDetails = new TextView(
                            BrowseMenuActivity.this
                    );

                    foodDetails.setText(
                            name + "\n" +
                                    (description == null ? "" : description) +
                                    "\nPrice: ₱" + String.format("%.2f", price) +
                                    "\nStatus: " +
                                    (available ? "AVAILABLE" : "SOLD OUT")
                    );

                    foodDetails.setTextSize(17);
                    foodDetails.setTextColor(Color.BLACK);
                    foodDetails.setPadding(16, 20, 16, 12);

                    Button addButton = new Button(
                            BrowseMenuActivity.this
                    );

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
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(
                        BrowseMenuActivity.this,
                        "Could not load the food menu.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void addMessage(String message) {

        TextView textView = new TextView(this);
        textView.setText(message);
        textView.setTextSize(16);
        textView.setPadding(12, 20, 12, 20);

        studentFoodList.addView(textView);
    }
}
