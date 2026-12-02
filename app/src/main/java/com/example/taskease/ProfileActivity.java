package com.example.taskease;

import android.content.Intent;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class ProfileActivity extends AppCompatActivity {

    // this is for the views on the Profile screen
    private ImageView ivProfile;
    private TextView tvName, tvEmail, tvBio;
    private EditText etEditName, etEditBio, etCurrentPassword, etNewEmail, etNewPassword;

    // this is for opening the gallery, saving the picked picture, and showing it
    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) saveProfilePicture(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        // this is for keeping the screen clear of the status bar and navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // this is for finding every view on the screen
        ivProfile = findViewById(R.id.ivProfile);
        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvBio = findViewById(R.id.tvProfileBio);
        etEditName = findViewById(R.id.etEditName);
        etEditBio = findViewById(R.id.etEditBio);
        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewEmail = findViewById(R.id.etNewEmail);
        etNewPassword = findViewById(R.id.etNewPassword);

        // this is for showing the name and email of the logged-in user
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String name = user.getDisplayName();
            tvName.setText(name == null || name.isEmpty() ? "User" : name);
            tvEmail.setText(user.getEmail());
            etEditName.setText(name);
        }

        // this is for showing the saved profile picture, if there is one
        loadProfilePicture();

        // this is for loading the saved bio from Firebase
        DBManager.getInstance().loadBio(bio -> {
            tvBio.setText(bio.isEmpty() ? "No bio yet" : bio);
            etEditBio.setText(bio);
        });

        // this is for the profile screen buttons
        findViewById(R.id.btnUpload).setOnClickListener(v -> imagePicker.launch("image/*"));
        findViewById(R.id.btnSaveProfile).setOnClickListener(v -> saveNameAndBio());
        findViewById(R.id.btnChangeEmail).setOnClickListener(v -> changeEmail());
        findViewById(R.id.btnChangePassword).setOnClickListener(v -> changePassword());

        // this is for the bottom navigation bar
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_profile);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home)
                startActivity(new Intent(ProfileActivity.this, MainActivity.class));
            else if (id == R.id.nav_focus)
                startActivity(new Intent(ProfileActivity.this, FocusActivity.class));
            else if (id == R.id.nav_insights)
                startActivity(new Intent(ProfileActivity.this, InsightsActivity.class));
            else if (id == R.id.nav_automate)
                startActivity(new Intent(ProfileActivity.this, SettingsActivity.class));
            return true;
        });
    }

    // this is for the file where this account's profile picture is kept on the phone
    private File pictureFile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String uid = (user == null) ? "guest" : user.getUid();
        return new File(getFilesDir(), "profile_" + uid + ".jpg");
    }

    // this is for copying the picked picture into the app's storage so it stays after closing
    private void saveProfilePicture(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(pictureFile())) {
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            loadProfilePicture();
            Toast.makeText(this, "Picture saved", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Couldn't save picture", Toast.LENGTH_SHORT).show();
        }
    }

    // this is for showing the saved picture from the app's storage
    private void loadProfilePicture() {
        File file = pictureFile();
        if (file.exists()) {
            ivProfile.setImageBitmap(BitmapFactory.decodeFile(file.getAbsolutePath()));
        }
    }

    // this is for saving the name (on the Firebase account) and the bio (in the database)
    private void saveNameAndBio() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String newName = etEditName.getText().toString().trim();
        String newBio = etEditBio.getText().toString().trim();
        if (newName.isEmpty()) {
            Toast.makeText(this, "Name can't be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        UserProfileChangeRequest update = new UserProfileChangeRequest.Builder()
                .setDisplayName(newName).build();
        user.updateProfile(update).addOnSuccessListener(v -> tvName.setText(newName));

        DBManager.getInstance().saveBio(newBio, (ok, msg) -> {
            if (ok) tvBio.setText(newBio.isEmpty() ? "No bio yet" : newBio);
            Toast.makeText(this, ok ? "Profile saved" : msg, Toast.LENGTH_SHORT).show();
        });
    }

    // this is for changing the email: Firebase sends a link to the new address, and it switches after the link is tapped
    private void changeEmail() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String newEmail = etNewEmail.getText().toString().trim();
        String currentPass = etCurrentPassword.getText().toString();
        if (newEmail.isEmpty() || currentPass.isEmpty()) {
            Toast.makeText(this, "Enter your current password and the new email", Toast.LENGTH_SHORT).show();
            return;
        }

        // this is for confirming the current password before Firebase allows the change
        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), currentPass);
        user.reauthenticate(credential)
                .addOnSuccessListener(v -> user.verifyBeforeUpdateEmail(newEmail)
                        .addOnSuccessListener(v2 -> Toast.makeText(this,
                                "Check " + newEmail + " and tap the link to finish", Toast.LENGTH_LONG).show())
                        .addOnFailureListener(e ->
                                Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show()))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Wrong current password", Toast.LENGTH_SHORT).show());
    }

    // this is for changing the password
    private void changePassword() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String newPass = etNewPassword.getText().toString();
        String currentPass = etCurrentPassword.getText().toString();
        if (currentPass.isEmpty()) {
            Toast.makeText(this, "Enter your current password", Toast.LENGTH_SHORT).show();
            return;
        }
        if (newPass.length() < 6) {
            Toast.makeText(this, "New password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        // this is for confirming the current password, then saving the new one
        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), currentPass);
        user.reauthenticate(credential)
                .addOnSuccessListener(v -> user.updatePassword(newPass)
                        .addOnSuccessListener(v2 -> {
                            etNewPassword.setText("");
                            etCurrentPassword.setText("");
                            Toast.makeText(this, "Password changed", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show()))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Wrong current password", Toast.LENGTH_SHORT).show());
    }
}