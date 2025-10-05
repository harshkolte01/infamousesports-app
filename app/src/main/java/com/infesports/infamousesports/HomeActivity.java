package com.infesports.infamousesports;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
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

public class HomeActivity extends AppCompatActivity {
    private static final int NOTIFICATION_PERMISSION_REQUEST_CODE = 101;
    private static final String TAG = "HomeActivity";

    private RecyclerView liveEventsRecyclerView, ongoingEventsRecyclerView, upcomingEventsRecyclerView, completedEventsRecyclerView;
    private TournamentAdapter liveEventsAdapter, ongoingEventsAdapter, upcomingEventsAdapter, completedEventsAdapter;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private User currentUserData;
    private NotificationService notificationService;
    private TournamentSchedulerService tournamentScheduler;

    private List<Tournament> liveEvents, ongoingEvents, upcomingEvents, completedEvents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        try {
            // Request notification permission first
            requestNotificationPermission();

            // Initialize Firebase
            mAuth = FirebaseAuth.getInstance();
            mDatabase = FirebaseDatabase.getInstance().getReference();

            // Initialize tournament lists
            liveEvents = new ArrayList<>();
            ongoingEvents = new ArrayList<>();
            upcomingEvents = new ArrayList<>();
            completedEvents = new ArrayList<>();

            // Initialize notification service
            notificationService = new NotificationService(this);
            notificationService.startListeningForNotifications();

            // Initialize and start tournament scheduler
            tournamentScheduler = new TournamentSchedulerService(this);
            tournamentScheduler.startScheduler();

            initViews();
            setupRecyclerViews();
            loadUserData();
            loadTournaments(); // Replace loadEvents() with loadTournaments()
            setupClickListeners();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading home page", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (notificationService != null) {
            notificationService.stopListening();
        }
        if (tournamentScheduler != null) {
            tournamentScheduler.stopScheduler();
        }
    }

    private void initViews() {
        try {
            liveEventsRecyclerView = findViewById(R.id.live_events_recycler);
            ongoingEventsRecyclerView = findViewById(R.id.ongoing_events_recycler);
            upcomingEventsRecyclerView = findViewById(R.id.upcoming_events_recycler);
            completedEventsRecyclerView = findViewById(R.id.completed_events_recycler);
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        try {
            // Profile icon dropdown menu
            View profileIcon = findViewById(R.id.profile_icon);
            if (profileIcon != null) {
                profileIcon.setOnClickListener(this::showProfileMenu);
            }

            // App name click to refresh/stay on home
            View appNameHeader = findViewById(R.id.app_name_header);
            if (appNameHeader != null) {
                appNameHeader.setOnClickListener(v -> {
                    Toast.makeText(this, "You're already on the home page!", Toast.LENGTH_SHORT).show();
                });
            }

            // Live Events header click to navigate to tournament page
            View liveEventsHeader = findViewById(R.id.live_events_header);
            if (liveEventsHeader != null) {
                liveEventsHeader.setOnClickListener(v -> {
                    try {
                        Intent intent = new Intent(HomeActivity.this, TournamentActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(HomeActivity.this, "Tournament page coming soon!", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        } catch (Exception e) {
            // Ignore click listener setup errors
        }
    }

    private void loadUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            return;
        }

        // Load user data from Realtime Database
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
                        // Error loading user data
                    }
                });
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
                    // Navigate to Profile
                    try {
                        Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(HomeActivity.this, "Profile page coming soon!", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    // Navigate to My Team
                    try {
                        Intent intent = new Intent(HomeActivity.this, MyTeamActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(HomeActivity.this, "My Team page coming soon!", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    // Double check user is admin before allowing access
                    if (currentUserData != null && "admin".equalsIgnoreCase(currentUserData.getRole())) {
                        try {
                            Intent intent = new Intent(HomeActivity.this, AdminPanelActivity.class);
                            startActivity(intent);
                        } catch (Exception e) {
                            Toast.makeText(HomeActivity.this, "Admin panel coming soon!", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(HomeActivity.this, "Access denied: Admin only", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (itemId == R.id.menu_logout) {
                    // Logout functionality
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
            // Sign out from Firebase
            mAuth.signOut();

            // Clear user session and navigate back to landing page
            Intent intent = new Intent(HomeActivity.this, LandingActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            finish(); // At least close this activity
        }
    }

    private void setupRecyclerViews() {
        try {
            if (liveEventsRecyclerView != null) {
                // Setup Live Events RecyclerView with horizontal scrolling
                LinearLayoutManager liveLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
                liveEventsRecyclerView.setLayoutManager(liveLayoutManager);
                liveEventsAdapter = new TournamentAdapter(this, liveEvents);
                liveEventsRecyclerView.setAdapter(liveEventsAdapter);

                // Add snap helper for smooth scrolling
                androidx.recyclerview.widget.PagerSnapHelper liveSnapHelper = new androidx.recyclerview.widget.PagerSnapHelper();
                liveSnapHelper.attachToRecyclerView(liveEventsRecyclerView);
            }

            if (ongoingEventsRecyclerView != null) {
                // Setup Ongoing Events RecyclerView with horizontal scrolling
                LinearLayoutManager ongoingLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
                ongoingEventsRecyclerView.setLayoutManager(ongoingLayoutManager);
                ongoingEventsAdapter = new TournamentAdapter(this, ongoingEvents);
                ongoingEventsRecyclerView.setAdapter(ongoingEventsAdapter);

                // Add snap helper for smooth scrolling
                androidx.recyclerview.widget.PagerSnapHelper ongoingSnapHelper = new androidx.recyclerview.widget.PagerSnapHelper();
                ongoingSnapHelper.attachToRecyclerView(ongoingEventsRecyclerView);
            }

            if (upcomingEventsRecyclerView != null) {
                // Setup Upcoming Events RecyclerView with horizontal scrolling
                LinearLayoutManager upcomingLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
                upcomingEventsRecyclerView.setLayoutManager(upcomingLayoutManager);
                upcomingEventsAdapter = new TournamentAdapter(this, upcomingEvents);
                upcomingEventsRecyclerView.setAdapter(upcomingEventsAdapter);

                // Add snap helper for smooth scrolling
                androidx.recyclerview.widget.PagerSnapHelper upcomingSnapHelper = new androidx.recyclerview.widget.PagerSnapHelper();
                upcomingSnapHelper.attachToRecyclerView(upcomingEventsRecyclerView);
            }

            if (completedEventsRecyclerView != null) {
                // Setup Completed Events RecyclerView with horizontal scrolling
                LinearLayoutManager completedLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
                completedEventsRecyclerView.setLayoutManager(completedLayoutManager);
                completedEventsAdapter = new TournamentAdapter(this, completedEvents);
                completedEventsRecyclerView.setAdapter(completedEventsAdapter);

                // Add snap helper for smooth scrolling
                androidx.recyclerview.widget.PagerSnapHelper completedSnapHelper = new androidx.recyclerview.widget.PagerSnapHelper();
                completedSnapHelper.attachToRecyclerView(completedEventsRecyclerView);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error setting up events list", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadTournaments() {
        try {
            // Clear all lists before loading
            liveEvents.clear();
            ongoingEvents.clear();
            upcomingEvents.clear();
            completedEvents.clear();

            // Load tournaments from Firebase
            mDatabase.child("tournaments")
                    .addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            // Clear lists again to prevent duplicates
                            liveEvents.clear();
                            ongoingEvents.clear();
                            upcomingEvents.clear();
                            completedEvents.clear();

                            if (dataSnapshot.exists()) {
                                for (DataSnapshot tournamentSnapshot : dataSnapshot.getChildren()) {
                                    Tournament tournament = tournamentSnapshot.getValue(Tournament.class);
                                    if (tournament != null) {
                                        // Calculate tournament status based on dates and times
                                        String status = calculateTournamentStatus(tournament);
                                        tournament.setStatus(status);

                                        // Categorize tournaments based on calculated status
                                        switch (status.toLowerCase()) {
                                            case "registration open":
                                                liveEvents.add(tournament);
                                                break;
                                            case "live":
                                            case "ongoing":
                                                ongoingEvents.add(tournament);
                                                break;
                                            case "upcoming":
                                            case "coming soon":
                                                upcomingEvents.add(tournament);
                                                break;
                                            case "completed":
                                            case "ended":
                                                completedEvents.add(tournament);
                                                break;
                                            default:
                                                upcomingEvents.add(tournament); // Default to upcoming
                                                break;
                                        }
                                    }
                                }

                                // Update all adapters
                                if (liveEventsAdapter != null) {
                                    liveEventsAdapter.updateTournaments(new ArrayList<>(liveEvents));
                                }
                                if (ongoingEventsAdapter != null) {
                                    ongoingEventsAdapter.updateTournaments(new ArrayList<>(ongoingEvents));
                                }
                                if (upcomingEventsAdapter != null) {
                                    upcomingEventsAdapter.updateTournaments(new ArrayList<>(upcomingEvents));
                                }
                                if (completedEventsAdapter != null) {
                                    completedEventsAdapter.updateTournaments(new ArrayList<>(completedEvents));
                                }
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                            Toast.makeText(HomeActivity.this, "Error loading tournaments", Toast.LENGTH_SHORT).show();
                        }
                    });
        } catch (Exception e) {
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

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_REQUEST_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
