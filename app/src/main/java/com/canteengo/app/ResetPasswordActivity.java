
package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.net.Uri;
import android.widget.EditText;
import android.widget.Button;
import android.widget.TextView;

public class ResetPasswordActivity extends Activity {

    private String resetToken;

    private EditText editNewPassword;
    private EditText editConfirmNewPassword;
    private Button buttonResetPassword;
    private TextView textResetMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        editNewPassword = findViewById(R.id.editNewPassword);
        editConfirmNewPassword =
                findViewById(R.id.editConfirmNewPassword);
        buttonResetPassword =
                findViewById(R.id.buttonResetPassword);
        textResetMessage =
                findViewById(R.id.textResetMessage);

        Uri resetUri = getIntent().getData();

        if (resetUri != null) {
            resetToken = resetUri.getQueryParameter("token");
        }

        if (resetToken == null || resetToken.trim().isEmpty()) {
            textResetMessage.setText(
                    "Invalid or missing password reset link."
            );
            buttonResetPassword.setEnabled(false);
        }
    }
}
