package com.example.taskease;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.inputmethod.EditorInfo;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class SignUpActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD = 6; // Firebase's minimum

    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirm;
    private TextInputEditText etName, etEmail, etPassword, etConfirm;
    private MaterialButton btnSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tilName = findViewById(R.id.til_full_name);
        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        tilConfirm = findViewById(R.id.til_confirm_password);
        etName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirm = findViewById(R.id.et_confirm_password);
        btnSignUp = findViewById(R.id.btn_sign_up);

        btnSignUp.setOnClickListener(v -> attemptSignUp());

        // this is for pressing "Done" on the keyboard to sign up
        etConfirm.setOnEditorActionListener((tv, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptSignUp();
                return true;
            }
            return false;
        });

        findViewById(R.id.btn_go_login).setOnClickListener(v -> {
            startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
            finish();
        });

        findViewById(R.id.btn_back_to_settings).setOnClickListener(v -> finish());
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    // this is for checking every box and stopping at the first problem
    private boolean validate(String name, String email, String password, String confirm) {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        if (name.isEmpty()) {
            tilName.setError("Enter your full name");
            etName.requestFocus();
            return false;
        }
        if (email.isEmpty()) {
            tilEmail.setError("Enter your email");
            etEmail.requestFocus();
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return false;
        }
        if (password.length() < MIN_PASSWORD) {
            tilPassword.setError("Use at least " + MIN_PASSWORD + " characters");
            etPassword.requestFocus();
            return false;
        }
        if (!password.equals(confirm)) {
            tilConfirm.setError("Passwords don't match");
            etConfirm.requestFocus();
            return false;
        }
        return true;
    }

    private void attemptSignUp() {
        String name = text(etName);
        String email = text(etEmail);
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        String confirm = etConfirm.getText() == null ? "" : etConfirm.getText().toString();

        if (!validate(name, email, password, confirm)) return;

        setLoading(true);
        AuthManager.getInstance().signUp(this, name, email, password, (ok, msg) -> {
            setLoading(false);
            if (ok) {
                Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                tilEmail.setError(msg);
            }
        });
    }

    // this is for disabling the button while we wait for Firebase
    private void setLoading(boolean loading) {
        btnSignUp.setEnabled(!loading);
        btnSignUp.setText(loading ? "Creating account..." : "Sign Up");
    }
}
