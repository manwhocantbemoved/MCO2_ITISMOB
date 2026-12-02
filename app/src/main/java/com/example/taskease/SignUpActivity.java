package com.example.taskease;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.UserProfileChangeRequest;

public class SignUpActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        // this is for the form boxes and buttons on the screen
        EditText etName = findViewById(R.id.et_full_name);
        EditText etEmail = findViewById(R.id.et_email);
        EditText etPassword = findViewById(R.id.et_password);
        EditText etConfirm = findViewById(R.id.et_confirm_password);
        Button btnSignUp = findViewById(R.id.btn_sign_up);
        Button btnCancel = findViewById(R.id.btn_back_to_settings);

        // this is for creating the account when Sign Up is tapped
        btnSignUp.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString();
            String confirm = etConfirm.getText().toString();

            // this is for checking the form before sending anything
            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Fill in your name and email", Toast.LENGTH_SHORT).show();
                return;
            }
            if (pass.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!pass.equals(confirm)) {
                Toast.makeText(this, "Passwords don't match", Toast.LENGTH_SHORT).show();
                return;
            }

            // this is for creating the account, giving it 3 starter tasks, and saving the name on it
            FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, pass)
                    .addOnSuccessListener(result -> {
                        DBManager.getInstance().seedStarterTasks();
                        DBManager.getInstance().seedStarterTasks();
                        DBManager.getInstance().saveUserInfo(name, email);
                        UserProfileChangeRequest update = new UserProfileChangeRequest.Builder()
                                .setDisplayName(name)
                                .build();
                        result.getUser().updateProfile(update)
                                .addOnCompleteListener(done -> openDashboard());
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
        });

        // this is for the Cancel button that goes back to the Welcome screen
        btnCancel.setOnClickListener(v -> finish());
    }

    // this is for opening the Dashboard and clearing the screens behind it
    private void openDashboard() {
        Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}