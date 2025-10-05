package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.infesports.infamousesports.models.User;

public class ProfileActivity extends AppCompatActivity {
    private ImageView profilePicture;
    private TextView usernameText;
    private TextView emailText;
    private ImageView editProfilePicture;
    private ImageView editUsername;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private User currentUserData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_profile);

            // Initialize Firebase
            mAuth = FirebaseAuth.getInstance();
            mDatabase = FirebaseDatabase.getInstance().getReference();

            initViews();
            setupClickListeners();
            loadUserData();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading profile page", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            profilePicture = findViewById(R.id.profile_picture);
            usernameText = findViewById(R.id.username_text);
            emailText = findViewById(R.id.email_text);
            editProfilePicture = findViewById(R.id.edit_profile_picture);
            editUsername = findViewById(R.id.edit_username);
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        try {
            // Navigate back to home when app name is clicked
            findViewById(R.id.app_name_header).setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(ProfileActivity.this, HomeActivity.class);
                    startActivity(intent);
                    finish();
                } catch (Exception e) {
                    finish();
                }
            });

            // Profile icon dropdown menu
            View profileIcon = findViewById(R.id.profile_icon);
            if (profileIcon != null) {
                profileIcon.setOnClickListener(this::showProfileMenu);
            }

            // Edit profile picture
            if (editProfilePicture != null) {
                editProfilePicture.setOnClickListener(v ->
                    Toast.makeText(this, "Profile picture editing coming soon!", Toast.LENGTH_SHORT).show()
                );
            }

            // Edit username
            if (editUsername != null) {
                editUsername.setOnClickListener(v -> showEditUsernameDialog());
            }
        } catch (Exception e) {
            // Ignore click listener setup errors
        }
    }

    private void loadUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            // User not logged in, redirect to landing
            Intent intent = new Intent(ProfileActivity.this, LandingActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        // Load user data from Realtime Database
        mDatabase.child("users").child(currentUser.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            currentUserData = dataSnapshot.getValue(User.class);
                            if (currentUserData != null) {
                                displayUserData();
                            }
                        } else {
                            Toast.makeText(ProfileActivity.this, "User data not found", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Toast.makeText(ProfileActivity.this,
                                     "Error loading user data: " + databaseError.getMessage(),
                                     Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void displayUserData() {
        if (currentUserData == null) return;

        try {
            // Set username
            if (usernameText != null) {
                usernameText.setText(currentUserData.getUsername());
            }

            // Set email
            if (emailText != null) {
                emailText.setText(currentUserData.getEmailId());
            }

            // Load profile picture using Glide
            if (profilePicture != null && currentUserData.getProfileUrl() != null && !currentUserData.getProfileUrl().isEmpty()) {
                Glide.with(this)
                        .load(currentUserData.getProfileUrl())
                        .circleCrop()
                        .placeholder(R.drawable.ic_profile)
                        .error(R.drawable.ic_profile)
                        .into(profilePicture);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error displaying user data", Toast.LENGTH_SHORT).show();
        }
    }

    private void showEditUsernameDialog() {
        if (currentUserData == null) {
            Toast.makeText(this, "User data not loaded yet", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Edit Username");

            EditText input = new EditText(this);
            input.setText(currentUserData.getUsername());
            input.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            input.setHintTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            input.setBackgroundResource(R.drawable.edit_text_background);
            input.setPadding(48, 32, 48, 32);
            builder.setView(input);

            builder.setPositiveButton("Save", (dialog, which) -> {
                String newUsername = input.getText().toString().trim();
                if (!newUsername.isEmpty()) {
                    updateUsernameInDatabase(newUsername);
                }
            });

            builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

            AlertDialog dialog = builder.create();
            dialog.show();
        } catch (Exception e) {
            Toast.makeText(this, "Error opening edit dialog", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateUsernameInDatabase(String newUsername) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || currentUserData == null) return;

        // Update username in database
        mDatabase.child("users").child(currentUser.getUid()).child("username").setValue(newUsername)
                .addOnSuccessListener(aVoid -> {
                    currentUserData.setUsername(newUsername);
                    usernameText.setText(newUsername);
                    Toast.makeText(ProfileActivity.this, "Username updated successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ProfileActivity.this, "Failed to update username: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showProfileMenu(View view) {
        try {
            PopupMenu popup = new PopupMenu(this, view);
            popup.getMenuInflater().inflate(R.menu.profile_menu, popup.getMenu());

            // Hide Admin option if user is not an admin
            if (currentUserData != null && !"admin".equalsIgnoreCase(currentUserData.getRole())) {
                popup.getMenu().findItem(R.id.menu_admin).setVisible(false);
            }

            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.menu_profile) {
                    Toast.makeText(ProfileActivity.this, "You're already on the Profile page!", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    try {
                        Intent intent = new Intent(ProfileActivity.this, MyTeamActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(ProfileActivity.this, "My Team page coming soon!", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    // Double check user is admin before allowing access
                    if (currentUserData != null && "admin".equalsIgnoreCase(currentUserData.getRole())) {
                        try {
                            Intent intent = new Intent(ProfileActivity.this, AdminPanelActivity.class);
                            startActivity(intent);
                        } catch (Exception e) {
                            Toast.makeText(ProfileActivity.this, "Admin panel coming soon!", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(ProfileActivity.this, "Access denied: Admin only", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.menu_logout) {
                    logout();
                    return true;
                }
                return false;
            });

            popup.show();
        } catch (Exception e) {
            Toast.makeText(this, "Menu unavailable", Toast.LENGTH_SHORT).show();
        }
    }

    private void logout() {
        try {
            // Sign out from Firebase
            mAuth.signOut();

            Intent intent = new Intent(ProfileActivity.this, LandingActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            finish();
        }
    }
}
