package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.text.method.PasswordTransformationMethod;
import android.text.method.HideReturnsTransformationMethod;
import android.view.MotionEvent;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;

public class MainActivity extends Activity {

    EditText editTextID, editTextPassword;
    Button buttonLogin;
    TextView textRegister, textForgotPassword;

    FirebaseAuth mAuth;
    DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseHelper.getUsersReference();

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

        textForgotPassword.setOnClickListener(v -> resetPassword());

        editTextPassword.setOnTouchListener((view, event) -> {

            if (event.getAction() == MotionEvent.ACTION_UP) {

                if (event.getX() >= editTextPassword.getWidth()
                        - editTextPassword.getCompoundPaddingRight()) {

                    int cursorPosition = editTextPassword.getSelectionStart();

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

    private void resetPassword() {

        String email = editTextID.getText().toString().trim();

        if (email.isEmpty()) {
            editTextID.setError("Enter your email address first.");
            editTextID.requestFocus();
            return;
        }

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {
                        Toast.makeText(this,
                                "Password reset email sent. Check your inbox.",
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this,
                                "Could not send reset email. Please check your email address.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void loginUser() {

        String email = editTextID.getText().toString().trim();
        String password = editTextPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "Please enter your email and password.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        buttonLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (!task.isSuccessful()) {
                        buttonLogin.setEnabled(true);

                        Toast.makeText(this,
                                "Login failed. Check your email and password.",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser user = mAuth.getCurrentUser();

                    if (user == null) {
                        buttonLogin.setEnabled(true);
                        return;
                    }

                    usersRef.child(user.getUid()).get()
                            .addOnCompleteListener(profileTask -> {

                                buttonLogin.setEnabled(true);

                                if (!profileTask.isSuccessful()
                                        || profileTask.getResult() == null
                                        || !profileTask.getResult().exists()) {

                                    mAuth.signOut();

                                    Toast.makeText(this,
                                            "Account profile not found.",
                                            Toast.LENGTH_LONG).show();
                                    return;
                                }

                                String accountType =
                                        profileTask.getResult()
                                                .child("accountType")
                                                .getValue(String.class);

                                if (accountType == null) {
                                    mAuth.signOut();
                                    Toast.makeText(this,
                                            "Invalid account profile.",
                                            Toast.LENGTH_LONG).show();
                                    return;
                                }

                                if (accountType.equals("Student")) {

                                    Intent intent = new Intent(
                                            MainActivity.this,
                                            StudentDashboardActivity.class
                                    );

                                    startActivity(intent);
                                    finish();

                                } else if (accountType.equals("Admin")) {

                                    Intent intent = new Intent(
                                            MainActivity.this,
                                            AdminDashboardActivity.class
                                    );

                                    startActivity(intent);
                                    finish();

                                } else if (accountType.equals("Staff")
                                        || accountType.equals("Professor")) {

                                    Toast.makeText(this,
                                            accountType + " account recognized! Dashboard coming soon.",
                                            Toast.LENGTH_LONG).show();

                                } else {
                                    mAuth.signOut();

                                    Toast.makeText(this,
                                            "Unknown account type.",
                                            Toast.LENGTH_LONG).show();
                                }
                            });
                });
    }
}
