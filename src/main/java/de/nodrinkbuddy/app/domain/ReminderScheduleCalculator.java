package de.nodrinkbuddy.app.domain;

import java.time.ZonedDateTime;

public final class ReminderScheduleCalculator {
    private ReminderScheduleCalculator() {}

    /**
     * Computes the next trigger timestamp (epoch millis) for a daily reminder at hour:minute.
     * If today's target time is already now or in the past, schedules for tomorrow at hour:minute.
     */
    public static long computeNextTriggerMillis(int hour, int minute, ZonedDateTime now) {
        int safeHour = Math.max(0, Math.min(23, hour));
        int safeMin = Math.max(0, Math.min(59, minute));
        ZonedDateTime candidate = now
                .withHour(safeHour)
                .withMinute(safeMin)
                .withSecond(0)
                .withNano(0);
        if (!candidate.isAfter(now)) {
            candidate = candidate.plusDays(1);
        }
        return candidate.toInstant().toEpochMilli();
    }
}
