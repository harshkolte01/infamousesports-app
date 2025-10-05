package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.infesports.infamousesports.models.Tournament;
import com.infesports.infamousesports.models.User;

import java.util.ArrayList;
import java.util.List;

public class TournamentActivity extends AppCompatActivity {
    private static final String TAG = "TournamentActivity";

    private RecyclerView tournamentsRecyclerView;
    private TournamentAdapter tournamentAdapter;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private User currentUserData;
    private List<Tournament> allTournaments;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_tournament);

            // Initialize Firebase
            mAuth = FirebaseAuth.getInstance();
            mDatabase = FirebaseDatabase.getInstance().getReference();
            allTournaments = new ArrayList<>();

            initViews();
            setupRecyclerView();
            loadUserData();
            loadTournaments();
            setupClickListeners();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading Tournament page", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            tournamentsRecyclerView = findViewById(R.id.tournaments_recycler);
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupRecyclerView() {
        try {
            if (tournamentsRecyclerView != null) {
                tournamentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
                tournamentAdapter = new TournamentAdapter(this, allTournaments);
                tournamentsRecyclerView.setAdapter(tournamentAdapter);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error setting up tournaments list", Toast.LENGTH_SHORT).show();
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

    private void loadTournaments() {
        try {
            Toast.makeText(this, "Loading tournaments...", Toast.LENGTH_SHORT).show();

            mDatabase.child("tournaments")
                    .addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            allTournaments.clear();

                            if (dataSnapshot.exists()) {
                                for (DataSnapshot tournamentSnapshot : dataSnapshot.getChildren()) {
                                    Tournament tournament = tournamentSnapshot.getValue(Tournament.class);
                                    if (tournament != null) {
                                        // Calculate current status
                                        String status = calculateTournamentStatus(tournament);
                                        tournament.setStatus(status);
                                        allTournaments.add(tournament);
                                    }
                                }
                            }

                            if (tournamentAdapter != null) {
                                tournamentAdapter.updateTournaments(allTournaments);
                            }

                            if (allTournaments.isEmpty()) {
                                Toast.makeText(TournamentActivity.this,
                                    "No tournaments available", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                            Log.e(TAG, "Error loading tournaments", databaseError.toException());
                            Toast.makeText(TournamentActivity.this,
                                "Error loading tournaments", Toast.LENGTH_SHORT).show();
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "Error in loadTournaments", e);
            Toast.makeText(this, "Error loading tournaments", Toast.LENGTH_SHORT).show();
        }
    }

    private String calculateTournamentStatus(Tournament tournament) {
        try {
            long currentTime = System.currentTimeMillis();

            // Parse dates (assuming format: dd/MM/yyyy and time: HH:mm)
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
            return "Upcoming"; // Default fallback
        }
    }

    private long parseDateTime(String date, String time) {
        try {
            if (date == null || time == null || date.isEmpty() || time.isEmpty()) {
                return 0;
            }

            // Parse date (dd/MM/yyyy) and time (HH:mm)
            String[] dateParts = date.split("/");
            String[] timeParts = time.split(":");

            if (dateParts.length == 3 && timeParts.length == 2) {
                int day = Integer.parseInt(dateParts[0]);
                int month = Integer.parseInt(dateParts[1]) - 1; // Month is 0-based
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

    private void setupClickListeners() {
        try {
            // Navigate back to home when app name is clicked
            findViewById(R.id.app_name_header).setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(TournamentActivity.this, HomeActivity.class);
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
        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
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
                    try {
                        Intent intent = new Intent(TournamentActivity.this, ProfileActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(TournamentActivity.this, "Profile page coming soon!", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    try {
                        Intent intent = new Intent(TournamentActivity.this, MyTeamActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(TournamentActivity.this, "My Team page coming soon!", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    if (currentUserData != null && "admin".equalsIgnoreCase(currentUserData.getRole())) {
                        try {
                            Intent intent = new Intent(TournamentActivity.this, AdminPanelActivity.class);
                            startActivity(intent);
                        } catch (Exception e) {
                            Toast.makeText(TournamentActivity.this, "Admin panel coming soon!", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(TournamentActivity.this, "Access denied: Admin only", Toast.LENGTH_SHORT).show();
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
            mAuth.signOut();
            Intent intent = new Intent(TournamentActivity.this, LandingActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            finish();
        }
    }
}
