package com.infesports.infamousesports;

import android.content.Context;
import android.util.Log;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.infesports.infamousesports.models.Tournament;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

public class TournamentSchedulerService {
    private static final String TAG = "TournamentScheduler";
    private static final long CHECK_INTERVAL = 60000; // Check every minute

    private Context context;
    private DatabaseReference mDatabase;
    private Timer schedulerTimer;
    private Map<String, Boolean> registrationNotificationsSent;
    private Map<String, Boolean> matchNotificationsSent;

    public TournamentSchedulerService(Context context) {
        this.context = context;
        this.mDatabase = FirebaseDatabase.getInstance().getReference();
        this.registrationNotificationsSent = new HashMap<>();
        this.matchNotificationsSent = new HashMap<>();
    }

    public void startScheduler() {
        if (schedulerTimer != null) {
            stopScheduler();
        }

        schedulerTimer = new Timer();
        schedulerTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                checkTournamentSchedules();
            }
        }, 0, CHECK_INTERVAL);

        Log.d(TAG, "Tournament scheduler started");
    }

    public void stopScheduler() {
        if (schedulerTimer != null) {
            schedulerTimer.cancel();
            schedulerTimer.purge();
            schedulerTimer = null;
            Log.d(TAG, "Tournament scheduler stopped");
        }
    }

    private void checkTournamentSchedules() {
        try {
            mDatabase.child("tournaments").addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    for (DataSnapshot tournamentSnapshot : dataSnapshot.getChildren()) {
                        Tournament tournament = tournamentSnapshot.getValue(Tournament.class);
                        if (tournament != null) {
                            checkTournamentNotifications(tournament);
                        }
                    }
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Log.e(TAG, "Error checking tournament schedules", databaseError.toException());
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error in checkTournamentSchedules", e);
        }
    }

    private void checkTournamentNotifications(Tournament tournament) {
        try {
            long currentTime = System.currentTimeMillis();
            String tournamentId = tournament.getTournamentId();

            // Parse registration start time
            long regStartTime = parseDateTime(tournament.getRegStartDate(), tournament.getRegStartTime());

            // Parse match start time
            long matchStartTime = parseDateTime(tournament.getMatchStartDate(), tournament.getMatchStartTime());

            // Check for registration start notification (exactly when registration starts)
            if (currentTime >= regStartTime && currentTime < (regStartTime + (2 * 60 * 1000))) { // 2 minutes window
                if (!registrationNotificationsSent.containsKey(tournamentId)) {
                    Log.d(TAG, "Sending registration start notification for: " + tournament.getTournamentName());
                    NotificationService.sendRegistrationStartNotification(
                        tournamentId,
                        tournament.getTournamentName(),
                        tournament.getGame()
                    );
                    registrationNotificationsSent.put(tournamentId, true);
                }
            }

            // Check for match start notification (exactly when match starts)
            if (currentTime >= matchStartTime && currentTime < (matchStartTime + (2 * 60 * 1000))) { // 2 minutes window
                if (!matchNotificationsSent.containsKey(tournamentId)) {
                    Log.d(TAG, "Sending match start notification for: " + tournament.getTournamentName());
                    Log.d(TAG, "Current time: " + new java.util.Date(currentTime));
                    Log.d(TAG, "Match start time: " + new java.util.Date(matchStartTime));

                    NotificationService.sendMatchStartNotification(
                        tournamentId,
                        tournament.getTournamentName(),
                        tournament.getGame()
                    );
                    matchNotificationsSent.put(tournamentId, true);
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "Error checking notifications for tournament: " + tournament.getTournamentName(), e);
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
                int month = Integer.parseInt(dateParts[1]) - 1; // Month is 0-based
                int year = Integer.parseInt(dateParts[2]);
                int hour = Integer.parseInt(timeParts[0]);
                int minute = Integer.parseInt(timeParts[1]);

                Calendar calendar = Calendar.getInstance();
                calendar.set(year, month, day, hour, minute, 0);
                return calendar.getTimeInMillis();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing date/time", e);
        }
        return System.currentTimeMillis();
    }

    // Method to reset notification flags (call when tournaments are updated)
    public void resetNotificationFlags(String tournamentId) {
        registrationNotificationsSent.remove(tournamentId);
        matchNotificationsSent.remove(tournamentId);
    }
}
