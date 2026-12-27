package de.nodrinkbuddy.app.ui;

import android.Manifest;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import de.nodrinkbuddy.app.MainActivity;
import de.nodrinkbuddy.app.R;
import de.nodrinkbuddy.app.ReminderReceiver;
import de.nodrinkbuddy.app.data.AppDatabaseHelper;
import de.nodrinkbuddy.app.data.Models;
import de.nodrinkbuddy.app.domain.ReminderScheduleCalculator;

import java.time.LocalDate;
import java.time.ZonedDateTime;

public final class ReminderScheduler {
    public static final String CHANNEL_ID = "ndb_daily_reminder";
    public static final String ACTION_DAILY_REMINDER = "de.nodrinkbuddy.app.ACTION_DAILY_REMINDER";
    private static final int ALARM_REQUEST_CODE = 4001;
    private static final int NOTIFICATION_ID = 4002;

    private ReminderScheduler() {}

    public static boolean hasNotificationPermission(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true;
        }
        return context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static void ensureNotificationChannel(Context context) {
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm == null) return;
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Tages-Erinnerung",
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription("Freundliche tägliche Erinnerung für dein No-Drink Buddy Tagebuch.");
        nm.createNotificationChannel(channel);
    }

    public static void scheduleDailyReminder(Context context, int hour, int minute) {
        ensureNotificationChannel(context);
        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am == null) return;

        long triggerAtMillis = ReminderScheduleCalculator.computeNextTriggerMillis(
                hour, minute, ZonedDateTime.now()
        );
        PendingIntent pi = buildAlarmPendingIntent(context);
        am.cancel(pi);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
    }

    public static void cancelDailyReminder(Context context) {
        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am == null) return;
        am.cancel(buildAlarmPendingIntent(context));
    }

    public static void showReminderNotification(Context context) {
        if (!hasNotificationPermission(context)) return;
        ensureNotificationChannel(context);

        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm == null) return;

        // Check whether today currently has any logged drinks
        Models.DrinkEntry latestToday = AppDatabaseHelper.getInstance(context)
                .getLatestDrinkForDate(LocalDate.now().toString());
        boolean isFreeSoFar = (latestToday == null);

        String title = isFreeSoFar
                ? "Heute ohne Alkohol geblieben?"
                : "Kurzer Blick ins Tagebuch";
        String body = isFreeSoFar
                ? "Tippe hier, um deinen alkoholfreien Tag anzusehen oder dein Tagebuch zu aktualisieren."
                : "Möchtest du deine Einträge für heute noch kurz prüfen oder ergänzen?";

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                NOTIFICATION_ID,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setColor(context.getColor(R.color.ndb_primary))
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .build();

        nm.notify(NOTIFICATION_ID, notification);
    }

    private static PendingIntent buildAlarmPendingIntent(Context context) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.setAction(ACTION_DAILY_REMINDER);
        return PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }
}
