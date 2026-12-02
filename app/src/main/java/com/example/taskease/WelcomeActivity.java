package com.example.taskease;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        // this is for the Register button that opens the Sign Up screen
        findViewById(R.id.btnRegister).setOnClickListener(v ->
                startActivity(new Intent(WelcomeActivity.this, SignUpActivity.class)));

        // this is for the Log In button that opens the Login screen
        findViewById(R.id.btnLogin).setOnClickListener(v ->
                startActivity(new Intent(WelcomeActivity.this, LoginActivity.class)));

        // this is for the Cancel button that closes the app
        findViewById(R.id.btnCancel).setOnClickListener(v -> finishAffinity());
    }
}