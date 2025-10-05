package com.infesports.infamousesports;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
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

public class TeamInfoActivity extends AppCompatActivity {
    private static final String TAG = "TeamInfoActivity";

    private TextView teamNameText, teamGameText, teamCodeText, teamLeaderText;
    private TextView player1Text, player2Text, player3Text, player4Text;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private User currentUserData;
    private Team currentTeam;
    private String teamId;
    private String game;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_team_info);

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

            // Get team data from intent
            teamId = getIntent().getStringExtra("teamId");
            game = getIntent().getStringExtra("game");

            initViews();
            loadUserData();
            loadTeamData();
            setupClickListeners();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading Team Info page", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            teamNameText = findViewById(R.id.team_name_text);
            teamGameText = findViewById(R.id.team_game_text);
            teamCodeText = findViewById(R.id.team_code_text);
            teamLeaderText = findViewById(R.id.team_leader_text);
            player1Text = findViewById(R.id.player_1_text);
            player2Text = findViewById(R.id.player_2_text);
            player3Text = findViewById(R.id.player_3_text);
            player4Text = findViewById(R.id.player_4_text);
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

    private void loadTeamData() {
        if (teamId == null) {
            Toast.makeText(this, "No team data found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        mDatabase.child("teams").child(teamId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            currentTeam = dataSnapshot.getValue(Team.class);
                            if (currentTeam != null) {
                                displayTeamData();
                            }
                        } else {
                            Toast.makeText(TeamInfoActivity.this, "Team not found", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Toast.makeText(TeamInfoActivity.this,
                            "Error loading team data",
                            Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void displayTeamData() {
        if (currentTeam == null) return;

        try {
            if (teamNameText != null) teamNameText.setText(currentTeam.getTeamName());
            if (teamGameText != null) teamGameText.setText(currentTeam.getGame());
            if (teamCodeText != null) teamCodeText.setText(currentTeam.getTeamCode());
            if (teamLeaderText != null) teamLeaderText.setText(currentTeam.getTeamLeaderName());

            // Display players with crown for leader
            if (player1Text != null) {
                String player1Display = currentTeam.getPlayer1Name();
                if (currentTeam.getPlayer1Id().equals(currentTeam.getTeamLeaderId())) {
                    player1Display = "👑 " + player1Display;
                }
                player1Text.setText(player1Display);
            }

            if (player2Text != null) {
                String player2Display = currentTeam.getPlayer2Name();
                if (currentTeam.getPlayer2Id() != null &&
                    currentTeam.getPlayer2Id().equals(currentTeam.getTeamLeaderId())) {
                    player2Display = "👑 " + player2Display;
                }
                player2Text.setText(player2Display);
            }

            if (player3Text != null) {
                String player3Display = currentTeam.getPlayer3Name();
                if (currentTeam.getPlayer3Id() != null &&
                    currentTeam.getPlayer3Id().equals(currentTeam.getTeamLeaderId())) {
                    player3Display = "👑 " + player3Display;
                }
                player3Text.setText(player3Display);
            }

            if (player4Text != null) {
                String player4Display = currentTeam.getPlayer4Name();
                if (currentTeam.getPlayer4Id() != null &&
                    currentTeam.getPlayer4Id().equals(currentTeam.getTeamLeaderId())) {
                    player4Display = "👑 " + player4Display;
                }
                player4Text.setText(player4Display);
            }

            // Show/hide delete button based on if user is leader
            View deleteButton = findViewById(R.id.delete_team_button);
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (deleteButton != null && currentUser != null) {
                boolean isLeader = currentTeam.getTeamLeaderId().equals(currentUser.getUid());
                deleteButton.setVisibility(isLeader ? View.VISIBLE : View.GONE);
            }

        } catch (Exception e) {
            Toast.makeText(this, "Error displaying team data", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Error in displayTeamData", e);
        }
    }

    private void setupClickListeners() {
        try {
            findViewById(R.id.app_name_header).setOnClickListener(v -> {
                Intent intent = new Intent(TeamInfoActivity.this, HomeActivity.class);
                startActivity(intent);
                finish();
            });

            View profileIcon = findViewById(R.id.profile_icon);
            if (profileIcon != null) {
                profileIcon.setOnClickListener(this::showProfileMenu);
            }

            findViewById(R.id.delete_team_button).setOnClickListener(v -> showDeleteTeamDialog());
            findViewById(R.id.invite_button).setOnClickListener(v -> showInviteDialog());
            findViewById(R.id.copy_code_button).setOnClickListener(v -> copyTeamCode());

        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
        }
    }

    private void showDeleteTeamDialog() {
        if (currentTeam == null) return;

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || !currentTeam.getTeamLeaderId().equals(currentUser.getUid())) {
            Toast.makeText(this, "Only team leader can delete the team", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Team");
        builder.setMessage("Are you sure you want to delete this team? This action cannot be undone.");

        builder.setPositiveButton("Delete", (dialog, which) -> deleteTeam());
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.create().show();
    }

    private void deleteTeam() {
        if (currentTeam == null || teamId == null) return;

        // Delete team code
        mDatabase.child("teamCodes").child(currentTeam.getTeamCode()).removeValue();

        // Remove team from all players
        removeTeamFromPlayer(currentTeam.getPlayer1Id());
        removeTeamFromPlayer(currentTeam.getPlayer2Id());
        removeTeamFromPlayer(currentTeam.getPlayer3Id());
        removeTeamFromPlayer(currentTeam.getPlayer4Id());

        // Delete team
        mDatabase.child("teams").child(teamId).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(TeamInfoActivity.this,
                        "Team deleted successfully!",
                        Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(TeamInfoActivity.this, MyTeamActivity.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(TeamInfoActivity.this,
                        "Error deleting team",
                        Toast.LENGTH_SHORT).show();
                });
    }

    private void removeTeamFromPlayer(String playerId) {
        if (playerId != null && !playerId.isEmpty() && currentTeam != null) {
            mDatabase.child("userTeams").child(playerId).child(currentTeam.getGame()).removeValue();
        }
    }

    private void showInviteDialog() {
        if (currentTeam == null) return;

        String inviteMessage = "Join my team '" + currentTeam.getTeamName() +
                             "' in INFAMOUS ESPORTS!\n\nGame: " + currentTeam.getGame() +
                             "\nTeam Code: " + currentTeam.getTeamCode();

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Invite Link");
        builder.setMessage(inviteMessage);

        builder.setPositiveButton("Share", (dialog, which) -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, inviteMessage);
            startActivity(Intent.createChooser(shareIntent, "Share Team Invite"));
        });

        builder.setNegativeButton("Copy", (dialog, which) -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Team Invite", inviteMessage);
            if (clipboard != null) {
                clipboard.setPrimaryClip(clip);
                Toast.makeText(TeamInfoActivity.this, "Invite copied to clipboard!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.create().show();
    }

    private void copyTeamCode() {
        if (currentTeam == null) return;

        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Team Code", currentTeam.getTeamCode());
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Team code copied: " + currentTeam.getTeamCode(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showProfileMenu(View view) {
        try {
            PopupMenu popup = new PopupMenu(this, view);
            popup.getMenuInflater().inflate(R.menu.profile_menu, popup.getMenu());

            if (currentUserData == null || !"admin".equalsIgnoreCase(currentUserData.getRole())) {
                popup.getMenu().findItem(R.id.menu_admin).setVisible(false);
            }

            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.menu_profile) {
                    startActivity(new Intent(TeamInfoActivity.this, ProfileActivity.class));
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    startActivity(new Intent(TeamInfoActivity.this, MyTeamActivity.class));
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    if (currentUserData != null && "admin".equalsIgnoreCase(currentUserData.getRole())) {
                        startActivity(new Intent(TeamInfoActivity.this, AdminPanelActivity.class));
                    } else {
                        Toast.makeText(TeamInfoActivity.this, "Access denied: Admin only", Toast.LENGTH_SHORT).show();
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
        Intent intent = new Intent(TeamInfoActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToLanding() {
        Intent intent = new Intent(TeamInfoActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
