package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.PopupMenu;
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

public class JoinTeamActivity extends AppCompatActivity {
    private static final String TAG = "JoinTeamActivity";

    private EditText teamCodeInput;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private User currentUserData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_join_team);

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
            loadUserData();
            setupClickListeners();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading Join Team page", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            teamCodeInput = findViewById(R.id.team_code_input);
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
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error loading user data", databaseError.toException());
                    }
                });
    }

    private void setupClickListeners() {
        try {
            findViewById(R.id.app_name_header).setOnClickListener(v -> {
                Intent intent = new Intent(JoinTeamActivity.this, HomeActivity.class);
                startActivity(intent);
                finish();
            });

            View profileIcon = findViewById(R.id.profile_icon);
            if (profileIcon != null) {
                profileIcon.setOnClickListener(this::showProfileMenu);
            }

            findViewById(R.id.join_team_final_button).setOnClickListener(v -> joinTeam());
            findViewById(R.id.back_button).setOnClickListener(v -> finish());

        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
        }
    }

    private void joinTeam() {
        try {
            String teamCode = teamCodeInput.getText().toString().trim().toUpperCase();

            if (teamCode.isEmpty()) {
                Toast.makeText(this, "Team code is required!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (teamCode.length() != 6) {
                Toast.makeText(this, "Team code must be 6 characters!", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser == null || currentUserData == null) {
                Toast.makeText(this, "Please sign in first", Toast.LENGTH_SHORT).show();
                return;
            }

            // Find team by code
            findTeamByCode(teamCode, currentUser.getUid());

        } catch (Exception e) {
            Toast.makeText(this, "Error joining team", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Error in joinTeam", e);
        }
    }

    private void findTeamByCode(String teamCode, String userId) {
        mDatabase.child("teamCodes").child(teamCode)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            String teamId = dataSnapshot.getValue(String.class);
                            if (teamId != null) {
                                loadTeamAndJoin(teamId, userId);
                            } else {
                                Toast.makeText(JoinTeamActivity.this,
                                    "Invalid team code!",
                                    Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(JoinTeamActivity.this,
                                "Team code not found!",
                                Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Toast.makeText(JoinTeamActivity.this,
                            "Error finding team",
                            Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadTeamAndJoin(String teamId, String userId) {
        mDatabase.child("teams").child(teamId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            Team team = dataSnapshot.getValue(Team.class);
                            if (team != null) {
                                joinExistingTeam(team, userId);
                            }
                        } else {
                            Toast.makeText(JoinTeamActivity.this,
                                "Team not found!",
                                Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Toast.makeText(JoinTeamActivity.this,
                            "Error loading team",
                            Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void joinExistingTeam(Team team, String userId) {
        // Check if user is already in the team
        if (team.getPlayer1Id().equals(userId) ||
            team.getPlayer2Id().equals(userId) ||
            team.getPlayer3Id().equals(userId) ||
            team.getPlayer4Id().equals(userId)) {
            Toast.makeText(this, "You are already in this team!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if user already has a team for this game
        mDatabase.child("userTeams").child(userId).child(team.getGame())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            Toast.makeText(JoinTeamActivity.this,
                                "You already have a team for " + team.getGame() + "!",
                                Toast.LENGTH_LONG).show();
                        } else {
                            addPlayerToTeam(team, userId);
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Toast.makeText(JoinTeamActivity.this,
                            "Error checking existing team",
                            Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void addPlayerToTeam(Team team, String userId) {
        String playerSlot = null;
        String playerIdField = null;
        String playerNameField = null;

        // Find empty slot
        if (team.getPlayer2Id() == null || team.getPlayer2Id().isEmpty()) {
            playerSlot = "player2";
            playerIdField = "player2Id";
            playerNameField = "player2Name";
        } else if (team.getPlayer3Id() == null || team.getPlayer3Id().isEmpty()) {
            playerSlot = "player3";
            playerIdField = "player3Id";
            playerNameField = "player3Name";
        } else if (team.getPlayer4Id() == null || team.getPlayer4Id().isEmpty()) {
            playerSlot = "player4";
            playerIdField = "player4Id";
            playerNameField = "player4Name";
        } else {
            Toast.makeText(this, "Team is full!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update team with new player
        String finalPlayerIdField = playerIdField;
        String finalPlayerNameField = playerNameField;
        mDatabase.child("teams").child(team.getTeamId()).child(finalPlayerIdField).setValue(userId)
                .addOnSuccessListener(aVoid -> {
                    mDatabase.child("teams").child(team.getTeamId()).child(finalPlayerNameField)
                            .setValue(currentUserData.getUsername())
                            .addOnSuccessListener(aVoid2 -> {
                                // Link team to user
                                mDatabase.child("userTeams").child(userId).child(team.getGame())
                                        .setValue(team.getTeamId())
                                        .addOnSuccessListener(aVoid3 -> {
                                            Log.d(TAG, "Successfully joined team");

                                            // Send notification to team leader
                                            sendNotificationToTeamLeader(team, currentUserData.getUsername());

                                            Toast.makeText(JoinTeamActivity.this,
                                                "Successfully joined team!",
                                                Toast.LENGTH_SHORT).show();

                                            // Navigate to team info
                                            Intent intent = new Intent(JoinTeamActivity.this, TeamInfoActivity.class);
                                            intent.putExtra("teamId", team.getTeamId());
                                            intent.putExtra("game", team.getGame());
                                            startActivity(intent);
                                            finish();
                                        })
                                        .addOnFailureListener(e -> {
                                            Log.e(TAG, "Error linking team to user", e);
                                            Toast.makeText(JoinTeamActivity.this,
                                                "Error joining team",
                                                Toast.LENGTH_SHORT).show();
                                        });
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error adding player to team", e);
                    Toast.makeText(this, "Error joining team", Toast.LENGTH_SHORT).show();
                });
    }

    private void sendNotificationToTeamLeader(Team team, String newPlayerName) {
        // Use the NotificationService to send notification to team leader
        NotificationService.sendTeamJoinNotification(
            team.getTeamLeaderId(),
            newPlayerName,
            team.getTeamName(),
            team.getGame(),
            team.getTeamId()
        );

        Log.d(TAG, "Notification sent to team leader: " + team.getTeamLeaderName());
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
                    startActivity(new Intent(JoinTeamActivity.this, ProfileActivity.class));
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    startActivity(new Intent(JoinTeamActivity.this, MyTeamActivity.class));
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    if (currentUserData != null && "admin".equalsIgnoreCase(currentUserData.getRole())) {
                        startActivity(new Intent(JoinTeamActivity.this, AdminPanelActivity.class));
                    } else {
                        Toast.makeText(JoinTeamActivity.this, "Access denied: Admin only", Toast.LENGTH_SHORT).show();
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
        Intent intent = new Intent(JoinTeamActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToLanding() {
        Intent intent = new Intent(JoinTeamActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
