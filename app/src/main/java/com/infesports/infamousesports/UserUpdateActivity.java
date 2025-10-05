package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.infesports.infamousesports.models.User;

public class UserUpdateActivity extends AppCompatActivity {
    private static final String TAG = "UserUpdateActivity";

    private EditText searchUserInput;
    private CardView userDetailsCard;
    private ImageView userProfileImage;
    private TextView userUsernameText, userEmailText, userRoleText;
    private Button grantAdminButton, degradeRoleButton;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private User foundUser;
    private String foundUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_user_update);

            // Initialize Firebase
            mAuth = FirebaseAuth.getInstance();
            mDatabase = FirebaseDatabase.getInstance().getReference();

            // Check if current user is admin
            checkAdminAccess();

            initViews();
            setupClickListeners();
            hideUserDetails();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading User Update page", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void checkAdminAccess() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please sign in first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Verify admin role
        mDatabase.child("users").child(currentUser.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            User currentUserData = dataSnapshot.getValue(User.class);
                            if (currentUserData == null || !"admin".equalsIgnoreCase(currentUserData.getRole())) {
                                Toast.makeText(UserUpdateActivity.this, "Access denied: Admin only", Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        } else {
                            Toast.makeText(UserUpdateActivity.this, "User data not found", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Toast.makeText(UserUpdateActivity.this, "Error verifying admin access", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
    }

    private void initViews() {
        try {
            searchUserInput = findViewById(R.id.search_user_input);
            userDetailsCard = findViewById(R.id.user_details_card);
            userProfileImage = findViewById(R.id.user_profile_image);
            userUsernameText = findViewById(R.id.user_username_text);
            userEmailText = findViewById(R.id.user_email_text);
            userRoleText = findViewById(R.id.user_role_text);
            grantAdminButton = findViewById(R.id.grant_admin_button);
            degradeRoleButton = findViewById(R.id.degrade_role_button);
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        try {
            // Header navigation
            findViewById(R.id.app_name_header).setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(UserUpdateActivity.this, HomeActivity.class);
                    startActivity(intent);
                    finish();
                } catch (Exception e) {
                    finish();
                }
            });

            View profileIcon = findViewById(R.id.profile_icon);
            if (profileIcon != null) {
                profileIcon.setOnClickListener(this::showProfileMenu);
            }

            // Search button
            Button searchButton = findViewById(R.id.search_button);
            if (searchButton != null) {
                searchButton.setOnClickListener(v -> searchUser());
            }

            // Grant Admin button
            if (grantAdminButton != null) {
                grantAdminButton.setOnClickListener(v -> updateUserRole("admin"));
            }

            // Degrade Role button
            if (degradeRoleButton != null) {
                degradeRoleButton.setOnClickListener(v -> updateUserRole("gamer"));
            }

        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
        }
    }

    private void searchUser() {
        try {
            String searchQuery = searchUserInput.getText().toString().trim().toLowerCase();

            if (searchQuery.isEmpty()) {
                Toast.makeText(this, "Please enter email to search", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate email format
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(searchQuery).matches()) {
                Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
                return;
            }

            hideUserDetails();
            Toast.makeText(this, "Searching user...", Toast.LENGTH_SHORT).show();

            // Search user by email in Firebase
            mDatabase.child("users").orderByChild("emailId").equalTo(searchQuery)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            if (dataSnapshot.exists()) {
                                // User found
                                for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                                    foundUserId = userSnapshot.getKey();
                                    foundUser = userSnapshot.getValue(User.class);
                                    if (foundUser != null) {
                                        displayUserDetails(foundUser);
                                        return;
                                    }
                                }
                            } else {
                                // User not found
                                Toast.makeText(UserUpdateActivity.this,
                                    "User not found with email: " + searchQuery,
                                    Toast.LENGTH_LONG).show();
                                hideUserDetails();
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                            Log.e(TAG, "Error searching user", databaseError.toException());
                            Toast.makeText(UserUpdateActivity.this,
                                "Error searching user. Please try again.",
                                Toast.LENGTH_SHORT).show();
                        }
                    });

        } catch (Exception e) {
            Log.e(TAG, "Error in searchUser", e);
            Toast.makeText(this, "Error searching user", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayUserDetails(User user) {
        try {
            if (userDetailsCard != null) {
                userDetailsCard.setVisibility(View.VISIBLE);
            }

            // Set user information
            if (userUsernameText != null) {
                userUsernameText.setText(user.getUsername() != null ? user.getUsername() : "N/A");
            }

            if (userEmailText != null) {
                userEmailText.setText(user.getEmailId() != null ? user.getEmailId() : "N/A");
            }

            if (userRoleText != null) {
                String role = user.getRole() != null ? user.getRole() : "gamer";
                userRoleText.setText(role.substring(0, 1).toUpperCase() + role.substring(1).toLowerCase());
            }

            // Load profile image using Glide instead of Picasso
            if (userProfileImage != null && user.getProfileUrl() != null && !user.getProfileUrl().isEmpty()) {
                Glide.with(this)
                        .load(user.getProfileUrl())
                        .placeholder(R.drawable.ic_profile_avatar)
                        .error(R.drawable.ic_profile_avatar)
                        .into(userProfileImage);
            } else if (userProfileImage != null) {
                userProfileImage.setImageResource(R.drawable.ic_profile_avatar);
            }

            // Update button visibility based on current role
            updateButtonVisibility(user.getRole());

        } catch (Exception e) {
            Log.e(TAG, "Error displaying user details", e);
            Toast.makeText(this, "Error displaying user details", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateButtonVisibility(String currentRole) {
        if (grantAdminButton == null || degradeRoleButton == null) return;

        if ("admin".equalsIgnoreCase(currentRole)) {
            // User is admin - show degrade button, hide grant admin button
            grantAdminButton.setVisibility(View.GONE);
            degradeRoleButton.setVisibility(View.VISIBLE);
            degradeRoleButton.setText("Degrade to Gamer");
        } else {
            // User is gamer - show grant admin button, hide degrade button
            grantAdminButton.setVisibility(View.VISIBLE);
            degradeRoleButton.setVisibility(View.GONE);
            grantAdminButton.setText("Grant Admin Role");
        }
    }

    private void updateUserRole(String newRole) {
        if (foundUser == null || foundUserId == null) {
            Toast.makeText(this, "No user selected", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentRole = foundUser.getRole() != null ? foundUser.getRole().toLowerCase() : "gamer";

        if (currentRole.equals(newRole.toLowerCase())) {
            Toast.makeText(this, "User already has " + newRole + " role", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update role in Firebase
        mDatabase.child("users").child(foundUserId).child("role").setValue(newRole.toLowerCase())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User role updated successfully");
                    foundUser.setRole(newRole.toLowerCase());

                    String message = newRole.equalsIgnoreCase("admin") ?
                        "User promoted to Admin successfully!" :
                        "User role changed to Gamer successfully!";

                    Toast.makeText(UserUpdateActivity.this, message, Toast.LENGTH_SHORT).show();

                    // Refresh the displayed user details
                    displayUserDetails(foundUser);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating user role", e);
                    Toast.makeText(UserUpdateActivity.this,
                        "Error updating user role. Please try again.",
                        Toast.LENGTH_SHORT).show();
                });
    }

    private void hideUserDetails() {
        if (userDetailsCard != null) {
            userDetailsCard.setVisibility(View.GONE);
        }
        foundUser = null;
        foundUserId = null;
    }

    private void showProfileMenu(View view) {
        try {
            PopupMenu popup = new PopupMenu(this, view);
            popup.getMenuInflater().inflate(R.menu.profile_menu, popup.getMenu());

            // Always show admin option since this is admin panel
            popup.getMenu().findItem(R.id.menu_admin).setVisible(true);

            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.menu_profile) {
                    startActivity(new Intent(UserUpdateActivity.this, ProfileActivity.class));
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    startActivity(new Intent(UserUpdateActivity.this, MyTeamActivity.class));
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    startActivity(new Intent(UserUpdateActivity.this, AdminPanelActivity.class));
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
        mAuth.signOut();
        Intent intent = new Intent(UserUpdateActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
