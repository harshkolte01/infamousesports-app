package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SplashActivity extends AppCompatActivity {
    private static final String TAG = "SplashActivity";
    private static final int SPLASH_DELAY = 2000; // 2 seconds

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Add a delay for splash screen effect, then check authentication
        new Handler().postDelayed(this::checkAuthenticationState, SPLASH_DELAY);
    }

    private void checkAuthenticationState() {
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            // User is signed in, check if they exist in database
            Log.d(TAG, "User is signed in: " + currentUser.getEmail());
            checkUserInDatabaseAndNavigate(currentUser);
        } else {
            // User is not signed in, go to landing page
            Log.d(TAG, "User is not signed in, navigating to landing page");
            navigateToLanding();
        }
    }

    private void checkUserInDatabaseAndNavigate(FirebaseUser user) {
        mDatabase.child("users").child(user.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            // User exists in database, go directly to home
                            Log.d(TAG, "User found in database, navigating to home");
                            navigateToHome();
                        } else {
                            // User signed in but not in database, go to username setup
                            Log.d(TAG, "User signed in but not in database, navigating to username setup");
                            navigateToUsernameSetup();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error checking user in database", databaseError.toException());
                        // On error, go to landing page to be safe
                        navigateToLanding();
                    }
                });
    }

    private void navigateToLanding() {
        Intent intent = new Intent(SplashActivity.this, LandingActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToUsernameSetup() {
        Intent intent = new Intent(SplashActivity.this, UsernameSetupActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToHome() {
        Intent intent = new Intent(SplashActivity.this, HomeActivity.class);
        startActivity(intent);
        finish();
    }
}
