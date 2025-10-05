package com.infesports.infamousesports;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CreateTournamentActivity extends AppCompatActivity {
    private static final String TAG = "CreateTournamentActivity";

    private EditText tournamentNameInput, tournamentBannerInput;
    private Button regStartDateButton, regStartTimeButton, regEndDateButton, regEndTimeButton;
    private Button matchStartDateButton, matchStartTimeButton, matchEndDateButton, matchEndTimeButton;
    private RadioGroup entryTypeRadioGroup;
    private LinearLayout entryFeeLayout;
    private EditText entryFeeInput, prizePoolInput, totalSlotsInput, teamsPerGroupInput;
    private TextView totalGroupsText, tournamentStatusText;
    private Button cancelButton, createTournamentButton;
    private Spinner gameSpinner, gameTypeSpinner; // Added gameTypeSpinner

    // Store selected dates and times
    private String regStartDate = "", regStartTime = "";
    private String regEndDate = "", regEndTime = "";
    private String matchStartDate = "", matchStartTime = "";
    private String matchEndDate = "", matchEndTime = "";

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_create_tournament);
            initViews();
            setupClickListeners();
            setupTextWatchers();

            // Initialize Firebase Auth and Database
            mAuth = FirebaseAuth.getInstance();
            mDatabase = FirebaseDatabase.getInstance().getReference();

        } catch (Exception e) {
            Toast.makeText(this, "Error loading Create Tournament page", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            tournamentNameInput = findViewById(R.id.tournament_name_input);
            tournamentBannerInput = findViewById(R.id.tournament_banner_input);

            regStartDateButton = findViewById(R.id.reg_start_date_button);
            regStartTimeButton = findViewById(R.id.reg_start_time_button);
            regEndDateButton = findViewById(R.id.reg_end_date_button);
            regEndTimeButton = findViewById(R.id.reg_end_time_button);

            matchStartDateButton = findViewById(R.id.match_start_date_button);
            matchStartTimeButton = findViewById(R.id.match_start_time_button);
            matchEndDateButton = findViewById(R.id.match_end_date_button);
            matchEndTimeButton = findViewById(R.id.match_end_time_button);

            entryTypeRadioGroup = findViewById(R.id.entry_type_radio_group);
            entryFeeLayout = findViewById(R.id.entry_fee_layout);
            entryFeeInput = findViewById(R.id.entry_fee_input);

            prizePoolInput = findViewById(R.id.prize_pool_input);
            totalSlotsInput = findViewById(R.id.total_slots_input);
            teamsPerGroupInput = findViewById(R.id.teams_per_group_input);
            totalGroupsText = findViewById(R.id.total_groups_text);
            tournamentStatusText = findViewById(R.id.tournament_status_text);

            cancelButton = findViewById(R.id.cancel_button);
            createTournamentButton = findViewById(R.id.create_tournament_button);
            gameSpinner = findViewById(R.id.game_spinner);
            gameTypeSpinner = findViewById(R.id.game_type_spinner); // Initialize gameTypeSpinner

            // Setup custom spinner adapter for better styling
            setupGameSpinner();

        } catch (Exception e) {
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupGameSpinner() {
        try {
            // Setup Game Spinner
            String[] games = getResources().getStringArray(R.array.game_options);
            ArrayAdapter<String> gameAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, games) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    TextView view = (TextView) super.getView(position, convertView, parent);
                    view.setTextColor(getResources().getColor(R.color.text_primary, null));
                    view.setTextSize(16);
                    view.setPadding(16, 16, 16, 16);
                    view.setBackgroundColor(getResources().getColor(android.R.color.transparent, null));
                    return view;
                }

                @Override
                public View getDropDownView(int position, View convertView, ViewGroup parent) {
                    TextView view = (TextView) super.getDropDownView(position, convertView, parent);
                    view.setTextColor(getResources().getColor(R.color.text_primary, null));
                    view.setBackgroundColor(getResources().getColor(R.color.surface, null));
                    view.setTextSize(16);
                    view.setPadding(24, 16, 24, 16);
                    view.setBackground(getResources().getDrawable(android.R.drawable.list_selector_background, null));
                    return view;
                }
            };
            gameAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            gameSpinner.setAdapter(gameAdapter);
            gameSpinner.setSelection(0);

            // Setup Game Type Spinner
            String[] gameTypes = getResources().getStringArray(R.array.game_type_options);
            ArrayAdapter<String> gameTypeAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, gameTypes) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    TextView view = (TextView) super.getView(position, convertView, parent);
                    view.setTextColor(getResources().getColor(R.color.text_primary, null));
                    view.setTextSize(16);
                    view.setPadding(16, 16, 16, 16);
                    view.setBackgroundColor(getResources().getColor(android.R.color.transparent, null));
                    return view;
                }

                @Override
                public View getDropDownView(int position, View convertView, ViewGroup parent) {
                    TextView view = (TextView) super.getDropDownView(position, convertView, parent);
                    view.setTextColor(getResources().getColor(R.color.text_primary, null));
                    view.setBackgroundColor(getResources().getColor(R.color.surface, null));
                    view.setTextSize(16);
                    view.setPadding(24, 16, 24, 16);
                    view.setBackground(getResources().getDrawable(android.R.drawable.list_selector_background, null));
                    return view;
                }
            };
            gameTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            gameTypeSpinner.setAdapter(gameTypeAdapter);
            gameTypeSpinner.setSelection(0); // Default to "Solo"

        } catch (Exception e) {
            Log.e(TAG, "Error setting up spinners", e);
        }
    }

    private void setupClickListeners() {
        try {
            // Header navigation
            findViewById(R.id.app_name_header).setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(CreateTournamentActivity.this, HomeActivity.class);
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

            // Entry type radio buttons
            entryTypeRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
                if (checkedId == R.id.paid_entry_radio) {
                    entryFeeLayout.setVisibility(View.VISIBLE);
                } else {
                    entryFeeLayout.setVisibility(View.GONE);
                }
            });

            // Date and Time pickers
            regStartDateButton.setOnClickListener(v -> showDatePicker((year, month, day) -> {
                regStartDate = String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year);
                regStartDateButton.setText(regStartDate);
            }));

            regStartTimeButton.setOnClickListener(v -> showTimePicker((hour, minute) -> {
                regStartTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
                regStartTimeButton.setText(regStartTime);
            }));

            regEndDateButton.setOnClickListener(v -> showDatePicker((year, month, day) -> {
                regEndDate = String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year);
                regEndDateButton.setText(regEndDate);
            }));

            regEndTimeButton.setOnClickListener(v -> showTimePicker((hour, minute) -> {
                regEndTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
                regEndTimeButton.setText(regEndTime);
            }));

            matchStartDateButton.setOnClickListener(v -> showDatePicker((year, month, day) -> {
                matchStartDate = String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year);
                matchStartDateButton.setText(matchStartDate);
            }));

            matchStartTimeButton.setOnClickListener(v -> showTimePicker((hour, minute) -> {
                matchStartTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
                matchStartTimeButton.setText(matchStartTime);
            }));

            matchEndDateButton.setOnClickListener(v -> showDatePicker((year, month, day) -> {
                matchEndDate = String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year);
                matchEndDateButton.setText(matchEndDate);
            }));

            matchEndTimeButton.setOnClickListener(v -> showTimePicker((hour, minute) -> {
                matchEndTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
                matchEndTimeButton.setText(matchEndTime);
            }));

            // Action buttons
            cancelButton.setOnClickListener(v -> finish());
            createTournamentButton.setOnClickListener(v -> createTournament());

        } catch (Exception e) {
            // Ignore click listener errors
        }
    }

    private void setupTextWatchers() {
        // Auto-calculate total groups when slots or teams per group changes
        TextWatcher groupCalculator = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateTotalGroups();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        totalSlotsInput.addTextChangedListener(groupCalculator);
        teamsPerGroupInput.addTextChangedListener(groupCalculator);
    }

    private void calculateTotalGroups() {
        try {
            String slotsStr = totalSlotsInput.getText().toString().trim();
            String teamsPerGroupStr = teamsPerGroupInput.getText().toString().trim();

            if (!slotsStr.isEmpty() && !teamsPerGroupStr.isEmpty()) {
                int totalSlots = Integer.parseInt(slotsStr);
                int teamsPerGroup = Integer.parseInt(teamsPerGroupStr);

                if (teamsPerGroup > 0) {
                    int totalGroups = (int) Math.ceil((double) totalSlots / teamsPerGroup);
                    totalGroupsText.setText(String.valueOf(totalGroups));
                } else {
                    totalGroupsText.setText("0");
                }
            } else {
                totalGroupsText.setText("0");
            }
        } catch (NumberFormatException e) {
            totalGroupsText.setText("0");
        }
    }

    private void createTournament() {
        try {
            // Validate inputs
            if (!validateInputs()) {
                return;
            }

            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser == null) {
                Toast.makeText(this, "Please sign in first", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create tournament object
            String tournamentId = mDatabase.child("tournaments").push().getKey();
            if (tournamentId == null) {
                Toast.makeText(this, "Error generating tournament ID", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> tournament = new HashMap<>();
            tournament.put("tournamentId", tournamentId);
            tournament.put("tournamentName", tournamentNameInput.getText().toString().trim());
            tournament.put("tournamentBanner", tournamentBannerInput.getText().toString().trim());
            tournament.put("game", gameSpinner.getSelectedItem().toString());
            tournament.put("gameType", gameTypeSpinner.getSelectedItem().toString()); // Add game type

            // Registration dates
            tournament.put("regStartDate", regStartDate);
            tournament.put("regStartTime", regStartTime);
            tournament.put("regEndDate", regEndDate);
            tournament.put("regEndTime", regEndTime);

            // Match dates
            tournament.put("matchStartDate", matchStartDate);
            tournament.put("matchStartTime", matchStartTime);
            tournament.put("matchEndDate", matchEndDate);
            tournament.put("matchEndTime", matchEndTime);

            // Entry type and fee
            boolean isPaidEntry = entryTypeRadioGroup.getCheckedRadioButtonId() == R.id.paid_entry_radio;
            tournament.put("isPaidEntry", isPaidEntry);
            if (isPaidEntry) {
                tournament.put("entryFee", Double.parseDouble(entryFeeInput.getText().toString().trim()));
            } else {
                tournament.put("entryFee", 0.0);
            }

            // Tournament details
            tournament.put("prizePool", Double.parseDouble(prizePoolInput.getText().toString().trim()));
            tournament.put("totalSlots", Integer.parseInt(totalSlotsInput.getText().toString().trim()));
            tournament.put("teamsPerGroup", Integer.parseInt(teamsPerGroupInput.getText().toString().trim()));
            tournament.put("totalGroups", Integer.parseInt(totalGroupsText.getText().toString()));
            tournament.put("status", calculateTournamentStatus());
            tournament.put("createdBy", currentUser.getUid());
            tournament.put("createdAt", System.currentTimeMillis());
            tournament.put("registeredTeams", 0);

            // Save to Firebase
            mDatabase.child("tournaments").child(tournamentId).setValue(tournament)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Tournament created successfully");

                        // Send notification to all users about new tournament
                        NotificationService.sendTournamentCreatedNotification(
                            tournamentId,
                            tournamentNameInput.getText().toString().trim(),
                            gameSpinner.getSelectedItem().toString(),
                            currentUser.getUid()
                        );

                        Toast.makeText(CreateTournamentActivity.this,
                            "Tournament created successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error creating tournament", e);
                        Toast.makeText(CreateTournamentActivity.this,
                            "Error creating tournament. Please try again.", Toast.LENGTH_SHORT).show();
                    });

        } catch (Exception e) {
            Log.e(TAG, "Error in createTournament", e);
            Toast.makeText(this, "Error creating tournament", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInputs() {
        // Validate tournament name
        if (tournamentNameInput.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Tournament name is required", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Validate dates
        if (regStartDate.isEmpty() || regStartTime.isEmpty()) {
            Toast.makeText(this, "Registration start date and time are required", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (regEndDate.isEmpty() || regEndTime.isEmpty()) {
            Toast.makeText(this, "Registration end date and time are required", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (matchStartDate.isEmpty() || matchStartTime.isEmpty()) {
            Toast.makeText(this, "Match start date and time are required", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (matchEndDate.isEmpty() || matchEndTime.isEmpty()) {
            Toast.makeText(this, "Match end date and time are required", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Validate paid entry fee
        if (entryTypeRadioGroup.getCheckedRadioButtonId() == R.id.paid_entry_radio) {
            if (entryFeeInput.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, "Entry fee is required for paid tournaments", Toast.LENGTH_SHORT).show();
                return false;
            }
            try {
                double fee = Double.parseDouble(entryFeeInput.getText().toString().trim());
                if (fee <= 0) {
                    Toast.makeText(this, "Entry fee must be greater than 0", Toast.LENGTH_SHORT).show();
                    return false;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid entry fee format", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        // Validate prize pool
        if (prizePoolInput.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Prize pool is required", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Validate slots and teams per group
        if (totalSlotsInput.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Total slots is required", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (teamsPerGroupInput.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Teams per group is required", Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            int totalSlots = Integer.parseInt(totalSlotsInput.getText().toString().trim());
            int teamsPerGroup = Integer.parseInt(teamsPerGroupInput.getText().toString().trim());

            if (totalSlots <= 0) {
                Toast.makeText(this, "Total slots must be greater than 0", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (teamsPerGroup <= 0) {
                Toast.makeText(this, "Teams per group must be greater than 0", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private String calculateTournamentStatus() {
        long currentTime = System.currentTimeMillis();
        // For now, return "Coming Soon" - you can implement more complex logic based on dates
        return "Coming Soon";
    }

    private void showDatePicker(DateSetListener listener) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            R.style.CustomDatePickerTheme,
            (view, year, month, dayOfMonth) -> listener.onDateSet(year, month, dayOfMonth),
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showTimePicker(TimeSetListener listener) {
        Calendar calendar = Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(
            this,
            R.style.CustomTimePickerTheme,
            (view, hourOfDay, minute) -> listener.onTimeSet(hourOfDay, minute),
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        );
        timePickerDialog.show();
    }


    private void showProfileMenu(View view) {
        try {
            PopupMenu popup = new PopupMenu(this, view);
            popup.getMenuInflater().inflate(R.menu.profile_menu, popup.getMenu());

            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.menu_profile) {
                    try {
                        Intent intent = new Intent(CreateTournamentActivity.this, ProfileActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(CreateTournamentActivity.this, "Profile page coming soon!", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    try {
                        Intent intent = new Intent(CreateTournamentActivity.this, MyTeamActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(CreateTournamentActivity.this, "My Team page coming soon!", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    try {
                        Intent intent = new Intent(CreateTournamentActivity.this, AdminPanelActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(CreateTournamentActivity.this, "Admin panel coming soon!", Toast.LENGTH_SHORT).show();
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
            Intent intent = new Intent(CreateTournamentActivity.this, LandingActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            finish();
        }
    }

    // Functional interfaces for date and time callbacks
    interface DateSetListener {
        void onDateSet(int year, int month, int day);
    }

    interface TimeSetListener {
        void onTimeSet(int hour, int minute);
    }
}
