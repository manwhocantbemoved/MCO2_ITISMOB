package com.example.taskease;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class SignUpActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        EditText etName = findViewById(R.id.et_full_name);
        EditText etEmail = findViewById(R.id.et_email);
        EditText etPassword = findViewById(R.id.et_password);
        EditText etConfirm = findViewById(R.id.et_confirm_password);
        Button btnSignUp = findViewById(R.id.btn_sign_up);
        Button btnCancel = findViewById(R.id.btn_back_to_settings);

        btnSignUp.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();

            SharedPreferences prefs = getSharedPreferences("taskease_user", MODE_PRIVATE);
            prefs.edit()
                    .putString("user_name", name)
                    .putString("user_email", email)
                    .apply();

            Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
            intent.putExtra("user_name", name);
            intent.putExtra("user_email", email);
            startActivity(intent);
            finish();
        });

        btnCancel.setOnClickListener(v -> finish());
    }
}
