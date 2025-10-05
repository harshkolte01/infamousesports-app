package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.infesports.infamousesports.models.Tournament;
import com.infesports.infamousesports.models.User;

public class TournamentDetailViewActivity extends AppCompatActivity {
    private static final String TAG = "TournamentDetailView";

    private ImageView tournamentBanner;
    private TextView tournamentNameText, tournamentGameText, tournamentStatusText;
    private TextView regStartDateText, regEndDateText, matchStartDateText, matchEndDateText;
    private TextView entryTypeText, entryFeeText, prizePoolText;
    private TextView totalSlotsText, registeredTeamsText, teamsPerGroupText, totalGroupsText;
    private TextView createdByText, createdAtText;
    private Button registerButton, viewDetailsButton;
    private TextView statusMessageText, progressPercentageText, progressStatusText;
    private ProgressBar registrationProgressBar;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private String tournamentId;
    private Tournament tournament;
    private User currentUserData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_tournament_detail_view);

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
            loadUserData();
            loadTournamentDetails();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading Tournament Details", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            tournamentBanner = findViewById(R.id.tournament_banner);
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

            createdByText = findViewById(R.id.created_by_text);
            createdAtText = findViewById(R.id.created_at_text);

            registerButton = findViewById(R.id.register_button);
            viewDetailsButton = findViewById(R.id.view_details_button);

            statusMessageText = findViewById(R.id.status_message_text);
            progressPercentageText = findViewById(R.id.progress_percentage_text);
            progressStatusText = findViewById(R.id.progress_status_text);
            registrationProgressBar = findViewById(R.id.registration_progress_bar);
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        try {
            // Header navigation
            findViewById(R.id.app_name_header).setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(TournamentDetailViewActivity.this, HomeActivity.class);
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

            // Register button
            if (registerButton != null) {
                registerButton.setOnClickListener(v -> registerForTournament());
            }

            // View details button
            if (viewDetailsButton != null) {
                viewDetailsButton.setOnClickListener(v -> viewTournamentDetails());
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

    private void loadTournamentDetails() {
        try {
            Toast.makeText(this, "Loading tournament details...", Toast.LENGTH_SHORT).show();

            mDatabase.child("tournaments").child(tournamentId)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            if (dataSnapshot.exists()) {
                                tournament = dataSnapshot.getValue(Tournament.class);
                                if (tournament != null) {
                                    displayTournamentDetails(tournament);
                                } else {
                                    Toast.makeText(TournamentDetailViewActivity.this,
                                        "Error loading tournament data", Toast.LENGTH_SHORT).show();
                                    finish();
                                }
                            } else {
                                Toast.makeText(TournamentDetailViewActivity.this,
                                    "Tournament not found", Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                            Log.e(TAG, "Error loading tournament details", databaseError.toException());
                            Toast.makeText(TournamentDetailViewActivity.this,
                                "Error loading tournament details", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "Error in loadTournamentDetails", e);
            Toast.makeText(this, "Error loading tournament details", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayTournamentDetails(Tournament tournament) {
        try {
            // Load tournament banner
            if (tournament.getTournamentBanner() != null && !tournament.getTournamentBanner().isEmpty()) {
                Glide.with(this)
                        .load(tournament.getTournamentBanner())
                        .placeholder(R.drawable.logo_infamous_esports)
                        .error(R.drawable.logo_infamous_esports)
                        .into(tournamentBanner);
            } else {
                tournamentBanner.setImageResource(R.drawable.logo_infamous_esports);
            }

            // Basic info
            tournamentNameText.setText(tournament.getTournamentName() != null ?
                tournament.getTournamentName() : "Unknown Tournament");

            // Display game and game type together
            String gameDisplay = tournament.getGame() != null ? tournament.getGame() : "Unknown Game";
            if (tournament.getGameType() != null && !tournament.getGameType().isEmpty()) {
                gameDisplay += " (" + tournament.getGameType() + ")";
            }
            tournamentGameText.setText(gameDisplay);

            tournamentStatusText.setText(tournament.getStatus() != null ?
                tournament.getStatus() : "Unknown Status");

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
                entryFeeText.setText("₹" + String.format("%.0f", tournament.getEntryFee()));
                entryFeeText.setVisibility(View.VISIBLE);
            } else {
                entryFeeText.setVisibility(View.GONE);
            }

            // Prize and slots
            prizePoolText.setText("₹" + String.format("%.0f", tournament.getPrizePool()));
            totalSlotsText.setText(String.valueOf(tournament.getTotalSlots()));
            registeredTeamsText.setText(String.valueOf(tournament.getRegisteredTeams()));
            teamsPerGroupText.setText(String.valueOf(tournament.getTeamsPerGroup()));
            totalGroupsText.setText(String.valueOf(tournament.getTotalGroups()));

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

            // Update button visibility based on tournament status
            updateButtonVisibility(tournament);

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

    private void updateButtonVisibility(Tournament tournament) {
        if (registerButton == null || viewDetailsButton == null || statusMessageText == null) return;

        // Calculate current tournament status
        String status = calculateTournamentStatus(tournament);
        tournament.setStatus(status);

        // Load and update registration progress
        loadRegistrationProgress();

        // Update UI based on status
        switch (status.toLowerCase()) {
            case "upcoming":
                registerButton.setVisibility(View.GONE);
                viewDetailsButton.setVisibility(View.GONE);
                statusMessageText.setVisibility(View.VISIBLE);
                statusMessageText.setText("Registration will start soon");
                statusMessageText.setEnabled(false);
                break;

            case "registration open":
                checkUserRegistrationStatus();
                break;

            case "registration closed":
                registerButton.setVisibility(View.GONE);
                viewDetailsButton.setVisibility(View.VISIBLE);
                viewDetailsButton.setText("Registration Closed");
                viewDetailsButton.setEnabled(false);
                viewDetailsButton.setBackgroundTintList(getResources().getColorStateList(R.color.text_secondary, null));
                statusMessageText.setVisibility(View.GONE);
                break;

            case "live":
            case "ongoing":
                registerButton.setVisibility(View.GONE);
                viewDetailsButton.setVisibility(View.VISIBLE);
                viewDetailsButton.setText("View Details");
                viewDetailsButton.setEnabled(true);
                viewDetailsButton.setBackgroundTintList(getResources().getColorStateList(R.color.secondary, null));
                statusMessageText.setVisibility(View.GONE);
                break;

            case "completed":
                registerButton.setVisibility(View.GONE);
                viewDetailsButton.setVisibility(View.VISIBLE);
                viewDetailsButton.setText("View Details");
                viewDetailsButton.setEnabled(false);
                viewDetailsButton.setBackgroundTintList(getResources().getColorStateList(R.color.text_secondary, null));
                statusMessageText.setVisibility(View.GONE);
                break;

            default:
                registerButton.setVisibility(View.GONE);
                viewDetailsButton.setVisibility(View.GONE);
                statusMessageText.setVisibility(View.VISIBLE);
                statusMessageText.setText("Tournament status unknown");
                break;
        }
    }

    private String calculateTournamentStatus(Tournament tournament) {
        try {
            long currentTime = System.currentTimeMillis();

            long regStartTime = parseDateTime(tournament.getRegStartDate(), tournament.getRegStartTime());
            long regEndTime = parseDateTime(tournament.getRegEndDate(), tournament.getRegEndTime());
            long matchStartTime = parseDateTime(tournament.getMatchStartDate(), tournament.getMatchStartTime());
            long matchEndTime = parseDateTime(tournament.getMatchEndDate(), tournament.getMatchEndTime());

            if (currentTime < regStartTime) {
                return "Upcoming";
            } else if (currentTime >= regStartTime && currentTime <= regEndTime) {
                return "Registration Open";
            } else if (currentTime > regEndTime && currentTime < matchStartTime) {
                return "Registration Closed";
            } else if (currentTime >= matchStartTime && currentTime <= matchEndTime) {
                return "Live";
            } else if (currentTime > matchEndTime) {
                return "Completed";
            } else {
                return "Upcoming";
            }
        } catch (Exception e) {
            return "Upcoming";
        }
    }

    private long parseDateTime(String date, String time) {
        try {
            if (date == null || time == null || date.isEmpty() || time.isEmpty()) {
                return 0;
            }

            String[] dateParts = date.split("/");
            String[] timeParts = time.split(":");

            if (dateParts.length == 3 && timeParts.length == 2) {
                int day = Integer.parseInt(dateParts[0]);
                int month = Integer.parseInt(dateParts[1]) - 1;
                int year = Integer.parseInt(dateParts[2]);
                int hour = Integer.parseInt(timeParts[0]);
                int minute = Integer.parseInt(timeParts[1]);

                java.util.Calendar calendar = java.util.Calendar.getInstance();
                calendar.set(year, month, day, hour, minute, 0);
                return calendar.getTimeInMillis();
            }
        } catch (Exception e) {
            // Return current time as fallback
        }
        return System.currentTimeMillis();
    }

    private void checkUserRegistrationStatus() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        mDatabase.child("tournamentregistrations").child(tournamentId).child("registrations")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        boolean isUserRegistered = false;
                        int userGroupNo = 1;
                        int userRoundNo = 1;

                        // Check if current user is already registered and get their group/round
                        for (DataSnapshot registration : dataSnapshot.getChildren()) {
                            String registeredUserId = registration.child("userId").getValue(String.class);
                            if (currentUser.getUid().equals(registeredUserId)) {
                                isUserRegistered = true;
                                Integer groupNo = registration.child("groupNo").getValue(Integer.class);
                                Integer roundNo = registration.child("roundNo").getValue(Integer.class);
                                if (groupNo != null) userGroupNo = groupNo;
                                if (roundNo != null) userRoundNo = roundNo;
                                break;
                            }
                        }

                        if (isUserRegistered) {
                            registerButton.setVisibility(View.GONE);
                            viewDetailsButton.setVisibility(View.VISIBLE);
                            viewDetailsButton.setText("MATCH DETAIL: R" + userRoundNo + " G" + userGroupNo);
                            viewDetailsButton.setEnabled(true);
                            viewDetailsButton.setBackgroundTintList(getResources().getColorStateList(R.color.secondary, null));
                            statusMessageText.setVisibility(View.GONE);

                            // Store user's round and group for later use
                            final int finalUserGroupNo = userGroupNo;
                            final int finalUserRoundNo = userRoundNo;

                            // Update click listener for match details
                            viewDetailsButton.setOnClickListener(v -> showMatchDetails(finalUserRoundNo, finalUserGroupNo));
                        } else {
                            registerButton.setVisibility(View.VISIBLE);
                            registerButton.setText("Register Here");
                            registerButton.setEnabled(true);
                            viewDetailsButton.setVisibility(View.GONE);
                            statusMessageText.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error checking registration status", databaseError.toException());
                    }
                });
    }

    private void loadRegistrationProgress() {
        mDatabase.child("tournamentregistrations").child(tournamentId).child("registrations")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        int registeredCount = (int) dataSnapshot.getChildrenCount();
                        int totalSlots = tournament.getTotalSlots();

                        // Update progress bar
                        int progressPercentage = totalSlots > 0 ? (registeredCount * 100) / totalSlots : 0;
                        registrationProgressBar.setProgress(progressPercentage);
                        progressPercentageText.setText(progressPercentage + "%");
                        progressStatusText.setText(registeredCount + " / " + totalSlots + " teams registered");

                        // Update tournament's registered teams count
                        tournament.setRegisteredTeams(registeredCount);
                        registeredTeamsText.setText(String.valueOf(registeredCount));
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error loading registration progress", databaseError.toException());
                    }
                });
    }

    private void registerForTournament() {
        if (tournament == null || currentUserData == null) return;

        if ("Solo".equalsIgnoreCase(tournament.getGameType())) {
            showSoloRegistrationDialog();
        } else if ("Squad".equalsIgnoreCase(tournament.getGameType())) {
            showSquadRegistrationDialog();
        } else {
            Toast.makeText(this, "Unknown game type", Toast.LENGTH_SHORT).show();
        }
    }

    private void viewTournamentDetails() {
        if (tournament == null) return;

        // TODO: Implement detailed registration view
        Toast.makeText(this, "Registration details coming soon!", Toast.LENGTH_SHORT).show();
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
                    startActivity(new Intent(TournamentDetailViewActivity.this, ProfileActivity.class));
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    startActivity(new Intent(TournamentDetailViewActivity.this, MyTeamActivity.class));
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    if (currentUserData != null && "admin".equalsIgnoreCase(currentUserData.getRole())) {
                        startActivity(new Intent(TournamentDetailViewActivity.this, AdminPanelActivity.class));
                    } else {
                        Toast.makeText(TournamentDetailViewActivity.this, "Access denied: Admin only", Toast.LENGTH_SHORT).show();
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
        Intent intent = new Intent(TournamentDetailViewActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showSoloRegistrationDialog() {
        try {
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_solo_registration, null);

            TextView tournamentNameText = dialogView.findViewById(R.id.dialog_tournament_name);
            TextView usernameText = dialogView.findViewById(R.id.dialog_username);
            TextView gameModeText = dialogView.findViewById(R.id.dialog_game_mode);
            Button cancelButton = dialogView.findViewById(R.id.dialog_cancel_button);
            Button registerButton = dialogView.findViewById(R.id.dialog_register_button);

            // Set dialog data
            tournamentNameText.setText(tournament.getTournamentName());
            usernameText.setText(currentUserData.getUsername());
            gameModeText.setText("Solo");

            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setView(dialogView)
                    .setCancelable(false)
                    .create();

            cancelButton.setOnClickListener(v -> dialog.dismiss());

            registerButton.setOnClickListener(v -> {
                dialog.dismiss();
                registerSoloPlayer();
            });

            dialog.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing solo registration dialog", e);
            Toast.makeText(this, "Error showing registration dialog", Toast.LENGTH_SHORT).show();
        }
    }

    private void showSquadRegistrationDialog() {
        try {
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_squad_registration, null);

            TextView tournamentNameText = dialogView.findViewById(R.id.dialog_tournament_name);
            Spinner teamSpinner = dialogView.findViewById(R.id.team_selection_spinner);
            TextView teamNameText = dialogView.findViewById(R.id.selected_team_name);
            TextView teamPlayersText = dialogView.findViewById(R.id.selected_team_players);
            View teamDetailsLayout = dialogView.findViewById(R.id.team_details_layout);
            Button cancelButton = dialogView.findViewById(R.id.dialog_cancel_button);
            Button registerButton = dialogView.findViewById(R.id.dialog_register_button);

            // Set tournament name
            tournamentNameText.setText(tournament.getTournamentName());

            // Load user's teams and setup spinner
            loadUserTeamsForSpinner(teamSpinner, teamNameText, teamPlayersText, teamDetailsLayout);

            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setView(dialogView)
                    .setCancelable(false)
                    .create();

            cancelButton.setOnClickListener(v -> dialog.dismiss());

            registerButton.setOnClickListener(v -> {
                if (teamSpinner.getSelectedItem() != null) {
                    dialog.dismiss();
                    registerSquadTeam((String) teamSpinner.getSelectedItem());
                } else {
                    Toast.makeText(TournamentDetailViewActivity.this, "Please select a team", Toast.LENGTH_SHORT).show();
                }
            });

            dialog.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing squad registration dialog", e);
            Toast.makeText(this, "Error showing registration dialog", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadUserTeamsForSpinner(Spinner teamSpinner, TextView teamNameText, TextView teamPlayersText, View teamDetailsLayout) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        mDatabase.child("teams").orderByChild("teamLeaderId").equalTo(currentUser.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        java.util.List<String> teamNames = new java.util.ArrayList<>();
                        java.util.Map<String, DataSnapshot> teamDataMap = new java.util.HashMap<>();

                        for (DataSnapshot teamSnapshot : dataSnapshot.getChildren()) {
                            String teamName = teamSnapshot.child("teamName").getValue(String.class);
                            if (teamName != null) {
                                teamNames.add(teamName);
                                teamDataMap.put(teamName, teamSnapshot);
                            }
                        }

                        if (teamNames.isEmpty()) {
                            teamNames.add("No teams available");
                        }

                        ArrayAdapter<String> adapter = new ArrayAdapter<>(TournamentDetailViewActivity.this,
                                android.R.layout.simple_spinner_item, teamNames);
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        teamSpinner.setAdapter(adapter);

                        // Setup spinner selection listener
                        teamSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                                String selectedTeam = teamNames.get(position);
                                Button dialogRegisterButton = teamDetailsLayout.getRootView().findViewById(R.id.dialog_register_button);
                                TextView errorMessageText = teamDetailsLayout.getRootView().findViewById(R.id.team_validation_error);

                                if (!selectedTeam.equals("No teams available") && teamDataMap.containsKey(selectedTeam)) {
                                    DataSnapshot teamData = teamDataMap.get(selectedTeam);
                                    teamNameText.setText(selectedTeam);

                                    // Load team members and count them
                                    StringBuilder playersText = new StringBuilder();
                                    DataSnapshot membersSnapshot = teamData.child("members");
                                    int memberCount = 0;

                                    for (DataSnapshot member : membersSnapshot.getChildren()) {
                                        String playerIGN = member.child("playerIGN").getValue(String.class);
                                        if (playerIGN != null) {
                                            if (playersText.length() > 0) playersText.append(", ");
                                            playersText.append(playerIGN);
                                            memberCount++;
                                        }
                                    }

                                    teamPlayersText.setText(playersText.toString());
                                    teamDetailsLayout.setVisibility(View.VISIBLE);

                                    // Validate team has exactly 4 players
                                    if (memberCount == 4) {
                                        if (dialogRegisterButton != null) {
                                            dialogRegisterButton.setVisibility(View.VISIBLE);
                                            dialogRegisterButton.setEnabled(true);
                                        }
                                        if (errorMessageText != null) {
                                            errorMessageText.setVisibility(View.GONE);
                                        }
                                    } else {
                                        if (dialogRegisterButton != null) {
                                            dialogRegisterButton.setVisibility(View.GONE);
                                        }
                                        if (errorMessageText != null) {
                                            errorMessageText.setText("Team must have exactly 4 players to register. Current: " + memberCount);
                                            errorMessageText.setVisibility(View.VISIBLE);
                                        }
                                    }
                                } else {
                                    teamDetailsLayout.setVisibility(View.GONE);
                                    if (dialogRegisterButton != null) {
                                        dialogRegisterButton.setVisibility(View.GONE);
                                    }
                                    if (errorMessageText != null) {
                                        errorMessageText.setVisibility(View.GONE);
                                    }
                                }
                            }

                            @Override
                            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                                teamDetailsLayout.setVisibility(View.GONE);
                                Button dialogRegisterButton = teamDetailsLayout.getRootView().findViewById(R.id.dialog_register_button);
                                TextView errorMessageText = teamDetailsLayout.getRootView().findViewById(R.id.team_validation_error);

                                if (dialogRegisterButton != null) {
                                    dialogRegisterButton.setVisibility(View.GONE);
                                }
                                if (errorMessageText != null) {
                                    errorMessageText.setVisibility(View.GONE);
                                }
                            }
                        });
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error loading user teams", databaseError.toException());
                        Toast.makeText(TournamentDetailViewActivity.this, "Error loading teams", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void registerSoloPlayer() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || tournament == null) return;

        // Get current registration count to calculate slot and group numbers
        mDatabase.child("tournamentregistrations").child(tournamentId).child("registrations")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        int currentRegistrations = (int) dataSnapshot.getChildrenCount();

                        // Check if tournament is full
                        if (currentRegistrations >= tournament.getTotalSlots()) {
                            Toast.makeText(TournamentDetailViewActivity.this, "Tournament is full!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Calculate slot and group numbers
                        int slotNo = currentRegistrations + 1;
                        int groupNo = ((currentRegistrations) / tournament.getTeamsPerGroup()) + 1;
                        int roundNo = 1; // Default round

                        // Create registration entry
                        java.util.Map<String, Object> registration = new java.util.HashMap<>();
                        registration.put("userId", currentUser.getUid());
                        registration.put("username", currentUserData.getUsername());
                        registration.put("slotNo", slotNo);
                        registration.put("groupNo", groupNo);
                        registration.put("roundNo", roundNo);
                        registration.put("registrationType", "solo");
                        registration.put("registrationTime", System.currentTimeMillis());

                        // Save registration
                        String registrationId = mDatabase.child("tournamentregistrations").child(tournamentId)
                                .child("registrations").push().getKey();

                        if (registrationId != null) {
                            mDatabase.child("tournamentregistrations").child(tournamentId)
                                    .child("registrations").child(registrationId)
                                    .setValue(registration)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(TournamentDetailViewActivity.this,
                                                "Registration successful! Slot: " + slotNo + ", Group: " + groupNo,
                                                Toast.LENGTH_LONG).show();

                                        // Refresh the page to update UI
                                        loadTournamentDetails();
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.e(TAG, "Error registering player", e);
                                        Toast.makeText(TournamentDetailViewActivity.this,
                                                "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
                                    });
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error checking registration count", databaseError.toException());
                        Toast.makeText(TournamentDetailViewActivity.this, "Registration failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void registerSquadTeam(String teamName) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || tournament == null) return;

        // First, get the team data
        mDatabase.child("teams").orderByChild("teamName").equalTo(teamName)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (!dataSnapshot.exists()) {
                            Toast.makeText(TournamentDetailViewActivity.this, "Team not found", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        DataSnapshot teamSnapshot = dataSnapshot.getChildren().iterator().next();
                        String teamId = teamSnapshot.getKey();

                        // Get current registration count
                        mDatabase.child("tournamentregistrations").child(tournamentId).child("registrations")
                                .addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(DataSnapshot regDataSnapshot) {
                                        int currentRegistrations = (int) regDataSnapshot.getChildrenCount();

                                        // Check if tournament is full
                                        if (currentRegistrations >= tournament.getTotalSlots()) {
                                            Toast.makeText(TournamentDetailViewActivity.this, "Tournament is full!", Toast.LENGTH_SHORT).show();
                                            return;
                                        }

                                        // Calculate slot and group numbers
                                        int slotNo = currentRegistrations + 1;
                                        int groupNo = ((currentRegistrations) / tournament.getTeamsPerGroup()) + 1;
                                        int roundNo = 1; // Default round

                                        // Get team members
                                        StringBuilder teamMembers = new StringBuilder();
                                        DataSnapshot membersSnapshot = teamSnapshot.child("members");
                                        for (DataSnapshot member : membersSnapshot.getChildren()) {
                                            String playerIGN = member.child("playerIGN").getValue(String.class);
                                            if (playerIGN != null) {
                                                if (teamMembers.length() > 0) teamMembers.append(", ");
                                                teamMembers.append(playerIGN);
                                            }
                                        }

                                        // Create registration entry
                                        java.util.Map<String, Object> registration = new java.util.HashMap<>();
                                        registration.put("userId", currentUser.getUid());
                                        registration.put("teamId", teamId);
                                        registration.put("teamName", teamName);
                                        registration.put("teamMembers", teamMembers.toString());
                                        registration.put("slotNo", slotNo);
                                        registration.put("groupNo", groupNo);
                                        registration.put("roundNo", roundNo);
                                        registration.put("registrationType", "squad");
                                        registration.put("registrationTime", System.currentTimeMillis());

                                        // Save registration
                                        String registrationId = mDatabase.child("tournamentregistrations").child(tournamentId)
                                                .child("registrations").push().getKey();

                                        if (registrationId != null) {
                                            mDatabase.child("tournamentregistrations").child(tournamentId)
                                                    .child("registrations").child(registrationId)
                                                    .setValue(registration)
                                                    .addOnSuccessListener(aVoid -> {
                                                        Toast.makeText(TournamentDetailViewActivity.this,
                                                                "Team registration successful! Slot: " + slotNo + ", Group: " + groupNo,
                                                                Toast.LENGTH_LONG).show();

                                                        // Refresh the page to update UI
                                                        loadTournamentDetails();
                                                    })
                                                    .addOnFailureListener(e -> {
                                                        Log.e(TAG, "Error registering team", e);
                                                        Toast.makeText(TournamentDetailViewActivity.this,
                                                                "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
                                                    });
                                        }
                                    }

                                    @Override
                                    public void onCancelled(DatabaseError databaseError) {
                                        Log.e(TAG, "Error checking registration count", databaseError.toException());
                                        Toast.makeText(TournamentDetailViewActivity.this, "Registration failed", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error loading team data", databaseError.toException());
                        Toast.makeText(TournamentDetailViewActivity.this, "Error loading team data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showMatchDetails(int roundNo, int groupNo) {
        // Check if user is admin or gamer and show appropriate match details
        if (currentUserData != null && "admin".equalsIgnoreCase(currentUserData.getRole())) {
            // Admin sees all groups and can post match details
            showAdminMatchDetails();
        } else {
            // Gamer sees only their group details
            showGamerMatchDetails(roundNo, groupNo);
        }
    }

    private void showGamerMatchDetails(int roundNo, int groupNo) {
        Intent intent = new Intent(this, MatchDetailsActivity.class);
        intent.putExtra("tournamentId", tournamentId);
        intent.putExtra("tournamentName", tournament.getTournamentName());
        intent.putExtra("roundNo", roundNo);
        intent.putExtra("groupNo", groupNo);
        intent.putExtra("gameType", tournament.getGameType());
        intent.putExtra("teamsPerGroup", tournament.getTeamsPerGroup());
        intent.putExtra("isAdmin", false);
        startActivity(intent);
    }

    private void showAdminMatchDetails() {
        Intent intent = new Intent(this, MatchDetailsActivity.class);
        intent.putExtra("tournamentId", tournamentId);
        intent.putExtra("tournamentName", tournament.getTournamentName());
        intent.putExtra("gameType", tournament.getGameType());
        intent.putExtra("teamsPerGroup", tournament.getTeamsPerGroup());
        intent.putExtra("totalGroups", tournament.getTotalGroups());
        intent.putExtra("isAdmin", true);
        startActivity(intent);
    }
}
