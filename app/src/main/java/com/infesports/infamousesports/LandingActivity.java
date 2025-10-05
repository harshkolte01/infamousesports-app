package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LandingActivity extends AppCompatActivity {

    private static final String TAG = "LandingActivity";
    private static final int RC_SIGN_IN = 9001;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private GoogleSignInClient mGoogleSignInClient;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landing);

        // Initialize Firebase Auth and Realtime Database
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Initialize progress bar
        progressBar = findViewById(R.id.progress_bar);
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }

        // Configure Google Sign In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        // Note: Authentication state checking is now handled by SplashActivity
        // Users only reach this activity if they need to sign in

        findViewById(R.id.sign_in_button).setOnClickListener(v -> signInWithGoogle());
    }

    private void signInWithGoogle() {
        showLoading(true);
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                Log.d(TAG, "Google Sign In successful: " + account.getEmail());
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                showLoading(false);
                Log.e(TAG, "Google sign in failed: " + e.getStatusCode(), e);
                Toast.makeText(this, "Google sign in failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            showLoading(false);
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        Log.d(TAG, "Authenticating with Firebase...");
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Firebase authentication successful");
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            Log.d(TAG, "User UID: " + user.getUid() + ", Email: " + user.getEmail());
                            checkUserAndNavigate(user);
                        } else {
                            showLoading(false);
                            Log.e(TAG, "User is null after successful authentication");
                            Toast.makeText(this, "Authentication error: User is null", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        showLoading(false);
                        Log.e(TAG, "Firebase authentication failed", task.getException());
                        Toast.makeText(this, "Authentication Failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void checkUserAndNavigate(FirebaseUser user) {
        if (user == null) {
            showLoading(false);
            return;
        }

        Log.d(TAG, "Checking if user exists in Realtime Database: " + user.getUid());

        // Check if user exists in Realtime Database
        mDatabase.child("users").child(user.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        showLoading(false);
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
                        showLoading(false);
                        Log.e(TAG, "Error checking user in database", databaseError.toException());
                        Toast.makeText(LandingActivity.this,
                                     "Error checking user data: " + databaseError.getMessage(),
                                     Toast.LENGTH_LONG).show();

                        // Since we got an error, assume new user and navigate to setup
                        Log.d(TAG, "Assuming new user due to error, navigating to username setup");
                        navigateToUsernameSetup();
                    }
                });
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    private void navigateToUsernameSetup() {
        Intent intent = new Intent(LandingActivity.this, UsernameSetupActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToHome() {
        Intent intent = new Intent(LandingActivity.this, HomeActivity.class);
        startActivity(intent);
        finish();
    }
}
