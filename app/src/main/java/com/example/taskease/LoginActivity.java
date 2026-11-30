package com.example.taskease;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tilEmail = findViewById(R.id.tilLoginEmail);
        tilPassword = findViewById(R.id.tilLoginPassword);
        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnDoLogin);

        btnLogin.setOnClickListener(v -> attemptLogin());

        // this is for pressing "Done" on the keyboard to log in
        etPassword.setOnEditorActionListener((tv, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        findViewById(R.id.btnForgotPassword).setOnClickListener(v -> sendReset());

        findViewById(R.id.btnGoSignUp).setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
            finish();
        });

        findViewById(R.id.btnLoginCancel).setOnClickListener(v -> finish());
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    // this is for checking the email box and showing the error under it
    private boolean emailIsValid(String email) {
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
        tilEmail.setError(null);
        return true;
    }

    private void attemptLogin() {
        String email = text(etEmail);
        String password = text(etPassword);

        if (!emailIsValid(email)) return;
        if (password.isEmpty()) {
            tilPassword.setError("Enter your password");
            etPassword.requestFocus();
            return;
        }
        tilPassword.setError(null);

        setLoading(true);
        AuthManager.getInstance().login(this, email, password, (ok, msg) -> {
            setLoading(false);
            if (ok) {
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                tilPassword.setError(msg);
            }
        });
    }

    // this is for the "Forgot password?" link: emails a reset link to the typed email
    private void sendReset() {
        String email = text(etEmail);
        if (!emailIsValid(email)) return;
        AuthManager.getInstance().sendPasswordReset(email, (ok, msg) ->
                Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG).show());
    }

    // this is for disabling the button while we wait for Firebase
    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        btnLogin.setText(loading ? "Logging in..." : "Log In");
    }
}
