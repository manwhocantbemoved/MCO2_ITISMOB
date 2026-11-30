package com.example.taskease;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseUser;

public class SignOutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_out);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // this is for showing who is currently signed in
        FirebaseUser user = AuthManager.getInstance().getCurrentUser();
        TextView tvSignedInAs = findViewById(R.id.tv_signed_in_as);
        tvSignedInAs.setText(user != null && user.getEmail() != null
                ? "Signed in as " + user.getEmail()
                : "You are not signed in");

        // this is for signing out, then going back to Welcome with no way to press Back into the app
        findViewById(R.id.btn_confirm_sign_out).setOnClickListener(v -> {
            AuthManager.getInstance().signOut(this);
            Intent intent = new Intent(SignOutActivity.this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());
    }
}
