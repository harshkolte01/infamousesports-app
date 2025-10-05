package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LandingActivitySimple extends AppCompatActivity {

    private static final String TAG = "LandingActivitySimple";
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landing);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();
        progressBar = findViewById(R.id.progress_bar);

        Button signInButton = findViewById(R.id.sign_in_button);
        signInButton.setOnClickListener(v -> {
            // For testing: Sign in anonymously to test Realtime Database
            testAnonymousSignIn();
        });

        // Check if already signed in
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            Log.d(TAG, "User already signed in: " + currentUser.getUid());
            checkUserAndNavigate(currentUser);
        }
    }

    private void testAnonymousSignIn() {
        Log.d(TAG, "Testing anonymous sign-in for Realtime Database testing");
        progressBar.setVisibility(android.view.View.VISIBLE);

        mAuth.signInAnonymously()
                .addOnCompleteListener(this, task -> {
                    progressBar.setVisibility(android.view.View.GONE);
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Anonymous sign-in successful");
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            Log.d(TAG, "User UID: " + user.getUid());
                            Toast.makeText(this, "Test sign-in successful!", Toast.LENGTH_SHORT).show();
                            checkUserAndNavigate(user);
                        }
                    } else {
                        Log.e(TAG, "Anonymous sign-in failed", task.getException());

                        // Show detailed error message
                        String errorMsg = "Sign-in failed";
                        if (task.getException() != null) {
                            errorMsg = task.getException().getMessage();
                            Log.e(TAG, "Error details: " + errorMsg);
                        }

                        // Show instructions to enable anonymous auth
                        Toast.makeText(this,
                                "Please enable Anonymous Authentication in Firebase Console:\n" +
                                        "Authentication → Sign-in method → Anonymous → Enable",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void checkUserAndNavigate(FirebaseUser user) {
        if (user == null) return;

        Log.d(TAG, "Checking if user exists in Realtime Database: " + user.getUid());
        progressBar.setVisibility(android.view.View.VISIBLE);

        // Check if user exists in Realtime Database
        mDatabase.child("users").child(user.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        progressBar.setVisibility(android.view.View.GONE);
                        if (dataSnapshot.exists()) {
                            Log.d(TAG, "User found in database, navigating to home");
                            navigateToHome();
                        } else {
                            Log.d(TAG, "User not found in database, navigating to username setup");
                            navigateToUsernameSetup();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        progressBar.setVisibility(android.view.View.GONE);
                        Log.e(TAG, "Error checking user in database", databaseError.toException());
                        Toast.makeText(LandingActivitySimple.this,
                                "Error checking user data: " + databaseError.getMessage(),
                                Toast.LENGTH_LONG).show();
                        // Assume new user and navigate to setup
                        navigateToUsernameSetup();
                    }
                });
    }

    private void navigateToUsernameSetup() {
        Intent intent = new Intent(LandingActivitySimple.this, UsernameSetupActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToHome() {
        Intent intent = new Intent(LandingActivitySimple.this, HomeActivity.class);
        startActivity(intent);
        finish();
    }
}
