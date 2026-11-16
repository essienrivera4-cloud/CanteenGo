package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ServerValue;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends Activity {

    Spinner spinnerRegisterType;
    EditText editName, editUsername, editEmail, editID;
    EditText editPassword, editConfirmPassword;
    Button buttonRegister;
    TextView textBackLogin;

    FirebaseAuth mAuth;
    DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseHelper.getUsersReference();

        spinnerRegisterType = findViewById(R.id.spinnerRegisterType);
        editName = findViewById(R.id.editRegisterName);
        editUsername = findViewById(R.id.editRegisterUsername);
        editEmail = findViewById(R.id.editRegisterEmail);
        editID = findViewById(R.id.editRegisterID);
        editPassword = findViewById(R.id.editRegisterPassword);
        editConfirmPassword = findViewById(R.id.editConfirmPassword);
        buttonRegister = findViewById(R.id.buttonRegister);
        textBackLogin = findViewById(R.id.textBackLogin);

        String[] accountTypes = {"Student", "Staff", "Professor"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                accountTypes
        );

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
            Toast.makeText(this, "Password must have at least 8 characters.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        buttonRegister.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (!task.isSuccessful()) {
                        buttonRegister.setEnabled(true);

                        String errorMessage = task.getException() != null
                                ? task.getException().getMessage()
                                : "Registration failed.";

                        Toast.makeText(this, errorMessage,
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser user = mAuth.getCurrentUser();

                    if (user == null) {
                        buttonRegister.setEnabled(true);
                        Toast.makeText(this,
                                "Account created, but user details could not be loaded.",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    String uid = user.getUid();

                    Map<String, Object> profile = new HashMap<>();
                    profile.put("uid", uid);
                    profile.put("fullName", name);
                    profile.put("username", username.toLowerCase());
                    profile.put("email", email);
                    profile.put("institutionalId", userID);
                    profile.put("accountType", accountType);
                    profile.put("createdAt", ServerValue.TIMESTAMP);

                    usersRef.child(uid).setValue(profile)
                            .addOnCompleteListener(saveTask -> {

                                buttonRegister.setEnabled(true);

                                if (saveTask.isSuccessful()) {
                                    Toast.makeText(this,
                                            "Account created successfully!",
                                            Toast.LENGTH_LONG).show();

                                    Intent intent = new Intent(
                                            RegisterActivity.this,
                                            MainActivity.class
                                    );

                                    startActivity(intent);
                                    finish();

                                } else {
                                    String errorMessage =
                                            saveTask.getException() != null
                                                    ? saveTask.getException().getMessage()
                                                    : "Unknown database error.";

                                    Toast.makeText(this,
                                            "Account was created, but profile saving failed: "
                                                    + errorMessage,
                                            Toast.LENGTH_LONG).show();
                                }
                            });
                });
    }
}