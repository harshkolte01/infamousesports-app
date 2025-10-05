package com.infesports.infamousesports;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class NotificationHelper {
    private static final String TAG = "NotificationHelper";
    private static final String CHANNEL_ID = "team_notifications";
    private static final String CHANNEL_NAME = "Team Notifications";
    private static final String CHANNEL_DESC = "Notifications for team activities";
    private static final int MATCH_DETAILS_NOTIFICATION_ID = 3001;
    private static final int REGISTRATION_START_NOTIFICATION_ID = 3002;
    private static final int MATCH_START_NOTIFICATION_ID = 3003;

    private Context context;
    private NotificationManagerCompat notificationManager;

    public NotificationHelper(Context context) {
        this.context = context;
        this.notificationManager = NotificationManagerCompat.from(context);
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(CHANNEL_DESC);
            channel.enableLights(true);
            channel.setLightColor(context.getResources().getColor(R.color.primary, null));
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});

            NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public void showTeamJoinNotification(String playerName, String teamName, String game, String teamId) {
        try {
            if (playerName == null || teamName == null || game == null) {
                Log.w(TAG, "Notification data is incomplete");
                return;
            }

            Intent intent = new Intent(context, MyTeamActivity.class);
            intent.putExtra("teamId", teamId);
            intent.putExtra("game", game);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.logo_infamous_esports)
                    .setContentTitle("New Team Member!")
                    .setContentText(playerName + " joined your team \"" + teamName + "\" for " + game)
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText(playerName + " joined your team \"" + teamName + "\" for " + game + ". Welcome them to the squad!"))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .setColor(context.getResources().getColor(R.color.primary, null))
                    .setVibrate(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});

            int notificationId = (int) System.currentTimeMillis();
            notificationManager.notify(notificationId, builder.build());

            Log.d(TAG, "Team join notification shown for: " + playerName + " joining " + teamName);
        } catch (Exception e) {
            Log.e(TAG, "Error showing team join notification", e);
        }
    }

    public void showGeneralNotification(String title, String message) {
        try {
            if (title == null || message == null) {
                Log.w(TAG, "Notification title or message is null");
                return;
            }

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.logo_infamous_esports)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .setColor(context.getResources().getColor(R.color.primary, null));

            int notificationId = (int) System.currentTimeMillis();
            notificationManager.notify(notificationId, builder.build());

            Log.d(TAG, "General notification shown: " + title);
        } catch (Exception e) {
            Log.e(TAG, "Error showing general notification", e);
        }
    }

    public void showTournamentCreatedNotification(String tournamentName, String game, String tournamentId) {
        try {
            if (tournamentName == null || game == null) {
                Log.w(TAG, "Tournament notification data is incomplete");
                return;
            }

            Intent intent = new Intent(context, TournamentActivity.class);
            intent.putExtra("tournamentId", tournamentId);
            intent.putExtra("game", game);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.logo_infamous_esports)
                    .setContentTitle("New Tournament Created!")
                    .setContentText("New " + game + " tournament: " + tournamentName)
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText("A new " + game + " tournament \"" + tournamentName + "\" has been created. Register now and compete for amazing prizes!"))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .setColor(context.getResources().getColor(R.color.primary, null))
                    .setVibrate(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});

            int notificationId = (int) System.currentTimeMillis();
            notificationManager.notify(notificationId, builder.build());

            Log.d(TAG, "Tournament creation notification shown: " + tournamentName);
        } catch (Exception e) {
            Log.e(TAG, "Error showing tournament creation notification", e);
        }
    }

    public void showMatchDetailsNotification(String tournamentName, String tournamentId) {
        try {
            Intent intent = new Intent(context, TournamentDetailViewActivity.class);
            intent.putExtra("tournamentId", tournamentId);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.logo_infamous_esports)
                    .setContentTitle("Match Details Posted!")
                    .setContentText("Match details have been posted for " + tournamentName)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent);

            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
            notificationManager.notify(MATCH_DETAILS_NOTIFICATION_ID, builder.build());

        } catch (Exception e) {
            Log.e(TAG, "Error showing match details notification", e);
        }
    }

    public void showRegistrationStartNotification(String tournamentName, String game, String tournamentId) {
        try {
            Intent intent = new Intent(context, TournamentDetailViewActivity.class);
            intent.putExtra("tournamentId", tournamentId);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.logo_infamous_esports)
                    .setContentTitle("Registration Started!")
                    .setContentText("Registration is now open for " + tournamentName)
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText("Registration for " + game + " tournament \"" + tournamentName + "\" has started! Register now to secure your spot!"))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .setColor(context.getResources().getColor(R.color.secondary, null))
                    .setVibrate(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});

            notificationManager.notify(REGISTRATION_START_NOTIFICATION_ID, builder.build());

        } catch (Exception e) {
            Log.e(TAG, "Error showing registration start notification", e);
        }
    }

    public void showMatchStartNotification(String tournamentName, String game, String tournamentId) {
        try {
            Intent intent = new Intent(context, TournamentDetailViewActivity.class);
            intent.putExtra("tournamentId", tournamentId);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.logo_infamous_esports)
                    .setContentTitle("Match Starting Now!")
                    .setContentText("Your " + game + " tournament match is starting!")
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText("The " + game + " tournament \"" + tournamentName + "\" match is starting now! Join your match and give your best performance!"))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .setColor(context.getResources().getColor(R.color.primary, null))
                    .setVibrate(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});

            notificationManager.notify(MATCH_START_NOTIFICATION_ID, builder.build());

        } catch (Exception e) {
            Log.e(TAG, "Error showing match start notification", e);
        }
    }
}
