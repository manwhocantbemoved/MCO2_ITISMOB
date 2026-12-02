package com.example.taskease;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SignOutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_out);

        // this is for the buttons and text on the screen
        Button btnConfirm = findViewById(R.id.btn_confirm_sign_out);
        Button btnCancel = findViewById(R.id.btn_cancel);
        TextView tvSignedInAs = findViewById(R.id.tv_signed_in_as);

        // this is for showing who is signed in
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            tvSignedInAs.setText("Signed in as " + user.getEmail());
        }

        // this is for clearing the settings, signing out, and going back to the Welcome screen
        btnConfirm.setOnClickListener(v -> {
            getSharedPreferences("taskease_settings", MODE_PRIVATE).edit().clear().apply();
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(SignOutActivity.this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // this is for the Cancel button that goes back to Settings
        btnCancel.setOnClickListener(v -> finish());
    }
}