package de.nodrinkbuddy.app.domain;

import de.nodrinkbuddy.app.data.DrinkCategory;
import de.nodrinkbuddy.app.data.Models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class DiaryStatsCalculator {
    private DiaryStatsCalculator() {}

    public enum DayTrackingState {
        ALCOHOL_FREE,
        DRANK,
        UNTRACKED
    }

    public static final class DayDot {
        public final LocalDate date;
        public final DayTrackingState state;
        public final boolean isToday;

        public DayDot(LocalDate date, DayTrackingState state, boolean isToday) {
            this.date = date;
            this.state = state;
            this.isToday = isToday;
        }
    }

    public static final class Milestone {
        public final int days;
        public final String title;

        public Milestone(int days, String title) {
            this.days = days;
            this.title = title;
        }
    }

    public static final class DiaryDaySummary {
        public final LocalDate date;
        public final List<Models.DrinkEntry> entries;
        public final int beerMl;
        public final int wineMl;
        public final int spiritsMl;
        public final int totalMl;
        public final double totalPureAlcoholGrams;

        public DiaryDaySummary(
                LocalDate date,
                List<Models.DrinkEntry> entries,
                int beerMl,
                int wineMl,
                int spiritsMl,
                int totalMl,
                double totalPureAlcoholGrams
        ) {
            this.date = date;
            this.entries = entries;
            this.beerMl = beerMl;
            this.wineMl = wineMl;
            this.spiritsMl = spiritsMl;
            this.totalMl = totalMl;
            this.totalPureAlcoholGrams = totalPureAlcoholGrams;
        }

        public boolean isAlcoholFree() {
            return totalMl == 0;
        }
    }

    public static final class GamificationStats {
        public final int currentDryStreakDays;
        public final int longestDryStreakDays;
        public final boolean isTodayAlcoholFree;
        public final Milestone achievedMilestone;
        public final Milestone nextMilestone;
        public final float progressToNextMilestone;
        public final int daysToNextMilestone;
        public final List<DayDot> lastSevenDays;
        public final int dryDaysLast30;
        public final int trackedDaysLast30;
        public final double current7DaysAlcoholGrams;
        public final double previous7DaysAlcoholGrams;
        public final Integer weeklyChangePercent;
        public final int buddyContactCount;

        public GamificationStats(
                int currentDryStreakDays,
                int longestDryStreakDays,
                boolean isTodayAlcoholFree,
                Milestone achievedMilestone,
                Milestone nextMilestone,
                float progressToNextMilestone,
                int daysToNextMilestone,
                List<DayDot> lastSevenDays,
                int dryDaysLast30,
                int trackedDaysLast30,
                double current7DaysAlcoholGrams,
                double previous7DaysAlcoholGrams,
                Integer weeklyChangePercent,
                int buddyContactCount
        ) {
            this.currentDryStreakDays = currentDryStreakDays;
            this.longestDryStreakDays = longestDryStreakDays;
            this.isTodayAlcoholFree = isTodayAlcoholFree;
            this.achievedMilestone = achievedMilestone;
            this.nextMilestone = nextMilestone;
            this.progressToNextMilestone = progressToNextMilestone;
            this.daysToNextMilestone = daysToNextMilestone;
            this.lastSevenDays = lastSevenDays;
            this.dryDaysLast30 = dryDaysLast30;
            this.trackedDaysLast30 = trackedDaysLast30;
            this.current7DaysAlcoholGrams = current7DaysAlcoholGrams;
            this.previous7DaysAlcoholGrams = previous7DaysAlcoholGrams;
            this.weeklyChangePercent = weeklyChangePercent;
            this.buddyContactCount = buddyContactCount;
        }
    }

    public static final List<Milestone> MILESTONES = Collections.unmodifiableList(Arrays.asList(
            new Milestone(1, "1 Tag"),
            new Milestone(3, "3 Tage"),
            new Milestone(7, "1 Woche"),
            new Milestone(14, "2 Wochen"),
            new Milestone(30, "1 Monat"),
            new Milestone(60, "2 Monate"),
            new Milestone(90, "3 Monate"),
            new Milestone(180, "6 Monate"),
            new Milestone(365, "1 Jahr")
    ));

    public static GamificationStats calculate(
            List<Models.DrinkEntry> entries,
            LocalDate firstTrackingDate,
            LocalDate today,
            int buddyContactCount
    ) {
        Map<LocalDate, List<Models.DrinkEntry>> byDate = new HashMap<>();
        LocalDate earliestEntry = null;
        for (Models.DrinkEntry e : entries) {
            try {
                LocalDate d = LocalDate.parse(e.dateIso);
                byDate.computeIfAbsent(d, k -> new ArrayList<>()).add(e);
                if (earliestEntry == null || d.isBefore(earliestEntry)) {
                    earliestEntry = d;
                }
            } catch (Exception ignored) {}
        }

        LocalDate startDate = firstTrackingDate;
        if (earliestEntry != null && earliestEntry.isBefore(startDate)) {
            startDate = earliestEntry;
        }
        if (startDate.isAfter(today)) {
            startDate = today;
        }

        boolean isTodayAlcoholFree = !hasDrinksOn(byDate, today);

        // Current dry streak ending at today
        int currentStreak = 0;
        LocalDate cursor = today;
        while (!cursor.isBefore(startDate)) {
            if (hasDrinksOn(byDate, cursor)) {
                break;
            }
            currentStreak++;
            cursor = cursor.minusDays(1);
        }

        // Longest dry streak across startDate..today
        int longestStreak = 0;
        int running = 0;
        LocalDate walk = startDate;
        while (!walk.isAfter(today)) {
            if (hasDrinksOn(byDate, walk)) {
                running = 0;
            } else {
                running++;
                if (running > longestStreak) {
                    longestStreak = running;
                }
            }
            walk = walk.plusDays(1);
        }

        // Milestones
        Milestone achieved = null;
        Milestone next = null;
        for (Milestone m : MILESTONES) {
            if (currentStreak >= m.days) {
                achieved = m;
            } else if (next == null) {
                next = m;
            }
        }

        float progress;
        int daysToNext;
        if (next == null) {
            progress = 1.0f;
            daysToNext = 0;
        } else {
            int prevTarget = (achieved != null) ? achieved.days : 0;
            int span = Math.max(1, next.days - prevTarget);
            progress = Math.max(0.0f, Math.min(1.0f, (float) (currentStreak - prevTarget) / (float) span));
            daysToNext = Math.max(0, next.days - currentStreak);
        }

        // Last 7 days dot strip
        List<DayDot> last7 = new ArrayList<>(7);
        for (long offset = 6; offset >= 0; offset--) {
            LocalDate day = today.minusDays(offset);
            DayTrackingState state;
            if (day.isBefore(startDate)) {
                state = DayTrackingState.UNTRACKED;
            } else if (hasDrinksOn(byDate, day)) {
                state = DayTrackingState.DRANK;
            } else {
                state = DayTrackingState.ALCOHOL_FREE;
            }
            last7.add(new DayDot(day, state, day.equals(today)));
        }

        // Dry days in last 30 days
        LocalDate window30Start = today.minusDays(29);
        if (startDate.isAfter(window30Start)) {
            window30Start = startDate;
        }
        int tracked30 = 0;
        int dry30 = 0;
        LocalDate d30 = window30Start;
        while (!d30.isAfter(today)) {
            tracked30++;
            if (!hasDrinksOn(byDate, d30)) {
                dry30++;
            }
            d30 = d30.plusDays(1);
        }

        // 7-day rolling alcohol comparison
        LocalDate current7Start = today.minusDays(6);
        LocalDate prev7Start = today.minusDays(13);
        LocalDate prev7End = today.minusDays(7);

        double current7Sum = 0.0;
        double prev7Sum = 0.0;
        for (Models.DrinkEntry e : entries) {
            try {
                LocalDate d = LocalDate.parse(e.dateIso);
                if (!d.isBefore(current7Start) && !d.isAfter(today)) {
                    current7Sum += e.getPureAlcoholGrams();
                } else if (!d.isBefore(prev7Start) && !d.isAfter(prev7End)) {
                    prev7Sum += e.getPureAlcoholGrams();
                }
            } catch (Exception ignored) {}
        }
        double current7Grams = DrinkCategory.roundToOneDecimal(current7Sum);
        double prev7Grams = DrinkCategory.roundToOneDecimal(prev7Sum);
        Integer weeklyChangePercent = null;
        if (prev7Grams > 0.0) {
            weeklyChangePercent = (int) Math.round(((current7Grams - prev7Grams) / prev7Grams) * 100.0);
        }

        return new GamificationStats(
                currentStreak,
                longestStreak,
                isTodayAlcoholFree,
                achieved,
                next,
                progress,
                daysToNext,
                last7,
                dry30,
                tracked30,
                current7Grams,
                prev7Grams,
                weeklyChangePercent,
                buddyContactCount
        );
    }

    public static List<DiaryDaySummary> buildDaySummaries(
            List<Models.DrinkEntry> entries,
            LocalDate firstTrackingDate,
            LocalDate today
    ) {
        Map<LocalDate, List<Models.DrinkEntry>> byDate = new HashMap<>();
        LocalDate earliestEntry = null;
        LocalDate latestEntry = null;
        for (Models.DrinkEntry e : entries) {
            try {
                LocalDate d = LocalDate.parse(e.dateIso);
                byDate.computeIfAbsent(d, k -> new ArrayList<>()).add(e);
                if (earliestEntry == null || d.isBefore(earliestEntry)) earliestEntry = d;
                if (latestEntry == null || d.isAfter(latestEntry)) latestEntry = d;
            } catch (Exception ignored) {}
        }

        LocalDate startDate = firstTrackingDate;
        if (earliestEntry != null && earliestEntry.isBefore(startDate)) startDate = earliestEntry;
        if (startDate.isAfter(today)) startDate = today;

        LocalDate endDate = today;
        if (latestEntry != null && latestEntry.isAfter(endDate)) endDate = latestEntry;

        List<DiaryDaySummary> summaries = new ArrayList<>();
        LocalDate cursor = endDate;
        while (!cursor.isBefore(startDate)) {
            List<Models.DrinkEntry> dayEntries = byDate.getOrDefault(cursor, Collections.emptyList());
            List<Models.DrinkEntry> sortedDay = new ArrayList<>(dayEntries);
            sortedDay.sort(Comparator.comparingLong((Models.DrinkEntry e) -> e.timestampMillis).reversed());

            int beerMl = 0;
            int wineMl = 0;
            int spiritsMl = 0;
            double pureSum = 0.0;
            for (Models.DrinkEntry e : sortedDay) {
                switch (e.category) {
                    case BEER:
                        beerMl += e.volumeMl;
                        break;
                    case WINE:
                        wineMl += e.volumeMl;
                        break;
                    case SPIRITS:
                        spiritsMl += e.volumeMl;
                        break;
                }
                pureSum += e.getPureAlcoholGrams();
            }
            int totalMl = beerMl + wineMl + spiritsMl;
            summaries.add(new DiaryDaySummary(
                    cursor,
                    sortedDay,
                    beerMl,
                    wineMl,
                    spiritsMl,
                    totalMl,
                    DrinkCategory.roundToOneDecimal(pureSum)
            ));
            cursor = cursor.minusDays(1);
        }
        return summaries;
    }

    private static boolean hasDrinksOn(Map<LocalDate, List<Models.DrinkEntry>> byDate, LocalDate date) {
        List<Models.DrinkEntry> day = byDate.get(date);
        if (day == null) return false;
        int sum = 0;
        for (Models.DrinkEntry e : day) {
            sum += e.volumeMl;
        }
        return sum > 0;
    }
}
