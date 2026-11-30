package com.example.taskease;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText etEmail = findViewById(R.id.etLoginEmail);
        findViewById(R.id.btnDoLogin).setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            SharedPreferences prefs = getSharedPreferences("taskease_user", MODE_PRIVATE);
            prefs.edit()
                    .putString("user_email", email)
                    .putString("user_name", prefs.getString("user_name", "User"))
                    .apply();

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
        findViewById(R.id.btnLoginCancel).setOnClickListener(v -> finish());
    }
}