package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.infesports.infamousesports.models.Tournament;
import com.infesports.infamousesports.models.User;
import com.infesports.infamousesports.models.RegistrationData;

public class TournamentDetailActivity extends AppCompatActivity {
    private static final String TAG = "TournamentDetailActivity";

    private TextView tournamentNameText, tournamentGameText, tournamentStatusText;
    private TextView regStartDateText, regEndDateText, matchStartDateText, matchEndDateText;
    private TextView entryTypeText, entryFeeText, prizePoolText;
    private TextView totalSlotsText, registeredTeamsText, teamsPerGroupText, totalGroupsText;
    private TextView tournamentBannerText, createdByText, createdAtText;

    // Admin-only UI elements
    private View adminRoundGroupCard, adminRegistrationsCard;
    private LinearLayout roundGroupButtonsLayout, registrationsTableLayout;
    private Button saveChangesButton;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private String tournamentId;
    private Tournament currentTournament;
    private User currentUserData;
    private java.util.List<RegistrationData> registrationsList;
    private boolean hasUnsavedChanges = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_tournament_detail);

            // Initialize Firebase
            mAuth = FirebaseAuth.getInstance();
            mDatabase = FirebaseDatabase.getInstance().getReference();

            // Get tournament ID from intent
            tournamentId = getIntent().getStringExtra("tournamentId");
            if (tournamentId == null) {
                Toast.makeText(this, "Tournament ID not found", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            initViews();
            setupClickListeners();
            loadTournamentDetails();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading Tournament Details", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            tournamentNameText = findViewById(R.id.tournament_name_text);
            tournamentGameText = findViewById(R.id.tournament_game_text);
            tournamentStatusText = findViewById(R.id.tournament_status_text);

            regStartDateText = findViewById(R.id.reg_start_date_text);
            regEndDateText = findViewById(R.id.reg_end_date_text);
            matchStartDateText = findViewById(R.id.match_start_date_text);
            matchEndDateText = findViewById(R.id.match_end_date_text);

            entryTypeText = findViewById(R.id.entry_type_text);
            entryFeeText = findViewById(R.id.entry_fee_text);
            prizePoolText = findViewById(R.id.prize_pool_text);

            totalSlotsText = findViewById(R.id.total_slots_text);
            registeredTeamsText = findViewById(R.id.registered_teams_text);
            teamsPerGroupText = findViewById(R.id.teams_per_group_text);
            totalGroupsText = findViewById(R.id.total_groups_text);

            tournamentBannerText = findViewById(R.id.tournament_banner_text);
            createdByText = findViewById(R.id.created_by_text);
            createdAtText = findViewById(R.id.created_at_text);

            // Admin views
            adminRoundGroupCard = findViewById(R.id.admin_round_group_card);
            adminRegistrationsCard = findViewById(R.id.admin_registrations_card);
            roundGroupButtonsLayout = findViewById(R.id.round_group_buttons_layout);
            registrationsTableLayout = findViewById(R.id.registrations_table_layout);
            saveChangesButton = findViewById(R.id.save_changes_button);
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        try {
            // Header navigation
            findViewById(R.id.app_name_header).setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(TournamentDetailActivity.this, HomeActivity.class);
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

            // Back button
            findViewById(R.id.back_button).setOnClickListener(v -> finish());

            // Save changes button
            if (saveChangesButton != null) {
                saveChangesButton.setOnClickListener(v -> saveAllChanges());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
        }
    }

    private void loadTournamentDetails() {
        try {
            Toast.makeText(this, "Loading tournament details...", Toast.LENGTH_SHORT).show();

            // Initialize registrations list
            registrationsList = new java.util.ArrayList<>();

            // Load user data first to check admin status
            loadUserData();

            mDatabase.child("tournaments").child(tournamentId)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            if (dataSnapshot.exists()) {
                                Tournament tournament = dataSnapshot.getValue(Tournament.class);
                                if (tournament != null) {
                                    currentTournament = tournament;
                                    displayTournamentDetails(tournament);
                                } else {
                                    Toast.makeText(TournamentDetailActivity.this,
                                        "Error loading tournament data", Toast.LENGTH_SHORT).show();
                                    finish();
                                }
                            } else {
                                Toast.makeText(TournamentDetailActivity.this,
                                    "Tournament not found", Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                            Log.e(TAG, "Error loading tournament details", databaseError.toException());
                            Toast.makeText(TournamentDetailActivity.this,
                                "Error loading tournament details", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "Error in loadTournamentDetails", e);
            Toast.makeText(this, "Error loading tournament details", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadUserData() {
        if (mAuth.getCurrentUser() == null) return;

        mDatabase.child("users").child(mAuth.getCurrentUser().getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            currentUserData = dataSnapshot.getValue(User.class);

                            // Show admin features if user is admin
                            if (currentUserData != null && "admin".equalsIgnoreCase(currentUserData.getRole())) {
                                adminRoundGroupCard.setVisibility(View.VISIBLE);
                                adminRegistrationsCard.setVisibility(View.VISIBLE);

                                // Load registrations and create round/group buttons
                                loadRegistrationsData();
                            }
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error loading user data", databaseError.toException());
                    }
                });
    }

    private void loadRegistrationsData() {
        mDatabase.child("tournamentregistrations").child(tournamentId).child("registrations")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        registrationsList.clear();

                        for (DataSnapshot regSnapshot : dataSnapshot.getChildren()) {
                            try {
                                RegistrationData registration = new RegistrationData();
                                registration.setRegistrationId(regSnapshot.getKey());
                                registration.setUserId(regSnapshot.child("userId").getValue(String.class));
                                registration.setSlotNo(regSnapshot.child("slotNo").getValue(Integer.class));
                                registration.setGroupNo(regSnapshot.child("groupNo").getValue(Integer.class));
                                registration.setRoundNo(regSnapshot.child("roundNo").getValue(Integer.class));
                                registration.setRegistrationType(regSnapshot.child("registrationType").getValue(String.class));

                                if ("solo".equals(registration.getRegistrationType())) {
                                    registration.setTeamName(regSnapshot.child("username").getValue(String.class));
                                } else {
                                    registration.setTeamName(regSnapshot.child("teamName").getValue(String.class));
                                }

                                registrationsList.add(registration);
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing registration data", e);
                            }
                        }

                        // Sort by slot number
                        registrationsList.sort((r1, r2) -> {
                            Integer slot1 = r1.getSlotNo() != null ? r1.getSlotNo() : 0;
                            Integer slot2 = r2.getSlotNo() != null ? r2.getSlotNo() : 0;
                            return slot1.compareTo(slot2);
                        });

                        displayRegistrationsTable();
                        createRoundGroupButtons();
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error loading registrations data", databaseError.toException());
                    }
                });
    }

    private void displayTournamentDetails(Tournament tournament) {
        try {
            currentTournament = tournament;
            // Basic info
            tournamentNameText.setText(tournament.getTournamentName() != null ?
                tournament.getTournamentName() : "N/A");

            // Display game and game type together
            String gameDisplay = tournament.getGame() != null ? tournament.getGame() : "N/A";
            if (tournament.getGameType() != null && !tournament.getGameType().isEmpty()) {
                gameDisplay += " (" + tournament.getGameType() + ")";
            }
            tournamentGameText.setText(gameDisplay);

            tournamentStatusText.setText(tournament.getStatus() != null ?
                tournament.getStatus() : "N/A");

            // Registration dates
            String regStart = formatDateTime(tournament.getRegStartDate(), tournament.getRegStartTime());
            String regEnd = formatDateTime(tournament.getRegEndDate(), tournament.getRegEndTime());
            regStartDateText.setText(regStart);
            regEndDateText.setText(regEnd);

            // Match dates
            String matchStart = formatDateTime(tournament.getMatchStartDate(), tournament.getMatchStartTime());
            String matchEnd = formatDateTime(tournament.getMatchEndDate(), tournament.getMatchEndTime());
            matchStartDateText.setText(matchStart);
            matchEndDateText.setText(matchEnd);

            // Entry details
            entryTypeText.setText(tournament.isPaidEntry() ? "Paid Entry" : "Free Entry");
            if (tournament.isPaidEntry()) {
                entryFeeText.setText("₹" + String.format("%.2f", tournament.getEntryFee()));
                entryFeeText.setVisibility(View.VISIBLE);
            } else {
                entryFeeText.setVisibility(View.GONE);
            }

            // Prize and slots
            prizePoolText.setText("₹" + String.format("%.2f", tournament.getPrizePool()));
            totalSlotsText.setText(String.valueOf(tournament.getTotalSlots()));
            registeredTeamsText.setText(String.valueOf(tournament.getRegisteredTeams()));
            teamsPerGroupText.setText(String.valueOf(tournament.getTeamsPerGroup()));
            totalGroupsText.setText(String.valueOf(tournament.getTotalGroups()));

            // Additional info
            tournamentBannerText.setText(tournament.getTournamentBanner() != null &&
                !tournament.getTournamentBanner().isEmpty() ?
                tournament.getTournamentBanner() : "No banner URL");

            // Format created date
            if (tournament.getCreatedAt() > 0) {
                String createdDate = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm",
                    java.util.Locale.getDefault()).format(new java.util.Date(tournament.getCreatedAt()));
                createdAtText.setText(createdDate);
            } else {
                createdAtText.setText("N/A");
            }

            // Load creator info
            loadCreatorInfo(tournament.getCreatedBy());

            // Load registrations for admin view
            loadRegistrationsForAdmin(tournamentId);

        } catch (Exception e) {
            Log.e(TAG, "Error displaying tournament details", e);
            Toast.makeText(this, "Error displaying tournament details", Toast.LENGTH_SHORT).show();
        }
    }

    private String formatDateTime(String date, String time) {
        if (date != null && time != null && !date.isEmpty() && !time.isEmpty()) {
            return date + " " + time;
        } else if (date != null && !date.isEmpty()) {
            return date;
        } else {
            return "N/A";
        }
    }

    private void loadCreatorInfo(String createdBy) {
        if (createdBy == null || createdBy.isEmpty()) {
            createdByText.setText("Unknown");
            return;
        }

        mDatabase.child("users").child(createdBy)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            String username = dataSnapshot.child("username").getValue(String.class);
                            createdByText.setText(username != null ? username : "Unknown User");
                        } else {
                            createdByText.setText("Unknown User");
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        createdByText.setText("Unknown User");
                    }
                });
    }

    private void loadRegistrationsForAdmin(String tournamentId) {
        try {
            // Use the correct database path: tournamentregistrations instead of registrations
            mDatabase.child("tournamentregistrations").child(tournamentId).child("registrations")
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            registrationsList.clear();
                            if (dataSnapshot.exists()) {
                                for (DataSnapshot registrationSnapshot : dataSnapshot.getChildren()) {
                                    try {
                                        RegistrationData registration = new RegistrationData();
                                        registration.setRegistrationId(registrationSnapshot.getKey());
                                        registration.setUserId(registrationSnapshot.child("userId").getValue(String.class));
                                        registration.setSlotNo(registrationSnapshot.child("slotNo").getValue(Integer.class));
                                        registration.setGroupNo(registrationSnapshot.child("groupNo").getValue(Integer.class));
                                        registration.setRoundNo(registrationSnapshot.child("roundNo").getValue(Integer.class));
                                        registration.setRegistrationType(registrationSnapshot.child("registrationType").getValue(String.class));

                                        if ("solo".equals(registration.getRegistrationType())) {
                                            registration.setTeamName(registrationSnapshot.child("username").getValue(String.class));
                                        } else {
                                            registration.setTeamName(registrationSnapshot.child("teamName").getValue(String.class));
                                        }

                                        registrationsList.add(registration);
                                    } catch (Exception e) {
                                        Log.e(TAG, "Error parsing registration data", e);
                                    }
                                }

                                // Sort by slot number
                                registrationsList.sort((r1, r2) -> {
                                    Integer slot1 = r1.getSlotNo() != null ? r1.getSlotNo() : 0;
                                    Integer slot2 = r2.getSlotNo() != null ? r2.getSlotNo() : 0;
                                    return slot1.compareTo(slot2);
                                });

                                displayRegistrationsTable();
                                createRoundGroupButtons();
                            } else {
                                // No registrations found
                                registrationsTableLayout.removeAllViews();
                                TextView noDataText = new TextView(TournamentDetailActivity.this);
                                noDataText.setText("No registrations found for this tournament");
                                noDataText.setTextSize(16);
                                noDataText.setTextColor(getResources().getColor(R.color.text_secondary, null));
                                noDataText.setPadding(24, 48, 24, 48);
                                noDataText.setGravity(android.view.Gravity.CENTER);
                                registrationsTableLayout.addView(noDataText);
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                            Log.e(TAG, "Error loading registrations", databaseError.toException());
                            Toast.makeText(TournamentDetailActivity.this,
                                "Error loading registrations", Toast.LENGTH_SHORT).show();
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "Error in loadRegistrationsForAdmin", e);
            Toast.makeText(this, "Error loading registrations", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayRegistrations(java.util.List<RegistrationData> registrations) {
        try {
            registrationsTableLayout.removeAllViews();
            for (int i = 0; i < registrations.size(); i++) {
                RegistrationData registration = registrations.get(i);
                addRegistrationRow(i + 1, registration, i);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error displaying registrations", e);
        }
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
                    startActivity(new Intent(TournamentDetailActivity.this, ProfileActivity.class));
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    startActivity(new Intent(TournamentDetailActivity.this, MyTeamActivity.class));
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    startActivity(new Intent(TournamentDetailActivity.this, AdminPanelActivity.class));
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
        Intent intent = new Intent(TournamentDetailActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void displayRegistrationsTable() {
        try {
            registrationsTableLayout.removeAllViews();

            for (int i = 0; i < registrationsList.size(); i++) {
                RegistrationData registration = registrationsList.get(i);
                addRegistrationRow(i + 1, registration, i);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error displaying registrations table", e);
        }
    }

    private void addRegistrationRow(int srNo, RegistrationData registration, int index) {
        try {
            View rowView = getLayoutInflater().inflate(R.layout.item_registration_row, null);

            TextView srNoText = rowView.findViewById(R.id.sr_no_text);
            TextView teamUserNameText = rowView.findViewById(R.id.team_user_name_text);
            android.widget.EditText slotNoInput = rowView.findViewById(R.id.slot_no_input);
            android.widget.EditText groupNoInput = rowView.findViewById(R.id.group_no_input);
            android.widget.EditText roundNoInput = rowView.findViewById(R.id.round_no_input);
            Button editToggleButton = rowView.findViewById(R.id.edit_toggle_button);

            // Set data
            srNoText.setText(String.valueOf(srNo));
            teamUserNameText.setText(registration.getTeamName() != null ? registration.getTeamName() : "Unknown");
            slotNoInput.setText(String.valueOf(registration.getSlotNo() != null ? registration.getSlotNo() : 0));
            groupNoInput.setText(String.valueOf(registration.getGroupNo() != null ? registration.getGroupNo() : 0));
            roundNoInput.setText(String.valueOf(registration.getRoundNo() != null ? registration.getRoundNo() : 0));

            // Initially disable editing with visual feedback
            setEditTextEnabled(slotNoInput, false);
            setEditTextEnabled(groupNoInput, false);
            setEditTextEnabled(roundNoInput, false);

            // Set up edit toggle functionality
            editToggleButton.setOnClickListener(v -> {
                if (slotNoInput.isEnabled()) {
                    // Save mode
                    try {
                        int newSlot = Integer.parseInt(slotNoInput.getText().toString().trim());
                        int newGroup = Integer.parseInt(groupNoInput.getText().toString().trim());
                        int newRound = Integer.parseInt(roundNoInput.getText().toString().trim());

                        // Validate input values
                        if (newSlot <= 0 || newGroup <= 0 || newRound <= 0) {
                            Toast.makeText(TournamentDetailActivity.this, "Values must be greater than 0", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Update registration data
                        registration.setSlotNo(newSlot);
                        registration.setGroupNo(newGroup);
                        registration.setRoundNo(newRound);

                        // Disable editing with visual feedback
                        setEditTextEnabled(slotNoInput, false);
                        setEditTextEnabled(groupNoInput, false);
                        setEditTextEnabled(roundNoInput, false);
                        editToggleButton.setText("Edit");
                        editToggleButton.setBackgroundTintList(getResources().getColorStateList(R.color.secondary, null));

                        hasUnsavedChanges = true;
                        saveChangesButton.setVisibility(View.VISIBLE);

                        Toast.makeText(TournamentDetailActivity.this, "Row saved! Click 'Save All Changes' to update database", Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(TournamentDetailActivity.this, "Please enter valid numbers only", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Edit mode
                    setEditTextEnabled(slotNoInput, true);
                    setEditTextEnabled(groupNoInput, true);
                    setEditTextEnabled(roundNoInput, true);
                    editToggleButton.setText("Save");
                    editToggleButton.setBackgroundTintList(getResources().getColorStateList(R.color.primary, null));

                    // Focus on first editable field
                    slotNoInput.requestFocus();
                    slotNoInput.selectAll();
                }
            });

            registrationsTableLayout.addView(rowView);
        } catch (Exception e) {
            Log.e(TAG, "Error adding registration row", e);
        }
    }

    private void setEditTextEnabled(android.widget.EditText editText, boolean enabled) {
        editText.setEnabled(enabled);
        editText.setFocusable(enabled);
        editText.setFocusableInTouchMode(enabled);
        editText.setClickable(enabled);

        if (enabled) {
            // Enabled state - white background with blue border, dark text for editing
            editText.setBackground(getResources().getDrawable(R.drawable.edit_text_enabled, null));
            editText.setTextColor(getResources().getColor(R.color.black, null));
            editText.setHintTextColor(getResources().getColor(R.color.text_secondary, null));
        } else {
            // Disabled state - gray background with light border, readable text
            editText.setBackground(getResources().getDrawable(R.drawable.edit_text_disabled, null));
            editText.setTextColor(getResources().getColor(R.color.text_primary, null));
        }
    }

    private void createRoundGroupButtons() {
        try {
            roundGroupButtonsLayout.removeAllViews();

            if (currentTournament == null) return;

            java.util.Set<String> roundGroupSet = new java.util.HashSet<>();

            // Collect all unique round/group combinations
            for (RegistrationData registration : registrationsList) {
                if (registration.getRoundNo() != null && registration.getGroupNo() != null) {
                    roundGroupSet.add("R" + registration.getRoundNo() + "G" + registration.getGroupNo());
                }
            }

            // Create buttons in rows of 3
            LinearLayout currentRow = null;
            int buttonCount = 0;

            for (String roundGroup : roundGroupSet) {
                if (buttonCount % 3 == 0) {
                    currentRow = new LinearLayout(this);
                    currentRow.setOrientation(LinearLayout.HORIZONTAL);
                    currentRow.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ));
                    ((LinearLayout.LayoutParams) currentRow.getLayoutParams()).setMargins(0, 0, 0, 8);
                    roundGroupButtonsLayout.addView(currentRow);
                }

                Button roundGroupButton = new Button(this);
                LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                );
                buttonParams.setMargins(4, 0, 4, 0);
                roundGroupButton.setLayoutParams(buttonParams);

                roundGroupButton.setText(roundGroup);
                roundGroupButton.setTextSize(12);
                roundGroupButton.setBackgroundTintList(getResources().getColorStateList(R.color.primary, null));
                roundGroupButton.setTextColor(getResources().getColor(R.color.text_primary, null));

                // Extract round and group numbers
                String[] parts = roundGroup.substring(1).split("G");
                if (parts.length == 2) {
                    try {
                        int roundNo = Integer.parseInt(parts[0]);
                        int groupNo = Integer.parseInt(parts[1]);

                        roundGroupButton.setOnClickListener(v -> openMatchDetailsForRoundGroup(roundNo, groupNo));
                    } catch (NumberFormatException e) {
                        Log.e(TAG, "Error parsing round/group numbers", e);
                    }
                }

                if (currentRow != null) {
                    currentRow.addView(roundGroupButton);
                }
                buttonCount++;
            }

            // Fill remaining slots in the last row with empty views
            if (currentRow != null && buttonCount % 3 != 0) {
                int remainingSlots = 3 - (buttonCount % 3);
                for (int i = 0; i < remainingSlots; i++) {
                    View emptyView = new View(this);
                    LinearLayout.LayoutParams emptyParams = new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    );
                    emptyView.setLayoutParams(emptyParams);
                    currentRow.addView(emptyView);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error creating round/group buttons", e);
        }
    }

    private void openMatchDetailsForRoundGroup(int roundNo, int groupNo) {
        Intent intent = new Intent(this, MatchDetailsActivity.class);
        intent.putExtra("tournamentId", tournamentId);
        intent.putExtra("tournamentName", currentTournament.getTournamentName());
        intent.putExtra("roundNo", roundNo);
        intent.putExtra("groupNo", groupNo);
        intent.putExtra("gameType", currentTournament.getGameType());
        intent.putExtra("teamsPerGroup", currentTournament.getTeamsPerGroup());
        intent.putExtra("isAdmin", true);
        startActivity(intent);
    }

    private void saveAllChanges() {
        try {
            if (!hasUnsavedChanges || registrationsList.isEmpty()) {
                Toast.makeText(this, "No changes to save", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Saving changes...", Toast.LENGTH_SHORT).show();
            int totalUpdates = registrationsList.size();
            final int[] completedUpdates = {0};

            // Save each registration's updated data
            for (RegistrationData registration : registrationsList) {
                if (registration.getRegistrationId() != null) {
                    java.util.Map<String, Object> updates = new java.util.HashMap<>();
                    updates.put("slotNo", registration.getSlotNo());
                    updates.put("groupNo", registration.getGroupNo());
                    updates.put("roundNo", registration.getRoundNo());

                    mDatabase.child("tournamentregistrations").child(tournamentId)
                            .child("registrations").child(registration.getRegistrationId())
                            .updateChildren(updates)
                            .addOnSuccessListener(aVoid -> {
                                completedUpdates[0]++;
                                if (completedUpdates[0] >= totalUpdates) {
                                    // All updates completed
                                    Toast.makeText(TournamentDetailActivity.this,
                                        "All changes saved successfully!", Toast.LENGTH_SHORT).show();
                                    hasUnsavedChanges = false;
                                    saveChangesButton.setVisibility(View.GONE);

                                    // Refresh the round/group buttons
                                    createRoundGroupButtons();
                                }
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error saving registration: " + registration.getRegistrationId(), e);
                                Toast.makeText(TournamentDetailActivity.this,
                                    "Error saving some changes", Toast.LENGTH_SHORT).show();
                            });
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in saveAllChanges", e);
            Toast.makeText(this, "Error saving changes", Toast.LENGTH_SHORT).show();
        }
    }
}
