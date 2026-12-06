package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.IOException;

import okhttp3.*;

public class StudentProfileActivity extends Activity {

    private TextView textProfileName;
    private TextView textProfileUsername;
    private TextView textProfileEmail;
    private TextView textProfileID;
    private TextView textProfileType;
    private Button buttonBackProfile;

    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_profile);

        textProfileName = findViewById(R.id.textProfileName);
        textProfileUsername = findViewById(R.id.textProfileUsername);
        textProfileEmail = findViewById(R.id.textProfileEmail);
        textProfileID = findViewById(R.id.textProfileID);
        textProfileType = findViewById(R.id.textProfileType);

        buttonBackProfile = findViewById(R.id.buttonBackProfile);

        buttonBackProfile.setOnClickListener(v -> finish());

        loadProfile();
    }

    private void loadProfile() {

        String uid = getSharedPreferences(
                "CanteenGoPrefs", MODE_PRIVATE
        ).getString("uid", "");

        if (uid.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please log in again.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        String url = ApiConfig.BASE_URL
                + "/api/auth/profile/" + uid;

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(
                                StudentProfileActivity.this,
                                "Could not connect to the server.",
                                Toast.LENGTH_SHORT
                        ).show()
                );
            }

            @Override
            public void onResponse(Call call, Response response)
                    throws IOException {

                String responseBody = response.body() != null
                        ? response.body().string()
                        : "";

                if (!response.isSuccessful()) {
                    runOnUiThread(() ->
                            Toast.makeText(
                                    StudentProfileActivity.this,
                                    "Could not load profile.",
                                    Toast.LENGTH_SHORT
                            ).show()
                    );
                    return;
                }

                try {
                    JSONObject profile = new JSONObject(responseBody);

                    String name = profile.optString("fullName", "N/A");
                    String username = profile.optString("username", "N/A");
                    String email = profile.optString("email", "N/A");
                    String schoolID = profile.optString("institutionalId", "N/A");
                    String accountType = profile.optString("accountType", "N/A");

                    runOnUiThread(() -> {
                        textProfileName.setText(name);
                        textProfileUsername.setText(username);
                        textProfileEmail.setText(email);
                        textProfileID.setText(schoolID);
                        textProfileType.setText(accountType);
                    });

                } catch (Exception e) {
                    runOnUiThread(() ->
                            Toast.makeText(
                                    StudentProfileActivity.this,
                                    "Invalid profile data received.",
                                    Toast.LENGTH_SHORT
                            ).show()
                    );
                }
            }
        });
    }
}