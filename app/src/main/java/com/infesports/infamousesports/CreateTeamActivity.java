package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.infesports.infamousesports.models.Team;
import com.infesports.infamousesports.models.User;

import java.util.Random;

public class CreateTeamActivity extends AppCompatActivity {
    private static final String TAG = "CreateTeamActivity";

    private EditText teamNameInput;
    private ImageView teamLogoPreview;
    private Spinner gameSpinner;
    private TextView player1UsernameText;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private User currentUserData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_create_team);

            // Initialize Firebase
            mAuth = FirebaseAuth.getInstance();
            mDatabase = FirebaseDatabase.getInstance().getReference();

            // Check authentication
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser == null) {
                Toast.makeText(this, "Please sign in first", Toast.LENGTH_SHORT).show();
                navigateToLanding();
                return;
            }

            initViews();
            setupGameSpinner();
            loadUserData();
            setupClickListeners();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading Create Team page", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            teamNameInput = findViewById(R.id.team_name_input);
            teamLogoPreview = findViewById(R.id.team_logo_preview);
            gameSpinner = findViewById(R.id.game_spinner);
            player1UsernameText = findViewById(R.id.player_1_username);
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        mDatabase.child("users").child(currentUser.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            currentUserData = dataSnapshot.getValue(User.class);
                            if (currentUserData != null && player1UsernameText != null) {
                                // Display current user's username as Player 1
                                player1UsernameText.setText(currentUserData.getUsername());
                            }
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error loading user data", databaseError.toException());
                        if (player1UsernameText != null) {
                            player1UsernameText.setText("Unknown");
                        }
                    }
                });
    }

    private void setupGameSpinner() {
        try {
            String[] games = {"Select Game", "BGMI", "FREE FIRE", "VALORANT"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item_game,
                games
            );
            adapter.setDropDownViewResource(R.layout.spinner_dropdown_item_game);
            gameSpinner.setAdapter(adapter);
        } catch (Exception e) {
            Toast.makeText(this, "Error setting up game selector", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        try {
            findViewById(R.id.app_name_header).setOnClickListener(v -> {
                Intent intent = new Intent(CreateTeamActivity.this, HomeActivity.class);
                startActivity(intent);
                finish();
            });

            View profileIcon = findViewById(R.id.profile_icon);
            if (profileIcon != null) {
                profileIcon.setOnClickListener(this::showProfileMenu);
            }

            findViewById(R.id.upload_logo_button).setOnClickListener(v -> {
                Toast.makeText(this, "Logo upload coming soon!", Toast.LENGTH_SHORT).show();
            });

            findViewById(R.id.create_team_final_button).setOnClickListener(v -> createTeam());

            findViewById(R.id.back_button).setOnClickListener(v -> finish());

        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
        }
    }

    private void createTeam() {
        try {
            String teamName = teamNameInput.getText().toString().trim();
            String selectedGame = gameSpinner.getSelectedItem().toString();

            if (teamName.isEmpty()) {
                Toast.makeText(this, "Team name is required!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedGame.equals("Select Game")) {
                Toast.makeText(this, "Please select a game!", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser == null || currentUserData == null) {
                Toast.makeText(this, "Please sign in first", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if user already has a team for this game
            checkExistingTeam(currentUser.getUid(), selectedGame, teamName);

        } catch (Exception e) {
            Toast.makeText(this, "Error creating team", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Error in createTeam", e);
        }
    }

    private void checkExistingTeam(String userId, String game, String teamName) {
        mDatabase.child("userTeams").child(userId).child(game)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            Toast.makeText(CreateTeamActivity.this,
                                "You already have a team for " + game + "!",
                                Toast.LENGTH_LONG).show();
                        } else {
                            saveTeamToDatabase(teamName, game, userId);
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Toast.makeText(CreateTeamActivity.this,
                            "Error checking existing team",
                            Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveTeamToDatabase(String teamName, String game, String userId) {
        String teamCode = generateTeamCode();
        String teamId = mDatabase.child("teams").push().getKey();

        if (teamId == null) {
            Toast.makeText(this, "Error generating team ID", Toast.LENGTH_SHORT).show();
            return;
        }

        Team team = new Team(
            teamId,
            teamName,
            teamCode,
            game,
            userId,
            currentUserData.getUsername(),
            "",
            System.currentTimeMillis()
        );

        Log.d(TAG, "Creating team: " + teamName + " for game: " + game + " with code: " + teamCode);

        // Save team data
        mDatabase.child("teams").child(teamId).setValue(team)
                .addOnSuccessListener(aVoid -> {
                    // Link team to user
                    mDatabase.child("userTeams").child(userId).child(game).setValue(teamId)
                            .addOnSuccessListener(aVoid2 -> {
                                // Link team code for joining
                                mDatabase.child("teamCodes").child(teamCode).setValue(teamId)
                                        .addOnSuccessListener(aVoid3 -> {
                                            Log.d(TAG, "Team created successfully");
                                            Toast.makeText(CreateTeamActivity.this,
                                                "Team created successfully!",
                                                Toast.LENGTH_SHORT).show();

                                            // Navigate to team info
                                            Intent intent = new Intent(CreateTeamActivity.this, TeamInfoActivity.class);
                                            intent.putExtra("teamId", teamId);
                                            intent.putExtra("game", game);
                                            startActivity(intent);
                                            finish();
                                        })
                                        .addOnFailureListener(e -> {
                                            Log.e(TAG, "Error saving team code", e);
                                            Toast.makeText(CreateTeamActivity.this,
                                                "Error saving team code",
                                                Toast.LENGTH_SHORT).show();
                                        });
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error linking team to user", e);
                                Toast.makeText(CreateTeamActivity.this,
                                    "Error linking team to user",
                                    Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error creating team", e);
                    Toast.makeText(CreateTeamActivity.this,
                        "Error creating team: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
                });
    }

    private String generateTeamCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 6; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }

    private void showProfileMenu(View view) {
        try {
            PopupMenu popup = new PopupMenu(this, view);
            popup.getMenuInflater().inflate(R.menu.profile_menu, popup.getMenu());

            // Hide Admin option if user is not an admin
            if (currentUserData == null || !"admin".equalsIgnoreCase(currentUserData.getRole())) {
                popup.getMenu().findItem(R.id.menu_admin).setVisible(false);
            }

            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.menu_profile) {
                    startActivity(new Intent(CreateTeamActivity.this, ProfileActivity.class));
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    startActivity(new Intent(CreateTeamActivity.this, MyTeamActivity.class));
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    if (currentUserData != null && "admin".equalsIgnoreCase(currentUserData.getRole())) {
                        startActivity(new Intent(CreateTeamActivity.this, AdminPanelActivity.class));
                    } else {
                        Toast.makeText(CreateTeamActivity.this, "Access denied: Admin only", Toast.LENGTH_SHORT).show();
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
        mAuth.signOut();
        Intent intent = new Intent(CreateTeamActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToLanding() {
        Intent intent = new Intent(CreateTeamActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
