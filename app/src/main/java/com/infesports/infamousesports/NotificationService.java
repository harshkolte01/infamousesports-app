package com.infesports.infamousesports;

import android.content.Context;
import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class NotificationService {
    private static final String TAG = "NotificationService";

    private Context context;
    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;
    private ChildEventListener notificationListener; // Changed to ChildEventListener

    public NotificationService(Context context) {
        this.context = context;
        this.mDatabase = FirebaseDatabase.getInstance().getReference();
        this.mAuth = FirebaseAuth.getInstance();
    }

    public void startListeningForNotifications() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Log.w(TAG, "No authenticated user found");
            return;
        }

        // Remove any previous listener
        stopListening();

        // Use ChildEventListener to listen for new notifications
        notificationListener = new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String previousChildName) {
                // This is called when a new notification is added
                Boolean isRead = dataSnapshot.child("read").getValue(Boolean.class);
                if (isRead == null || !isRead) {
                    Log.d(TAG, "New notification received: " + dataSnapshot.getKey());
                    showNotificationFromData(dataSnapshot);
                    markNotificationAsRead(dataSnapshot.getKey());
                }
            }

            @Override
            public void onChildChanged(DataSnapshot dataSnapshot, String previousChildName) {
                // Handle notification updates if needed
            }

            @Override
            public void onChildRemoved(DataSnapshot dataSnapshot) {
                // Handle notification removal if needed
            }

            @Override
            public void onChildMoved(DataSnapshot dataSnapshot, String previousChildName) {
                // Not needed for notifications
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e(TAG, "Error listening for notifications", databaseError.toException());
            }
        };

        // Listen for new notifications for the current user only
        DatabaseReference userNotificationsRef = mDatabase.child("notifications").child(currentUser.getUid());
        userNotificationsRef.addChildEventListener(notificationListener);

        Log.d(TAG, "Started listening for notifications for user: " + currentUser.getUid());
    }

    private void showNotificationFromData(DataSnapshot notificationSnapshot) {
        try {
            String type = notificationSnapshot.child("type").getValue(String.class);
            Long timestamp = notificationSnapshot.child("timestamp").getValue(Long.class);

            // Prevent showing notifications that are older than 5 seconds to avoid duplicates from old data
            if (timestamp != null && (System.currentTimeMillis() - timestamp) > 5000) {
                Log.d(TAG, "Skipping old notification: " + notificationSnapshot.getKey());
                markNotificationAsRead(notificationSnapshot.getKey());
                return;
            }

            Log.d(TAG, "Processing notification of type: " + type);

            if ("team_join".equals(type)) {
                String teamId = notificationSnapshot.child("teamId").getValue(String.class);
                String game = notificationSnapshot.child("game").getValue(String.class);
                String playerName = notificationSnapshot.child("playerName").getValue(String.class);
                String teamName = notificationSnapshot.child("teamName").getValue(String.class);

                NotificationHelper notificationHelper = new NotificationHelper(context);
                notificationHelper.showTeamJoinNotification(playerName, teamName, game, teamId);
            } else if ("tournament_created".equals(type)) {
                String tournamentId = notificationSnapshot.child("tournamentId").getValue(String.class);
                String tournamentName = notificationSnapshot.child("tournamentName").getValue(String.class);
                String game = notificationSnapshot.child("game").getValue(String.class);

                NotificationHelper notificationHelper = new NotificationHelper(context);
                notificationHelper.showTournamentCreatedNotification(tournamentName, game, tournamentId);
            } else if ("match_details".equals(type)) {
                String tournamentId = notificationSnapshot.child("tournamentId").getValue(String.class);
                String tournamentName = notificationSnapshot.child("tournamentName").getValue(String.class);

                NotificationHelper notificationHelper = new NotificationHelper(context);
                notificationHelper.showMatchDetailsNotification(tournamentName, tournamentId);
            } else if ("registration_start".equals(type)) {
                String tournamentId = notificationSnapshot.child("tournamentId").getValue(String.class);
                String tournamentName = notificationSnapshot.child("tournamentName").getValue(String.class);
                String game = notificationSnapshot.child("game").getValue(String.class);

                NotificationHelper notificationHelper = new NotificationHelper(context);
                notificationHelper.showRegistrationStartNotification(tournamentName, game, tournamentId);
            } else if ("match_start".equals(type)) {
                String tournamentId = notificationSnapshot.child("tournamentId").getValue(String.class);
                String tournamentName = notificationSnapshot.child("tournamentName").getValue(String.class);
                String game = notificationSnapshot.child("game").getValue(String.class);

                NotificationHelper notificationHelper = new NotificationHelper(context);
                notificationHelper.showMatchStartNotification(tournamentName, game, tournamentId);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error processing notification data", e);
        }
    }

    private void markNotificationAsRead(String notificationId) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || notificationId == null) return;

        try {
            mDatabase.child("notifications").child(currentUser.getUid()).child(notificationId)
                    .child("read").setValue(true)
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Notification marked as read: " + notificationId))
                    .addOnFailureListener(e -> Log.e(TAG, "Failed to mark notification as read", e));
        } catch (Exception e) {
            Log.e(TAG, "Error marking notification as read", e);
        }
    }

    public void stopListening() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || notificationListener == null) return;

        try {
            mDatabase.child("notifications").child(currentUser.getUid())
                    .removeEventListener(notificationListener);
            notificationListener = null;
            Log.d(TAG, "Stopped listening for notifications");
        } catch (Exception e) {
            Log.e(TAG, "Error stopping notification listener", e);
        }
    }

    // Method to send notification to team leader when someone joins
    public static void sendTeamJoinNotification(String teamLeaderId, String playerName, String teamName, String game, String teamId) {
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();

        // Create notification data
        String notificationId = database.child("notifications").child(teamLeaderId).push().getKey();

        if (notificationId != null) {
            NotificationData notification = new NotificationData();
            notification.setType("team_join");
            notification.setPlayerName(playerName);
            notification.setTeamName(teamName);
            notification.setGame(game);
            notification.setTeamId(teamId);
            notification.setTimestamp(System.currentTimeMillis());
            notification.setRead(false);

            database.child("notifications").child(teamLeaderId).child(notificationId)
                    .setValue(notification)
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Notification sent to team leader"))
                    .addOnFailureListener(e -> Log.e(TAG, "Failed to send notification", e));
        }
    }

    // Method to send tournament creation notification to all users
    public static void sendTournamentCreatedNotification(String tournamentId, String tournamentName, String game, String createdBy) {
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();

        // Get all users and send notification to each (INCLUDING the creator)
        database.child("users").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                    String userId = userSnapshot.getKey();

                    // Send notification to ALL users including the creator
                    if (userId != null) {
                        sendTournamentNotificationToUser(userId, tournamentId, tournamentName, game);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e(TAG, "Error loading users for tournament notification", databaseError.toException());
            }
        });
    }

    private static void sendTournamentNotificationToUser(String userId, String tournamentId, String tournamentName, String game) {
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();

        String notificationId = database.child("notifications").child(userId).push().getKey();

        if (notificationId != null) {
            NotificationData notification = new NotificationData();
            notification.setType("tournament_created");
            notification.setTournamentId(tournamentId);
            notification.setTournamentName(tournamentName);
            notification.setGame(game);
            notification.setTimestamp(System.currentTimeMillis());
            notification.setRead(false);

            database.child("notifications").child(userId).child(notificationId)
                    .setValue(notification)
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Tournament notification sent to user: " + userId))
                    .addOnFailureListener(e -> Log.e(TAG, "Failed to send tournament notification to user: " + userId, e));
        }
    }

    // Method to send match details notification to registered users
    public static void sendMatchDetailsNotification(String userId, String tournamentId, String tournamentName) {
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();

        String notificationId = database.child("notifications").child(userId).push().getKey();

        if (notificationId != null) {
            NotificationData notification = new NotificationData();
            notification.setType("match_details");
            notification.setTournamentId(tournamentId);
            notification.setTournamentName(tournamentName);
            notification.setTimestamp(System.currentTimeMillis());
            notification.setRead(false);

            database.child("notifications").child(userId).child(notificationId)
                    .setValue(notification)
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Match details notification sent to user: " + userId))
                    .addOnFailureListener(e -> Log.e(TAG, "Failed to send match details notification to user: " + userId, e));
        }
    }

    // Method to send registration start notification to all users
    public static void sendRegistrationStartNotification(String tournamentId, String tournamentName, String game) {
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();

        // Get all users and send notification to each
        database.child("users").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                    String userId = userSnapshot.getKey();
                    if (userId != null) {
                        sendRegistrationStartNotificationToUser(userId, tournamentId, tournamentName, game);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e(TAG, "Error loading users for registration start notification", databaseError.toException());
            }
        });
    }

    private static void sendRegistrationStartNotificationToUser(String userId, String tournamentId, String tournamentName, String game) {
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();

        String notificationId = database.child("notifications").child(userId).push().getKey();

        if (notificationId != null) {
            NotificationData notification = new NotificationData();
            notification.setType("registration_start");
            notification.setTournamentId(tournamentId);
            notification.setTournamentName(tournamentName);
            notification.setGame(game);
            notification.setTimestamp(System.currentTimeMillis());
            notification.setRead(false);

            database.child("notifications").child(userId).child(notificationId)
                    .setValue(notification)
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Registration start notification sent to user: " + userId))
                    .addOnFailureListener(e -> Log.e(TAG, "Failed to send registration start notification to user: " + userId, e));
        }
    }

    // Method to send match start notification to registered users and admins
    public static void sendMatchStartNotification(String tournamentId, String tournamentName, String game) {
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();

        // First send to all registered users
        database.child("tournamentregistrations").child(tournamentId).child("registrations")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        // Send to registered users
                        for (DataSnapshot registration : dataSnapshot.getChildren()) {
                            String userId = registration.child("userId").getValue(String.class);
                            if (userId != null) {
                                sendMatchStartNotificationToUser(userId, tournamentId, tournamentName, game);
                            }
                        }

                        // Also send to all admins
                        sendMatchStartNotificationToAdmins(tournamentId, tournamentName, game);
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error loading registered users for match start notification", databaseError.toException());
                    }
                });
    }

    private static void sendMatchStartNotificationToAdmins(String tournamentId, String tournamentName, String game) {
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();

        // Get all admin users
        database.child("users").orderByChild("role").equalTo("admin")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                            String adminId = userSnapshot.getKey();
                            if (adminId != null) {
                                sendMatchStartNotificationToUser(adminId, tournamentId, tournamentName, game);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error loading admins for match start notification", databaseError.toException());
                    }
                });
    }

    private static void sendMatchStartNotificationToUser(String userId, String tournamentId, String tournamentName, String game) {
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();

        String notificationId = database.child("notifications").child(userId).push().getKey();

        if (notificationId != null) {
            NotificationData notification = new NotificationData();
            notification.setType("match_start");
            notification.setTournamentId(tournamentId);
            notification.setTournamentName(tournamentName);
            notification.setGame(game);
            notification.setTimestamp(System.currentTimeMillis());
            notification.setRead(false);

            database.child("notifications").child(userId).child(notificationId)
                    .setValue(notification)
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Match start notification sent to user: " + userId))
                    .addOnFailureListener(e -> Log.e(TAG, "Failed to send match start notification to user: " + userId, e));
        }
    }

    // Helper class for notification data
    public static class NotificationData {
        private String type;
        private String playerName;
        private String teamName;
        private String game;
        private String teamId;
        private String tournamentId;
        private String tournamentName;
        private long timestamp;
        private boolean read;

        // Getters and setters
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public String getPlayerName() { return playerName; }
        public void setPlayerName(String playerName) { this.playerName = playerName; }

        public String getTeamName() { return teamName; }
        public void setTeamName(String teamName) { this.teamName = teamName; }

        public String getGame() { return game; }
        public void setGame(String game) { this.game = game; }

        public String getTeamId() { return teamId; }
        public void setTeamId(String teamId) { this.teamId = teamId; }

        public String getTournamentId() { return tournamentId; }
        public void setTournamentId(String tournamentId) { this.tournamentId = tournamentId; }

        public String getTournamentName() { return tournamentName; }
        public void setTournamentName(String tournamentName) { this.tournamentName = tournamentName; }

        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

        public boolean isRead() { return read; }
        public void setRead(boolean read) { this.read = read; }
    }
}
