package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.infesports.infamousesports.models.User;

import java.util.HashMap;
import java.util.Map;

public class MatchDetailsActivity extends AppCompatActivity {
    private static final String TAG = "MatchDetailsActivity";

    private TextView tournamentNameText, roundGroupText;
    private LinearLayout teamsListLayout, matchDetailsLayout;
    private Button postMatchDetailsButton;
    private CardView matchDetailsCard;
    private TextView matchIdText, matchPassText, matchStartTimeText, matchRulesText;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private String tournamentId, tournamentName, gameType;
    private int roundNo, groupNo, teamsPerGroup, totalGroups;
    private boolean isAdmin;
    private User currentUserData;
    private ChildEventListener matchDetailsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_match_details);

            // Initialize Firebase
            mAuth = FirebaseAuth.getInstance();
            mDatabase = FirebaseDatabase.getInstance().getReference();

            // Get data from intent
            getIntentData();

            initViews();
            setupClickListeners();
            loadUserData();
            loadTeamRegistrations();
            loadMatchDetails();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading Match Details", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (matchDetailsListener != null) {
            mDatabase.child("matchdetails").child(tournamentId).removeEventListener(matchDetailsListener);
        }
    }

    private void getIntentData() {
        tournamentId = getIntent().getStringExtra("tournamentId");
        tournamentName = getIntent().getStringExtra("tournamentName");
        gameType = getIntent().getStringExtra("gameType");
        roundNo = getIntent().getIntExtra("roundNo", 1);
        groupNo = getIntent().getIntExtra("groupNo", 1);
        teamsPerGroup = getIntent().getIntExtra("teamsPerGroup", 4);
        totalGroups = getIntent().getIntExtra("totalGroups", 1);
        isAdmin = getIntent().getBooleanExtra("isAdmin", false);

        if (tournamentId == null) {
            Toast.makeText(this, "Tournament ID not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            tournamentNameText = findViewById(R.id.tournament_name_text);
            roundGroupText = findViewById(R.id.round_group_text);
            teamsListLayout = findViewById(R.id.teams_list_layout);
            matchDetailsLayout = findViewById(R.id.match_details_layout);
            postMatchDetailsButton = findViewById(R.id.post_match_details_button);
            matchDetailsCard = findViewById(R.id.match_details_card);
            matchIdText = findViewById(R.id.match_id_text);
            matchPassText = findViewById(R.id.match_pass_text);
            matchStartTimeText = findViewById(R.id.match_start_time_text);
            matchRulesText = findViewById(R.id.match_rules_text);

            // Set basic info
            tournamentNameText.setText(tournamentName != null ? tournamentName : "Tournament");

            if (isAdmin) {
                roundGroupText.setText("All Groups & Rounds");
                postMatchDetailsButton.setVisibility(View.VISIBLE);
            } else {
                roundGroupText.setText("Round " + roundNo + " - Group " + groupNo);
                postMatchDetailsButton.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        try {
            // Header navigation
            findViewById(R.id.app_name_header).setOnClickListener(v -> {
                Intent intent = new Intent(MatchDetailsActivity.this, HomeActivity.class);
                startActivity(intent);
                finish();
            });

            View profileIcon = findViewById(R.id.profile_icon);
            if (profileIcon != null) {
                profileIcon.setOnClickListener(this::showProfileMenu);
            }

            // Back button
            findViewById(R.id.back_button).setOnClickListener(v -> finish());

            // Post match details button (admin only)
            if (postMatchDetailsButton != null) {
                postMatchDetailsButton.setOnClickListener(v -> showPostMatchDetailsDialog());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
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

    private void loadTeamRegistrations() {
        try {
            mDatabase.child("tournamentregistrations").child(tournamentId).child("registrations")
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            teamsListLayout.removeAllViews();

                            if (isAdmin) {
                                displayAllGroupsForAdmin(dataSnapshot);
                            } else {
                                displayUserGroupOnly(dataSnapshot, roundNo, groupNo);
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                            Log.e(TAG, "Error loading registrations", databaseError.toException());
                            Toast.makeText(MatchDetailsActivity.this, "Error loading team data", Toast.LENGTH_SHORT).show();
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "Error in loadTeamRegistrations", e);
        }
    }

    private void displayAllGroupsForAdmin(DataSnapshot dataSnapshot) {
        try {
            Map<String, java.util.List<DataSnapshot>> groupedRegistrations = new HashMap<>();

            // Group registrations by round and group
            for (DataSnapshot registration : dataSnapshot.getChildren()) {
                Integer regRoundNo = registration.child("roundNo").getValue(Integer.class);
                Integer regGroupNo = registration.child("groupNo").getValue(Integer.class);

                if (regRoundNo != null && regGroupNo != null) {
                    String key = "R" + regRoundNo + "G" + regGroupNo;
                    if (!groupedRegistrations.containsKey(key)) {
                        groupedRegistrations.put(key, new java.util.ArrayList<>());
                    }
                    groupedRegistrations.get(key).add(registration);
                }
            }

            // Display each group
            for (Map.Entry<String, java.util.List<DataSnapshot>> entry : groupedRegistrations.entrySet()) {
                addGroupCard(entry.getKey(), entry.getValue());
            }

            if (groupedRegistrations.isEmpty()) {
                addNoRegistrationsMessage();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error displaying admin groups", e);
        }
    }

    private void displayUserGroupOnly(DataSnapshot dataSnapshot, int targetRound, int targetGroup) {
        try {
            java.util.List<DataSnapshot> userGroupRegistrations = new java.util.ArrayList<>();

            // Filter registrations for user's specific round and group
            for (DataSnapshot registration : dataSnapshot.getChildren()) {
                Integer regRoundNo = registration.child("roundNo").getValue(Integer.class);
                Integer regGroupNo = registration.child("groupNo").getValue(Integer.class);

                if (regRoundNo != null && regGroupNo != null &&
                    regRoundNo == targetRound && regGroupNo == targetGroup) {
                    userGroupRegistrations.add(registration);
                }
            }

            if (!userGroupRegistrations.isEmpty()) {
                addGroupCard("R" + targetRound + "G" + targetGroup, userGroupRegistrations);
            } else {
                addNoRegistrationsMessage();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error displaying user group", e);
        }
    }

    private void addGroupCard(String groupLabel, java.util.List<DataSnapshot> registrations) {
        try {
            View groupCard = LayoutInflater.from(this).inflate(R.layout.item_group_details, null);

            TextView groupLabelText = groupCard.findViewById(R.id.group_label_text);
            LinearLayout slotsLayout = groupCard.findViewById(R.id.slots_layout);

            groupLabelText.setText(groupLabel);

            // Sort registrations by slot number
            registrations.sort((r1, r2) -> {
                Integer slot1 = r1.child("slotNo").getValue(Integer.class);
                Integer slot2 = r2.child("slotNo").getValue(Integer.class);
                if (slot1 == null) slot1 = 0;
                if (slot2 == null) slot2 = 0;
                return slot1.compareTo(slot2);
            });

            // Add each slot
            for (DataSnapshot registration : registrations) {
                addSlotItem(slotsLayout, registration);
            }

            teamsListLayout.addView(groupCard);
        } catch (Exception e) {
            Log.e(TAG, "Error adding group card", e);
        }
    }

    private void addSlotItem(LinearLayout slotsLayout, DataSnapshot registration) {
        try {
            View slotView = LayoutInflater.from(this).inflate(R.layout.item_slot_details, null);

            TextView slotNumberText = slotView.findViewById(R.id.slot_number_text);
            TextView slotContentText = slotView.findViewById(R.id.slot_content_text);

            Integer slotNo = registration.child("slotNo").getValue(Integer.class);
            String registrationType = registration.child("registrationType").getValue(String.class);

            slotNumberText.setText("SLOT " + (slotNo != null ? slotNo : "?"));

            if ("solo".equals(registrationType)) {
                String username = registration.child("username").getValue(String.class);
                slotContentText.setText(username != null ? username : "Unknown User");
            } else if ("squad".equals(registrationType)) {
                String teamName = registration.child("teamName").getValue(String.class);
                slotContentText.setText(teamName != null ? teamName : "Unknown Team");
            } else {
                slotContentText.setText("Unknown Registration");
            }

            slotsLayout.addView(slotView);
        } catch (Exception e) {
            Log.e(TAG, "Error adding slot item", e);
        }
    }

    private void addNoRegistrationsMessage() {
        TextView noDataText = new TextView(this);
        noDataText.setText("No registrations found for this group");
        noDataText.setTextSize(16);
        noDataText.setTextColor(getResources().getColor(R.color.text_secondary, null));
        noDataText.setPadding(24, 48, 24, 48);
        noDataText.setGravity(android.view.Gravity.CENTER);
        teamsListLayout.addView(noDataText);
    }

    private void loadMatchDetails() {
        // Listen for real-time match details updates
        matchDetailsListener = new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String previousChildName) {
                displayMatchDetails(dataSnapshot);
            }

            @Override
            public void onChildChanged(DataSnapshot dataSnapshot, String previousChildName) {
                displayMatchDetails(dataSnapshot);
            }

            @Override
            public void onChildRemoved(DataSnapshot dataSnapshot) {
                // Handle removal if needed
                matchDetailsCard.setVisibility(View.GONE);
            }

            @Override
            public void onChildMoved(DataSnapshot dataSnapshot, String previousChildName) {
                // Not needed
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e(TAG, "Error listening for match details", databaseError.toException());
            }
        };

        mDatabase.child("matchdetails").child(tournamentId).addChildEventListener(matchDetailsListener);
    }

    private void displayMatchDetails(DataSnapshot matchDetailsSnapshot) {
        try {
            String matchId = matchDetailsSnapshot.child("matchId").getValue(String.class);
            String matchPass = matchDetailsSnapshot.child("matchPass").getValue(String.class);
            String matchStartTime = matchDetailsSnapshot.child("matchStartTime").getValue(String.class);
            String matchRules = matchDetailsSnapshot.child("matchRules").getValue(String.class);

            if (matchId != null || matchPass != null || matchStartTime != null || matchRules != null) {
                matchDetailsCard.setVisibility(View.VISIBLE);
                matchIdText.setText("ID: " + (matchId != null ? matchId : "Not provided"));
                matchPassText.setText("PASS: " + (matchPass != null ? matchPass : "Not provided"));
                matchStartTimeText.setText("START TIME: " + (matchStartTime != null ? matchStartTime : "Not provided"));
                matchRulesText.setText("RULES: " + (matchRules != null ? matchRules : "Not provided"));
            } else {
                matchDetailsCard.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error displaying match details", e);
        }
    }

    private void showPostMatchDetailsDialog() {
        if (!isAdmin) return;

        try {
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_post_match_details, null);

            EditText matchIdInput = dialogView.findViewById(R.id.match_id_input);
            EditText matchPassInput = dialogView.findViewById(R.id.match_pass_input);
            EditText matchStartTimeInput = dialogView.findViewById(R.id.match_start_time_input);
            EditText matchRulesInput = dialogView.findViewById(R.id.match_rules_input);
            Button cancelButton = dialogView.findViewById(R.id.dialog_cancel_button);
            Button postButton = dialogView.findViewById(R.id.dialog_post_button);

            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setView(dialogView)
                    .setCancelable(false)
                    .create();

            cancelButton.setOnClickListener(v -> dialog.dismiss());

            postButton.setOnClickListener(v -> {
                String matchId = matchIdInput.getText().toString().trim();
                String matchPass = matchPassInput.getText().toString().trim();
                String matchStartTime = matchStartTimeInput.getText().toString().trim();
                String matchRules = matchRulesInput.getText().toString().trim();

                if (matchId.isEmpty() && matchPass.isEmpty() && matchStartTime.isEmpty() && matchRules.isEmpty()) {
                    Toast.makeText(MatchDetailsActivity.this, "Please fill at least one field", Toast.LENGTH_SHORT).show();
                    return;
                }

                dialog.dismiss();
                postMatchDetails(matchId, matchPass, matchStartTime, matchRules);
            });

            dialog.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing post match details dialog", e);
            Toast.makeText(this, "Error showing dialog", Toast.LENGTH_SHORT).show();
        }
    }

    private void postMatchDetails(String matchId, String matchPass, String matchStartTime, String matchRules) {
        try {
            Map<String, Object> matchDetails = new HashMap<>();
            matchDetails.put("matchId", matchId);
            matchDetails.put("matchPass", matchPass);
            matchDetails.put("matchStartTime", matchStartTime);
            matchDetails.put("matchRules", matchRules);
            matchDetails.put("postedBy", mAuth.getCurrentUser().getUid());
            matchDetails.put("postedAt", System.currentTimeMillis());

            String detailsId = mDatabase.child("matchdetails").child(tournamentId).push().getKey();

            if (detailsId != null) {
                mDatabase.child("matchdetails").child(tournamentId).child(detailsId)
                        .setValue(matchDetails)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(MatchDetailsActivity.this, "Match details posted successfully!", Toast.LENGTH_SHORT).show();

                            // Send notification to all registered users
                            sendMatchDetailsNotification(tournamentName);
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Error posting match details", e);
                            Toast.makeText(MatchDetailsActivity.this, "Error posting match details", Toast.LENGTH_SHORT).show();
                        });
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in postMatchDetails", e);
            Toast.makeText(this, "Error posting match details", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendMatchDetailsNotification(String tournamentName) {
        // Get all registered users for this tournament
        mDatabase.child("tournamentregistrations").child(tournamentId).child("registrations")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        for (DataSnapshot registration : dataSnapshot.getChildren()) {
                            String userId = registration.child("userId").getValue(String.class);
                            if (userId != null) {
                                NotificationService.sendMatchDetailsNotification(userId, tournamentId, tournamentName);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error sending notifications", databaseError.toException());
                    }
                });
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
                    startActivity(new Intent(MatchDetailsActivity.this, ProfileActivity.class));
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    startActivity(new Intent(MatchDetailsActivity.this, MyTeamActivity.class));
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    if (currentUserData != null && "admin".equalsIgnoreCase(currentUserData.getRole())) {
                        startActivity(new Intent(MatchDetailsActivity.this, AdminPanelActivity.class));
                    } else {
                        Toast.makeText(MatchDetailsActivity.this, "Access denied: Admin only", Toast.LENGTH_SHORT).show();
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
        Intent intent = new Intent(MatchDetailsActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
