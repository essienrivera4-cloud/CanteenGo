package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.*;

public class ManageUsersActivity extends Activity {

    private LinearLayout usersContainer;
    private OkHttpClient client;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        usersContainer = findViewById(R.id.usersContainer);
        client = new OkHttpClient();

        loadUsers();
    }

    private void loadUsers() {

        Request request = new Request.Builder()
                .url(ApiConfig.BASE_URL + "/api/auth/users")
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        addMessage("Could not connect to the server. "
                                + "Please check your connection."));
            }

            @Override
            public void onResponse(Call call, Response response)
                    throws IOException {

                if (!response.isSuccessful()) {
                    runOnUiThread(() ->
                            addMessage("Failed to load users. "
                                    + "Server error: " + response.code()));
                    response.close();
                    return;
                }

                String responseData = response.body() != null
                        ? response.body().string()
                        : "[]";

                response.close();

                try {
                    JSONArray users = new JSONArray(responseData);

                    runOnUiThread(() -> displayUsers(users));

                } catch (Exception e) {
                    runOnUiThread(() ->
                            addMessage("Error reading user information."));
                }
            }
        });
    }

    private void displayUsers(JSONArray users) {

        usersContainer.removeAllViews();

        if (users.length() == 0) {
            addMessage("No registered users found.");
            return;
        }

        for (int i = 0; i < users.length(); i++) {

            try {
                JSONObject user = users.getJSONObject(i);

                String fullName = user.optString("fullName", "N/A");
                String username = user.optString("username", "N/A");
                String email = user.optString("email", "N/A");
                String accountType = user.optString("accountType", "N/A");
                String institutionalId =
                        user.optString("institutionalId", "N/A");

                TextView userDetails = new TextView(this);

                userDetails.setText(
                        "Name: " + fullName +
                                "\nUsername: " + username +
                                "\nEmail: " + email +
                                "\nAccount Type: " + accountType +
                                "\nSchool ID: " + institutionalId
                );

                userDetails.setTextSize(16);
                userDetails.setPadding(12, 16, 12, 16);

                usersContainer.addView(userDetails);

                TextView separator = new TextView(this);
                separator.setText("--------------------------------");
                separator.setGravity(Gravity.CENTER);

                usersContainer.addView(separator);

            } catch (Exception e) {
                addMessage("Could not display one user record.");
            }
        }
    }

    private void addMessage(String message) {

        usersContainer.removeAllViews();

        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(16);
        text.setPadding(12, 16, 12, 16);

        usersContainer.addView(text);
    }
}