package com.infesports.infamousesports;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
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
import com.infesports.infamousesports.models.Tournament;
import com.infesports.infamousesports.models.User;

import java.util.ArrayList;
import java.util.List;

public class ManageTournamentActivity extends AppCompatActivity {
    private static final String TAG = "ManageTournamentActivity";

    private LinearLayout tournamentsListLayout;
    private TextView noTournamentsText;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private List<Tournament> tournamentsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_manage_tournament);

            // Initialize Firebase
            mAuth = FirebaseAuth.getInstance();
            mDatabase = FirebaseDatabase.getInstance().getReference();

            // Check admin access
            checkAdminAccess();

            initViews();
            setupClickListeners();
            loadTournaments();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading Manage Tournament page", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void checkAdminAccess() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please sign in first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Verify admin role
        mDatabase.child("users").child(currentUser.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            User currentUserData = dataSnapshot.getValue(User.class);
                            if (currentUserData == null || !"admin".equalsIgnoreCase(currentUserData.getRole())) {
                                Toast.makeText(ManageTournamentActivity.this, "Access denied: Admin only", Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        } else {
                            Toast.makeText(ManageTournamentActivity.this, "User data not found", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Toast.makeText(ManageTournamentActivity.this, "Error verifying admin access", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
    }

    private void initViews() {
        try {
            tournamentsListLayout = findViewById(R.id.tournaments_list_layout);
            noTournamentsText = findViewById(R.id.no_tournaments_text);
            tournamentsList = new ArrayList<>();
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        try {
            // Header navigation
            findViewById(R.id.app_name_header).setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(ManageTournamentActivity.this, HomeActivity.class);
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
        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
        }
    }

    private void loadTournaments() {
        try {
            Toast.makeText(this, "Loading tournaments...", Toast.LENGTH_SHORT).show();

            mDatabase.child("tournaments").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    tournamentsList.clear();
                    tournamentsListLayout.removeAllViews();

                    if (dataSnapshot.exists()) {
                        for (DataSnapshot tournamentSnapshot : dataSnapshot.getChildren()) {
                            Tournament tournament = tournamentSnapshot.getValue(Tournament.class);
                            if (tournament != null) {
                                tournamentsList.add(tournament);
                            }
                        }

                        if (tournamentsList.isEmpty()) {
                            showNoTournaments();
                        } else {
                            displayTournaments();
                        }
                    } else {
                        showNoTournaments();
                    }
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Log.e(TAG, "Error loading tournaments", databaseError.toException());
                    Toast.makeText(ManageTournamentActivity.this,
                        "Error loading tournaments", Toast.LENGTH_SHORT).show();
                    showNoTournaments();
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error in loadTournaments", e);
            Toast.makeText(this, "Error loading tournaments", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayTournaments() {
        try {
            noTournamentsText.setVisibility(View.GONE);
            tournamentsListLayout.setVisibility(View.VISIBLE);

            for (int i = 0; i < tournamentsList.size(); i++) {
                Tournament tournament = tournamentsList.get(i);
                addTournamentCard(tournament, i + 1);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error displaying tournaments", e);
        }
    }

    private void addTournamentCard(Tournament tournament, int srNo) {
        try {
            // Inflate tournament card layout
            LayoutInflater inflater = LayoutInflater.from(this);
            View tournamentCard = inflater.inflate(R.layout.item_tournament_manage, null);

            // Find views in the card
            TextView srNoText = tournamentCard.findViewById(R.id.tournament_sr_no);
            TextView tournamentNameText = tournamentCard.findViewById(R.id.tournament_name_text);
            TextView tournamentGameText = tournamentCard.findViewById(R.id.tournament_game_text);
            TextView tournamentStatusText = tournamentCard.findViewById(R.id.tournament_status_text);
            View arrowIcon = tournamentCard.findViewById(R.id.arrow_icon);

            // Set tournament data
            srNoText.setText(String.valueOf(srNo));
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

            // Set click listener for the entire card
            tournamentCard.setOnClickListener(v -> {
                Intent intent = new Intent(ManageTournamentActivity.this, TournamentDetailActivity.class);
                intent.putExtra("tournamentId", tournament.getTournamentId());
                intent.putExtra("tournamentName", tournament.getTournamentName());
                startActivity(intent);
            });

            // Add card to layout
            tournamentsListLayout.addView(tournamentCard);

        } catch (Exception e) {
            Log.e(TAG, "Error adding tournament card", e);
        }
    }

    private void showNoTournaments() {
        tournamentsListLayout.setVisibility(View.GONE);
        noTournamentsText.setVisibility(View.VISIBLE);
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
                    startActivity(new Intent(ManageTournamentActivity.this, ProfileActivity.class));
                    return true;
                } else if (itemId == R.id.menu_my_team) {
                    startActivity(new Intent(ManageTournamentActivity.this, MyTeamActivity.class));
                    return true;
                } else if (itemId == R.id.menu_admin) {
                    startActivity(new Intent(ManageTournamentActivity.this, AdminPanelActivity.class));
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
        Intent intent = new Intent(ManageTournamentActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
