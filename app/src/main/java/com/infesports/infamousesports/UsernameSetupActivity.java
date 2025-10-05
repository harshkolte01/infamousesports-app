package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.infesports.infamousesports.models.User;

import java.util.regex.Pattern;

public class UsernameSetupActivity extends AppCompatActivity {

    private static final String TAG = "UsernameSetupActivity";
    private EditText usernameInput;
    private TextView usernameError;
    private Button continueButton;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private FirebaseUser currentUser;

    // Username must start with a letter, and can contain letters, numbers, _, -, .
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z][a-zA-Z0-9_.-]*$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_username_setup);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();
        currentUser = mAuth.getCurrentUser();

        // Initialize views
        usernameInput = findViewById(R.id.username_input);
        usernameError = findViewById(R.id.username_error);
        continueButton = findViewById(R.id.continue_button);
        progressBar = findViewById(R.id.progress_bar);

        // If no user is signed in, go back to landing
        if (currentUser == null) {
            Log.e(TAG, "No user signed in, redirecting to landing");
            navigateToLanding();
            return;
        }

        Log.d(TAG, "User signed in, UID: " + currentUser.getUid());

        continueButton.setOnClickListener(v -> validateAndSaveUsername());
    }

    private void validateAndSaveUsername() {
        String username = usernameInput.getText().toString().trim();

        Log.d(TAG, "Validating username: " + username);

        // Validate username
        if (TextUtils.isEmpty(username)) {
            showError("Username cannot be empty");
            return;
        }

        if (!USERNAME_PATTERN.matcher(username).matches()) {
            showError("Username must start with a letter and can only contain letters, numbers, _, -, .");
            return;
        }

        if (username.length() < 3) {
            showError("Username must be at least 3 characters long");
            return;
        }

        if (username.length() > 20) {
            showError("Username must be less than 20 characters");
            return;
        }

        // Check if username is unique
        checkUsernameUniqueness(username);
    }

    private void checkUsernameUniqueness(String username) {
        showLoading(true);
        hideError();

        Log.d(TAG, "Checking username uniqueness: " + username);

        // Query to check if username already exists
        Query query = mDatabase.child("users").orderByChild("username").equalTo(username);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Username already exists
                    Log.d(TAG, "Username already taken: " + username);
                    showLoading(false);
                    showError("Username already taken. Please choose another one.");
                } else {
                    // Username is unique, save user data
                    Log.d(TAG, "Username is unique, saving user data");
                    saveUserToDatabase(username);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                showLoading(false);
                Log.e(TAG, "Error checking username uniqueness", databaseError.toException());
                showError("Error checking username: " + databaseError.getMessage());
            }
        });
    }

    private void saveUserToDatabase(String username) {
        if (currentUser == null) {
            showLoading(false);
            Log.e(TAG, "Current user is null when trying to save");
            showError("User authentication error. Please try again.");
            return;
        }

        String userId = currentUser.getUid();
        // Handle both Google Sign-In and anonymous authentication
        String email = currentUser.getEmail();
        if (email == null || email.isEmpty()) {
            email = username + "@test.com"; // Temporary email for testing
        }
        String profileUrl = currentUser.getPhotoUrl() != null ? currentUser.getPhotoUrl().toString() : "";
        long createdAt = System.currentTimeMillis();

        Log.d(TAG, "Saving user to Realtime Database:");
        Log.d(TAG, "  UserID: " + userId);
        Log.d(TAG, "  Username: " + username);
        Log.d(TAG, "  Email: " + email);
        Log.d(TAG, "  ProfileURL: " + profileUrl);

        User user = new User(userId, username, email, profileUrl, "gamer", createdAt);

        // Save to Realtime Database under users/{userId}
        mDatabase.child("users").child(userId).setValue(user)
                .addOnSuccessListener(aVoid -> {
                    showLoading(false);
                    Log.d(TAG, "User data saved successfully to Realtime Database");
                    Toast.makeText(UsernameSetupActivity.this, "Welcome, " + username + "!", Toast.LENGTH_SHORT).show();
                    navigateToHome();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Failed to save user data to Realtime Database", e);
                    showError("Failed to create account: " + e.getMessage());
                    Toast.makeText(UsernameSetupActivity.this, "Error saving data. Please try again.", Toast.LENGTH_LONG).show();
                });
    }

    private void showError(String message) {
        usernameError.setText(message);
        usernameError.setVisibility(View.VISIBLE);
        Log.w(TAG, "Showing error: " + message);
    }

    private void hideError() {
        usernameError.setVisibility(View.GONE);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        continueButton.setEnabled(!show);
        usernameInput.setEnabled(!show);
    }

    private void navigateToHome() {
        Log.d(TAG, "Navigating to home");
        Intent intent = new Intent(UsernameSetupActivity.this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToLanding() {
        Log.d(TAG, "Navigating to landing");
        Intent intent = new Intent(UsernameSetupActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
