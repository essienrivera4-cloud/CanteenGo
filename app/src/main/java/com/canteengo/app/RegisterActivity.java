package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.util.Patterns;
import android.widget.*;
import android.view.View;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.*;

public class RegisterActivity extends Activity {

    Spinner spinnerRegisterType;
    EditText editName, editUsername, editEmail, editID;
    EditText editPassword, editConfirmPassword;
    Button buttonRegister;
    TextView textBackLogin;

    private final OkHttpClient client = new OkHttpClient();

    private static final MediaType JSON =
            MediaType.get("application/json; charset=utf-8");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        spinnerRegisterType = findViewById(R.id.spinnerRegisterType);
        editName = findViewById(R.id.editRegisterName);
        editUsername = findViewById(R.id.editRegisterUsername);
        editEmail = findViewById(R.id.editRegisterEmail);
        editID = findViewById(R.id.editRegisterID);
        editPassword = findViewById(R.id.editRegisterPassword);
        editConfirmPassword = findViewById(R.id.editConfirmPassword);
        buttonRegister = findViewById(R.id.buttonRegister);
        textBackLogin = findViewById(R.id.textBackLogin);

        //registration input text
        editName.setTextColor(0xFF000000);
        editUsername.setTextColor(0xFF000000);
        editEmail.setTextColor(0xFF000000);
        editID.setTextColor(0xFF000000);
        editPassword.setTextColor(0xFF000000);
        editConfirmPassword.setTextColor(0xFF000000);

        //placeholder text
        editName.setHintTextColor(0xFF757575);
        editUsername.setHintTextColor(0xFF757575);
        editEmail.setHintTextColor(0xFF757575);
        editID.setHintTextColor(0xFF757575);
        editPassword.setHintTextColor(0xFF757575);
        editConfirmPassword.setHintTextColor(0xFF757575);

        String[] accountTypes = {"Student", "Staff", "Professor"};

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                accountTypes
        ) {
            @Override
            public View getView(int position, View convertView,
                                android.view.ViewGroup parent) {
                TextView text = (TextView) super.getView(
                        position, convertView, parent);
                text.setTextColor(0xFF000000);
                return text;
            }

            @Override
            public View getDropDownView(int position, View convertView,
                                        android.view.ViewGroup parent) {
                TextView text = (TextView) super.getDropDownView(
                        position, convertView, parent);
                text.setTextColor(0xFF000000);
                text.setBackgroundColor(0xFFFFFFFF);
                return text;
            }
        };

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerRegisterType.setAdapter(adapter);

        buttonRegister.setOnClickListener(v -> registerUser());

        textBackLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    RegisterActivity.this,
                    MainActivity.class
            );
            startActivity(intent);
            finish();
        });
    }

    private void registerUser() {

        String name = editName.getText().toString().trim();
        String username = editUsername.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String userID = editID.getText().toString().trim();
        String password = editPassword.getText().toString();
        String confirmPassword = editConfirmPassword.getText().toString();

        String accountType =
                spinnerRegisterType.getSelectedItem().toString();

        if (name.isEmpty() || username.isEmpty() || email.isEmpty()
                || userID.isEmpty() || password.isEmpty()
                || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please complete all fields.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!username.matches("[a-zA-Z0-9_]{4,20}")) {
            Toast.makeText(this,
                    "Username must be 4-20 characters and contain only letters, numbers, or underscores.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email address.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 8) {
            Toast.makeText(this,
                    "Password must have at least 8 characters.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        buttonRegister.setEnabled(false);

        try {
            JSONObject json = new JSONObject();

            json.put("fullName", name);
            json.put("username", username);
            json.put("email", email);
            json.put("institutionalId", userID);
            json.put("accountType", accountType);
            json.put("password", password);

            RequestBody body = RequestBody.create(
                    json.toString(),
                    JSON
            );

            Request request = new Request.Builder()
                    .url(ApiConfig.BASE_URL + "/api/auth/register")
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    android.util.Log.e("CanteenGoAPI",
                            "Connection error", e);

                    runOnUiThread(() -> {
                        buttonRegister.setEnabled(true);
                        Toast.makeText(RegisterActivity.this,
                                "Connection error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
                }

                @Override
                public void onResponse(Call call, Response response)
                        throws IOException {

                    String responseBody = response.body() != null
                            ? response.body().string()
                            : "";

                    runOnUiThread(() -> {
                        buttonRegister.setEnabled(true);

                        try {
                            JSONObject result =
                                    new JSONObject(responseBody);

                            String message = result.optString(
                                    "message",
                                    "Registration failed."
                            );

                            if (response.isSuccessful()) {
                                Toast.makeText(RegisterActivity.this,
                                        "Account created successfully!",
                                        Toast.LENGTH_LONG).show();

                                Intent intent = new Intent(
                                        RegisterActivity.this,
                                        MainActivity.class
                                );

                                startActivity(intent);
                                finish();

                            } else {
                                Toast.makeText(RegisterActivity.this,
                                        message,
                                        Toast.LENGTH_LONG).show();
                            }

                        } catch (Exception e) {
                            Toast.makeText(RegisterActivity.this,
                                    "Invalid server response.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });

                    response.close();
                }
            });

        } catch (Exception e) {
            buttonRegister.setEnabled(true);
            Toast.makeText(this,
                    "Unable to prepare registration request.",
                    Toast.LENGTH_LONG).show();
        }
    }
}
