
package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.text.method.PasswordTransformationMethod;
import android.text.method.HideReturnsTransformationMethod;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MainActivity extends Activity {

    EditText editTextID, editTextPassword;
    Button buttonLogin;
    TextView textRegister, textForgotPassword;

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    private static final MediaType JSON =
            MediaType.get("application/json; charset=utf-8");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextID = findViewById(R.id.editTextID);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        textRegister = findViewById(R.id.textRegister);
        textForgotPassword = findViewById(R.id.textForgotPassword);

        buttonLogin.setOnClickListener(v -> loginUser());

        textRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    RegisterActivity.class
            );
            startActivity(intent);
        });

        textForgotPassword.setOnClickListener(v ->
                Toast.makeText(this,
                        "Password reset is not available yet.",
                        Toast.LENGTH_LONG).show()
        );

        editTextPassword.setOnTouchListener((view, event) -> {

            if (event.getAction() == MotionEvent.ACTION_UP) {

                if (event.getX() >= editTextPassword.getWidth()
                        - editTextPassword.getCompoundPaddingRight()) {

                    int cursorPosition =
                            editTextPassword.getSelectionStart();

                    if (editTextPassword.getTransformationMethod()
                            instanceof PasswordTransformationMethod) {

                        editTextPassword.setTransformationMethod(
                                HideReturnsTransformationMethod.getInstance()
                        );

                    } else {

                        editTextPassword.setTransformationMethod(
                                PasswordTransformationMethod.getInstance()
                        );
                    }

                    editTextPassword.setSelection(
                            Math.max(0, cursorPosition)
                    );

                    return true;
                }
            }

            return false;
        });
    }

    private void loginUser() {

        String username = editTextID.getText().toString().trim();
        String password = editTextPassword.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "Please enter your username and password.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        buttonLogin.setEnabled(false);

        try {
            JSONObject json = new JSONObject();
            json.put("username", username);
            json.put("password", password);

            RequestBody body = RequestBody.create(
                    json.toString(),
                    JSON
            );

            Request request = new Request.Builder()
                    .url(ApiConfig.BASE_URL + "/api/auth/login")
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {

                    android.util.Log.e(
                            "CanteenGoAPI",
                            "Login connection error",
                            e
                    );

                    runOnUiThread(() -> {
                        buttonLogin.setEnabled(true);

                        Toast.makeText(MainActivity.this,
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

                    boolean successful = response.isSuccessful();
                    response.close();

                    runOnUiThread(() -> {

                        buttonLogin.setEnabled(true);

                        try {
                            JSONObject result =
                                    new JSONObject(responseBody);

                            if (!successful) {
                                String message = result.optString(
                                        "message",
                                        "Invalid username or password."
                                );

                                Toast.makeText(MainActivity.this,
                                        message,
                                        Toast.LENGTH_LONG).show();
                                return;
                            }

                            String uid = result.optString("uid", "");
                            String fullName =
                                    result.optString("fullName", "");
                            String usernameFromServer =
                                    result.optString("username", "");
                            String accountType =
                                    result.optString("accountType", "").trim();

                            android.util.Log.d(
                                    "LOGIN_DEBUG",
                                    "Account type: [" + accountType + "]"
                            );

                            if (uid.isEmpty()) {
                                Toast.makeText(MainActivity.this,
                                        "User ID is missing from server response.",
                                        Toast.LENGTH_LONG).show();
                                return;
                            }

                            getSharedPreferences(
                                    "CanteenGoPrefs",
                                    MODE_PRIVATE
                            ).edit()
                                    .putString("uid", uid)
                                    .putString("fullName", fullName)
                                    .putString("username", usernameFromServer)
                                    .putString("accountType", accountType)
                                    .apply();

                            if (accountType.equalsIgnoreCase("Student")) {

                                android.util.Log.d(
                                        "LOGIN_DEBUG",
                                        "Opening Student Dashboard"
                                );

                                Intent intent = new Intent(
                                        MainActivity.this,
                                        StudentDashboardActivity.class
                                );

                                startActivity(intent);
                                finish();

                            } else if (accountType.equalsIgnoreCase("Admin")) {

                                Intent intent = new Intent(
                                        MainActivity.this,
                                        AdminDashboardActivity.class
                                );

                                startActivity(intent);
                                finish();

                            } else if (accountType.equalsIgnoreCase("Staff")
                                    || accountType.equalsIgnoreCase("Professor")) {

                                Toast.makeText(MainActivity.this,
                                        accountType +
                                                " dashboard coming soon.",
                                        Toast.LENGTH_LONG).show();

                            } else {

                                Toast.makeText(MainActivity.this,
                                        "Unknown account type: " + accountType,
                                        Toast.LENGTH_LONG).show();
                            }

                        } catch (Exception e) {

                            android.util.Log.e(
                                    "LOGIN_DEBUG",
                                    "Error processing login response",
                                    e
                            );

                            Toast.makeText(MainActivity.this,
                                    "Invalid server response.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                }
            });

        } catch (Exception e) {

            buttonLogin.setEnabled(true);

            Toast.makeText(this,
                    "Unable to prepare login request.",
                    Toast.LENGTH_LONG).show();
        }
    }
}
