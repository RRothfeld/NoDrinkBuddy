package de.nodrinkbuddy.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import de.nodrinkbuddy.app.data.AppPreferences;
import de.nodrinkbuddy.app.data.Models;
import de.nodrinkbuddy.app.ui.ReminderScheduler;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        AppPreferences prefs = new AppPreferences(context);
        Models.AppSettings settings = prefs.loadSettings();

        if (!settings.reminderEnabled) {
            return;
        }

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)) {
            ReminderScheduler.scheduleDailyReminder(context, settings.reminderHour, settings.reminderMinute);
        } else if (ReminderScheduler.ACTION_DAILY_REMINDER.equals(action)) {
            ReminderScheduler.showReminderNotification(context);
            // Schedule tomorrow's reminder
            ReminderScheduler.scheduleDailyReminder(context, settings.reminderHour, settings.reminderMinute);
        }
    }
}
