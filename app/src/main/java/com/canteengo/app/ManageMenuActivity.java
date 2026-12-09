
package com.canteengo.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import android.view.Gravity;
import android.view.ViewGroup;

import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import okhttp3.*;

public class ManageMenuActivity extends Activity {

    private EditText editFoodImageUrl;
    private EditText editFoodName;
    private EditText editFoodDescription;
    private EditText editFoodPrice;
    private Spinner spinnerFoodCategory;
    private ScrollView manageMenuScrollView;

    private final String[] foodCategories = {
            "Main Course",
            "Side Course",
            "Drinks",
            "Desserts",
            "Caffeine"
    };

    private Button buttonAddFood;
    private Button buttonChooseFoodImage;

    private ImageView imageFoodPreview;
    private LinearLayout foodListContainer;

    private Uri selectedImageUri = null;
    private String editingItemImageId = null;

    private static final int PICK_IMAGE_REQUEST = 100;

    private final OkHttpClient client = new OkHttpClient();

    private static final MediaType JSON =
            MediaType.parse("application/json; charset=utf-8");

    private final String MENU_URL =
            ApiConfig.BASE_URL + "/api/menu";

    private final String FOOD_IMAGE_URL =
            ApiConfig.BASE_URL + "/api/food-images";

    private String editingItemId = null;
    private boolean editingItemAvailable = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_menu);

        editFoodName = findViewById(R.id.editFoodName);
        editFoodImageUrl = findViewById(R.id.editFoodImageUrl);
        editFoodDescription = findViewById(R.id.editFoodDescription);
        editFoodPrice = findViewById(R.id.editFoodPrice);

        spinnerFoodCategory = findViewById(R.id.spinnerFoodCategory);
        manageMenuScrollView = findViewById(R.id.manageMenuScrollView);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                foodCategories
        );

        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerFoodCategory.setAdapter(categoryAdapter);

        buttonAddFood = findViewById(R.id.buttonAddFood);
        buttonChooseFoodImage = findViewById(R.id.buttonChooseFoodImage);

        imageFoodPreview = findViewById(R.id.imageFoodPreview);
        foodListContainer = findViewById(R.id.foodListContainer);

        buttonChooseFoodImage.setOnClickListener(v ->
                openImagePicker()
        );

        buttonAddFood.setOnClickListener(v -> {
            if (editingItemId == null) {
                addFoodItem();
            } else {
                updateFoodItem();
            }
        });

        loadFoodItems();
    }

    // OPEN IMAGE PICKER
    private void openImagePicker() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");

        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    // RECEIVE SELECTED IMAGE
    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST
                && resultCode == RESULT_OK
                && data != null
                && data.getData() != null) {

            selectedImageUri = data.getData();

            try {
                getContentResolver().takePersistableUriPermission(
                        selectedImageUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                );
            } catch (SecurityException e) {
                // Image can still be previewed during this session.
            }

            Glide.with(this)
                    .load(selectedImageUri)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(imageFoodPreview);
        }
    }

    // IMAGE UPLOAD CALLBACK
    private interface ImageUploadCallback {
        void onSuccess(String imageId);
        void onFailure(String message);
    }

    // UPLOAD SELECTED GALLERY IMAGE
    private void uploadSelectedImage(ImageUploadCallback callback) {

        if (selectedImageUri == null) {
            callback.onSuccess(null);
            return;
        }

        try {
            String contentType = getContentResolver()
                    .getType(selectedImageUri);

            if (contentType == null || !contentType.startsWith("image/")) {
                callback.onFailure("Please select a valid image.");
                return;
            }

            byte[] imageBytes;

            try (InputStream inputStream =
                         getContentResolver().openInputStream(selectedImageUri);
                 ByteArrayOutputStream outputStream =
                         new ByteArrayOutputStream()) {

                if (inputStream == null) {
                    callback.onFailure("Could not read selected image.");
                    return;
                }

                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                imageBytes = outputStream.toByteArray();
            }

            String fileName = "food_image";

            RequestBody imageBody = RequestBody.create(
                    MediaType.parse(contentType),
                    imageBytes
            );

            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                            "file",
                            fileName,
                            imageBody
                    )
                    .build();

            Request request = new Request.Builder()
                    .url(FOOD_IMAGE_URL + "/upload")
                    .post(requestBody)
                    .build();

            client.newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    e.printStackTrace();

                    callback.onFailure(
                            "Connection error: " + e.getMessage()
                    );
                }

                @Override
                public void onResponse(Call call, Response response)
                        throws IOException {

                    try (Response res = response) {

                        if (!res.isSuccessful()) {
                            String errorMessage = res.body() != null
                                    ? res.body().string()
                                    : "No error details from server.";

                            callback.onFailure(
                                    "Upload error: HTTP " +
                                            res.code() + " - " + errorMessage
                            );
                            return;
                        }

                        if (res.body() == null) {
                            callback.onFailure("Server returned an empty response.");
                            return;
                        }

                        String imageId = res.body().string().trim();

                        if (imageId.isEmpty()) {
                            callback.onFailure("Server returned an empty image ID.");
                            return;
                        }

                        callback.onSuccess(imageId);
                    }
                }
            });

        } catch (Exception e) {
            callback.onFailure("Could not read selected image.");
        }
    }

    // ADD FOOD
    private void addFoodItem() {

        String name = editFoodName.getText().toString().trim();
        String description = editFoodDescription.getText().toString().trim();
        String priceText = editFoodPrice.getText().toString().trim();
        String imageUrl = editFoodImageUrl.getText().toString().trim();
        String category = spinnerFoodCategory.getSelectedItem().toString();

        if (!validateFields(name, description, priceText)) {
            return;
        }

        if (selectedImageUri != null && !imageUrl.isEmpty()) {
            showToast("Choose either a Gallery image or an image URL.");
            return;
        }

        uploadSelectedImage(new ImageUploadCallback() {

            @Override
            public void onSuccess(String imageId) {

                try {
                    JSONObject food = new JSONObject();

                    food.put("name", name);
                    food.put("description", description);
                    food.put("price", Double.parseDouble(priceText));
                    food.put("available", true);
                    food.put("category", category);

                    if (imageId != null) {
                        food.put("imageId", imageId);
                    } else if (!imageUrl.isEmpty()) {
                        food.put("imageUrl", imageUrl);
                    }

                    runOnUiThread(() -> sendRequest(
                            "POST",
                            MENU_URL,
                            food,
                            "Food item added!"
                    ));

                } catch (Exception e) {
                    showToast("Could not prepare food item.");
                }
            }

            @Override
            public void onFailure(String message) {
                showToast(message);
            }
        });
    }

    // UPDATE FOOD
    private void updateFoodItem() {

        String name = editFoodName.getText().toString().trim();
        String description = editFoodDescription.getText().toString().trim();
        String priceText = editFoodPrice.getText().toString().trim();
        String imageUrl = editFoodImageUrl.getText().toString().trim();
        String category = spinnerFoodCategory.getSelectedItem().toString();

        if (!validateFields(name, description, priceText)) {
            return;
        }

        if (selectedImageUri != null && !imageUrl.isEmpty()) {
            showToast("Choose either a Gallery image or an image URL.");
            return;
        }

        uploadSelectedImage(new ImageUploadCallback() {

            @Override
            public void onSuccess(String imageId) {

                runOnUiThread(() -> {
                    try {
                        JSONObject food = new JSONObject();

                        food.put("name", name);
                        food.put("description", description);
                        food.put("price", Double.parseDouble(priceText));
                        food.put("available", editingItemAvailable);
                        food.put("category", category);

                        if (imageId != null) {
                            food.put("imageId", imageId);
                        } else if (!imageUrl.isEmpty()) {
                            food.put("imageUrl", imageUrl);
                        } else if (editingItemImageId != null
                                && !editingItemImageId.isEmpty()) {
                            food.put("imageId", editingItemImageId);
                        }

                        sendRequest(
                                "PUT",
                                MENU_URL + "/" + editingItemId,
                                food,
                                "Food item updated!"
                        );

                    } catch (Exception e) {
                        showToast("Could not prepare food item.");
                    }
                });
            }

            @Override
            public void onFailure(String message) {
                showToast(message);
            }
        });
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

                    if (res.body() == null) {
                        showToast("Empty menu response.");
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
            String imageUrl = food.optString("imageUrl", "");
            String imageId = food.optString("imageId", "");
            String category = food.optString("category", "Main Course");

            if (category == null
                    || category.trim().isEmpty()
                    || category.equals("null")
                    || !java.util.Arrays.asList(foodCategories).contains(category)) {
                category = "Main Course";
            }

            final String foodCategory = category;

            double price = food.optDouble("price", 0);
            boolean available = food.optBoolean("available", true);

            if (itemId.isEmpty() || name.isEmpty()) {
                continue;
            }

            ImageView foodImage =
                    new ImageView(ManageMenuActivity.this);

            LinearLayout.LayoutParams imageParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            180
                    );

            foodImage.setLayoutParams(imageParams);
            foodImage.setScaleType(ImageView.ScaleType.CENTER_CROP);

            if (imageId != null
                    && imageId.matches("^[a-fA-F0-9]{24}$")) {

                Glide.with(ManageMenuActivity.this)
                        .load(FOOD_IMAGE_URL + "/" + imageId)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_report_image)
                        .into(foodImage);

            } else if (!imageUrl.isEmpty()) {

                Glide.with(ManageMenuActivity.this)
                        .load(imageUrl)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_report_image)
                        .into(foodImage);
            }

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
                            itemId,
                            name,
                            description,
                            price,
                            available,
                            imageUrl,
                            imageId,
                            foodCategory
                    )
            );

            Button availabilityButton =
                    new Button(ManageMenuActivity.this);

            availabilityButton.setText(
                    available
                            ? "Mark as Sold Out"
                            : "Mark as Available"
            );

            availabilityButton.setOnClickListener(v ->
                    changeAvailability(
                            itemId,
                            name,
                            description,
                            price,
                            available,
                            foodCategory
                    )
            );

            Button deleteButton =
                    new Button(ManageMenuActivity.this);

            deleteButton.setText("Delete");

            deleteButton.setOnClickListener(v ->
                    deleteFoodItem(itemId)
            );

            FrameLayout imageFrame = new FrameLayout(
                    ManageMenuActivity.this
            );

            LinearLayout.LayoutParams frameParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            180
                    );

            imageFrame.setLayoutParams(frameParams);

            foodImage.setLayoutParams(
                    new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                    )
            );

            imageFrame.addView(foodImage);

            ImageButton expandButton = new ImageButton(
                    ManageMenuActivity.this
            );

            expandButton.setImageResource(
                    android.R.drawable.ic_menu_view
            );

            expandButton.setBackgroundColor(
                    android.graphics.Color.WHITE
            );

            FrameLayout.LayoutParams expandParams =
                    new FrameLayout.LayoutParams(
                            48,
                            48,
                            Gravity.TOP | Gravity.END
                    );

            expandParams.setMargins(0, 12, 12, 0);

            expandButton.setLayoutParams(expandParams);

            expandButton.setOnClickListener(v -> {

                String fullImageSource = null;

                if (imageId != null
                        && imageId.matches("^[a-fA-F0-9]{24}$")) {

                    fullImageSource = FOOD_IMAGE_URL + "/" + imageId;

                } else if (imageUrl != null
                        && !imageUrl.trim().isEmpty()) {

                    fullImageSource = imageUrl.trim();
                }

                if (fullImageSource != null) {

                    Intent intent = new Intent(
                            ManageMenuActivity.this,
                            FullScreenImageActivity.class
                    );

                    intent.putExtra("imageSource", fullImageSource);

                    startActivity(intent);

                } else {

                    showToast("No food image available.");
                }
            });

            imageFrame.addView(expandButton);

            foodListContainer.addView(imageFrame);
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
            boolean available,
            String imageUrl,
            String imageId,
            String category) {

        editingItemId = itemId;
        editingItemAvailable = available;

        editFoodName.setText(name);
        editFoodDescription.setText(description);
        editFoodPrice.setText(String.valueOf(price));
        int categoryPosition = 0;

        for (int i = 0; i < foodCategories.length; i++) {
            if (foodCategories[i].equals(category)) {
                categoryPosition = i;
                break;
            }
        }

        spinnerFoodCategory.setSelection(categoryPosition);
        editFoodImageUrl.setText(imageUrl);

        selectedImageUri = null;
        editingItemImageId = imageId;

        if (imageId != null
                && imageId.matches("^[a-fA-F0-9]{24}$")) {

            Glide.with(this)
                    .load(FOOD_IMAGE_URL + "/" + imageId)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(imageFoodPreview);

        } else if (!imageUrl.isEmpty()) {

            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(imageFoodPreview);

        } else {
            imageFoodPreview.setImageDrawable(null);
        }

        buttonAddFood.setText("Save Changes");

        editFoodName.requestFocus();

        manageMenuScrollView.post(() ->
                manageMenuScrollView.smoothScrollTo(0, 0)
        );
    }

    // CHANGE AVAILABILITY
    private void changeAvailability(
            String itemId,
            String name,
            String description,
            double price,
            boolean currentlyAvailable,
            String category) {

        try {
            JSONObject food = new JSONObject();

            food.put("name", name);
            food.put("description", description);
            food.put("price", price);
            food.put("available", !currentlyAvailable);
            food.put("category", category);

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

                    boolean successful = res.isSuccessful();

                    runOnUiThread(() -> {
                        buttonAddFood.setEnabled(true);

                        if (successful) {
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

        if (name.isEmpty()
                || description.isEmpty()
                || priceText.isEmpty()) {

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
        spinnerFoodCategory.setSelection(0);
        editFoodImageUrl.setText("");

        selectedImageUri = null;
        editingItemImageId = null;

        imageFoodPreview.setImageDrawable(null);

        editingItemId = null;
        editingItemAvailable = true;

        buttonAddFood.setText("Add Food");
    }

    // SHOW MESSAGE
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
