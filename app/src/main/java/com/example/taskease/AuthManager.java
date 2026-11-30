package com.example.taskease;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.FirebaseTooManyRequestsException;

// this is for keeping every Firebase Authentication call in one place (login, sign up, sign out, reset)
public class AuthManager {

    // this is for the small cache the Profile screen reads (name + email of the signed-in user)
    private static final String USER_PREFS = "taskease_user";

    public interface Callback { void onResult(boolean success, String message); }

    private static AuthManager instance;
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private AuthManager() { }

    public static AuthManager getInstance() {
        if (instance == null) instance = new AuthManager();
        return instance;
    }

    // this is for checking if someone is already signed in (Firebase remembers this between app launches)
    public boolean isSignedIn() {
        return auth.getCurrentUser() != null;
    }

    @Nullable
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    // this is for creating a new account, saving the full name, and caching the session
    public void signUp(Context ctx, String name, String email, String password, Callback cb) {
        Context app = ctx.getApplicationContext();
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    if (user == null) {
                        cb.onResult(false, "Something went wrong. Please try again.");
                        return;
                    }
                    UserProfileChangeRequest request = new UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build();
                    // the account already exists at this point, so we continue even if saving the name fails
                    user.updateProfile(request).addOnCompleteListener(task -> {
                        cacheSession(app, name, email);
                        cb.onResult(true, "Account created");
                    });
                })
                .addOnFailureListener(e -> cb.onResult(false, friendlyError(e)));
    }

    // this is for logging in with an existing account
    public void login(Context ctx, String email, String password, Callback cb) {
        Context app = ctx.getApplicationContext();
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    String name = (user != null && user.getDisplayName() != null
                            && !user.getDisplayName().isEmpty())
                            ? user.getDisplayName()
                            : email.substring(0, email.indexOf('@'));
                    cacheSession(app, name, email);
                    cb.onResult(true, "Welcome back");
                })
                .addOnFailureListener(e -> cb.onResult(false, friendlyError(e)));
    }

    // this is for emailing a password reset link
    public void sendPasswordReset(String email, Callback cb) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(v -> cb.onResult(true, "Reset link sent to " + email))
                .addOnFailureListener(e -> cb.onResult(false, friendlyError(e)));
    }

    // this is for signing out and wiping the cached name/email
    public void signOut(Context ctx) {
        auth.signOut();
        ctx.getApplicationContext().getSharedPreferences(USER_PREFS, Context.MODE_PRIVATE)
                .edit().clear().apply();
    }

    // this is for saving the name and email so the Profile screen can show them
    private void cacheSession(Context app, String name, String email) {
        SharedPreferences prefs = app.getSharedPreferences(USER_PREFS, Context.MODE_PRIVATE);
        prefs.edit().putString("user_name", name).putString("user_email", email).apply();
    }

    // this is for turning Firebase errors into messages a student can understand
    private String friendlyError(Exception e) {
        if (e instanceof FirebaseAuthWeakPasswordException)
            return "Password is too weak. Use at least 6 characters.";
        if (e instanceof FirebaseAuthUserCollisionException)
            return "An account with this email already exists.";
        if (e instanceof FirebaseAuthInvalidUserException)
            return "No account found with this email.";
        if (e instanceof FirebaseAuthInvalidCredentialsException)
            return "Incorrect email or password.";
        if (e instanceof FirebaseTooManyRequestsException)
            return "Too many attempts. Please wait a moment and try again.";
        if (e instanceof FirebaseNetworkException)
            return "No internet connection. Check your network and try again.";
        return e.getMessage() != null ? e.getMessage() : "Something went wrong. Please try again.";
    }
}
