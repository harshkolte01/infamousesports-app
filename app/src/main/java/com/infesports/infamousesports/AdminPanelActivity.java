package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class AdminPanelActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_admin_panel);
            setupClickListeners();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading Admin Panel", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupClickListeners() {
        try {
            // Header navigation
            findViewById(R.id.app_name_header).setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(AdminPanelActivity.this, HomeActivity.class);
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

            // User Update Card
            CardView userUpdateCard = findViewById(R.id.user_update_card);
            if (userUpdateCard != null) {
                userUpdateCard.setOnClickListener(v -> {
                    Intent intent = new Intent(AdminPanelActivity.this, UserUpdateActivity.class);
                    startActivity(intent);
                });
            }

            // Create Tournament Card
            CardView createTournamentCard = findViewById(R.id.create_tournament_card);
            if (createTournamentCard != null) {
                createTournamentCard.setOnClickListener(v -> {
                    Intent intent = new Intent(AdminPanelActivity.this, CreateTournamentActivity.class);
                    startActivity(intent);
                });
            }

            // Manage Tournament Card
            CardView manageTournamentCard = findViewById(R.id.manage_tournament_card);
            if (manageTournamentCard != null) {
                manageTournamentCard.setOnClickListener(v -> {
                    Intent intent = new Intent(AdminPanelActivity.this, ManageTournamentActivity.class);
                    startActivity(intent);
                });
            }

        } catch (Exception e) {
            // Ignore click listener errors
        }
    }

    private void showProfileMenu(View view) {
        try {
            PopupMenu popup = new PopupMenu(this, view);
            popup.getMenuInflater().inflate(R.menu.profile_menu, popup.getMenu());

            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.menu_profile) {
                    try {
                        Intent intent = new Intent(AdminPanelActivity.this, ProfileActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(AdminPanelActivity.this, "Profile page coming soon!", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    try {
                        Intent intent = new Intent(AdminPanelActivity.this, MyTeamActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(AdminPanelActivity.this, "My Team page coming soon!", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    // Already on admin page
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
            Intent intent = new Intent(AdminPanelActivity.this, LandingActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            finish();
        }
    }
}
