package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.infesports.infamousesports.models.User;

public class MyTeamActivity extends AppCompatActivity {
    private static final String TAG = "MyTeamActivity";

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private User currentUserData;

    private LinearLayout teamsListLayout;
    private CardView noTeamCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_my_team);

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
            checkUserTeams(currentUser.getUid());
            setupClickListeners();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading My Team page", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            teamsListLayout = findViewById(R.id.teams_list_layout);
            noTeamCard = findViewById(R.id.no_team_card);
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views", e);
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

    private void checkUserTeams(String userId) {
        mDatabase.child("userTeams").child(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists() && dataSnapshot.getChildrenCount() > 0) {
                            // User has teams
                            Log.d(TAG, "User has teams: " + dataSnapshot.getChildrenCount());
                            showTeamsList();
                            loadTeams(dataSnapshot);
                        } else {
                            // No teams found
                            Log.d(TAG, "User has no teams");
                            showNoTeamCard();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error checking user teams", databaseError.toException());
                        showNoTeamCard();
                    }
                });
    }

    private void loadTeams(DataSnapshot userTeamsSnapshot) {
        if (teamsListLayout == null) return;

        teamsListLayout.removeAllViews();

        for (DataSnapshot gameSnapshot : userTeamsSnapshot.getChildren()) {
            String game = gameSnapshot.getKey();
            String teamId = gameSnapshot.getValue(String.class);

            if (teamId != null) {
                loadAndDisplayTeam(teamId, game);
            }
        }
    }

    private void loadAndDisplayTeam(String teamId, String game) {
        mDatabase.child("teams").child(teamId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            String teamName = dataSnapshot.child("teamName").getValue(String.class);
                            String teamCode = dataSnapshot.child("teamCode").getValue(String.class);

                            addTeamCard(teamId, teamName, game, teamCode);
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error loading team", databaseError.toException());
                    }
                });
    }

    private void addTeamCard(String teamId, String teamName, String game, String teamCode) {
        // Create a styled card for the team instead of a plain button
        androidx.cardview.widget.CardView teamCard = new androidx.cardview.widget.CardView(this);

        // Card styling
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 24);
        teamCard.setLayoutParams(cardParams);
        teamCard.setCardBackgroundColor(getResources().getColor(R.color.surface, null));
        teamCard.setRadius(16);
        teamCard.setCardElevation(8);
        teamCard.setUseCompatPadding(true);

        // Create inner layout
        LinearLayout innerLayout = new LinearLayout(this);
        innerLayout.setOrientation(LinearLayout.VERTICAL);
        innerLayout.setPadding(32, 32, 32, 32);

        // Team name
        android.widget.TextView teamNameText = new android.widget.TextView(this);
        teamNameText.setText(teamName);
        teamNameText.setTextSize(20);
        teamNameText.setTextColor(getResources().getColor(R.color.text_primary, null));
        teamNameText.setTypeface(null, android.graphics.Typeface.BOLD);

        // Game name
        android.widget.TextView gameText = new android.widget.TextView(this);
        gameText.setText(game);
        gameText.setTextSize(14);
        gameText.setTextColor(getResources().getColor(R.color.primary, null));
        gameText.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams gameParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        gameParams.setMargins(0, 8, 0, 0);
        gameText.setLayoutParams(gameParams);

        innerLayout.addView(teamNameText);
        innerLayout.addView(gameText);
        teamCard.addView(innerLayout);

        // Click listener
        teamCard.setOnClickListener(v -> {
            Intent intent = new Intent(MyTeamActivity.this, TeamInfoActivity.class);
            intent.putExtra("teamId", teamId);
            intent.putExtra("game", game);
            startActivity(intent);
        });

        // Add ripple effect
        teamCard.setClickable(true);
        teamCard.setFocusable(true);
        teamCard.setForeground(getResources().getDrawable(android.R.drawable.list_selector_background, null));

        if (teamsListLayout != null) {
            teamsListLayout.addView(teamCard);
        }
    }

    private void showTeamsList() {
        if (teamsListLayout != null) teamsListLayout.setVisibility(View.VISIBLE);
        if (noTeamCard != null) noTeamCard.setVisibility(View.GONE);
    }

    private void showNoTeamCard() {
        if (teamsListLayout != null) teamsListLayout.setVisibility(View.GONE);
        if (noTeamCard != null) noTeamCard.setVisibility(View.VISIBLE);
    }

    private void setupClickListeners() {
        try {
            // Navigate back to home when app name is clicked
            findViewById(R.id.app_name_header).setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(MyTeamActivity.this, HomeActivity.class);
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

            // Create Team button
            findViewById(R.id.create_team_button).setOnClickListener(v -> {
                Intent intent = new Intent(MyTeamActivity.this, CreateTeamActivity.class);
                startActivity(intent);
            });

            // Join Team button
            findViewById(R.id.join_team_button).setOnClickListener(v -> {
                Intent intent = new Intent(MyTeamActivity.this, JoinTeamActivity.class);
                startActivity(intent);
            });

        } catch (Exception e) {
            // Ignore click listener errors
        }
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
                    startActivity(new Intent(MyTeamActivity.this, ProfileActivity.class));
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    Toast.makeText(MyTeamActivity.this, "You're already on the My Team page!", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    if (currentUserData != null && "admin".equalsIgnoreCase(currentUserData.getRole())) {
                        startActivity(new Intent(MyTeamActivity.this, AdminPanelActivity.class));
                    } else {
                        Toast.makeText(MyTeamActivity.this, "Access denied: Admin only", Toast.LENGTH_SHORT).show();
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
        Intent intent = new Intent(MyTeamActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToLanding() {
        Intent intent = new Intent(MyTeamActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
