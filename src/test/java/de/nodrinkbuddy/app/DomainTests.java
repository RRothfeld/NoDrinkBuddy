package de.nodrinkbuddy.app;

import de.nodrinkbuddy.app.data.CsvExporter;
import de.nodrinkbuddy.app.data.CsvImporter;
import de.nodrinkbuddy.app.data.DrinkCategory;
import de.nodrinkbuddy.app.data.Models;
import de.nodrinkbuddy.app.domain.BuddyOrderHelper;
import de.nodrinkbuddy.app.domain.DiaryStatsCalculator;
import de.nodrinkbuddy.app.domain.QuickAmountHelper;
import de.nodrinkbuddy.app.domain.ReminderScheduleCalculator;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DomainTests {

    private static void assertEq(Object expected, Object actual, String msg) {
        if ((expected == null && actual != null) || (expected != null && !expected.equals(actual))) {
            throw new AssertionError(msg + " — expected: <" + expected + "> but got: <" + actual + ">");
        }
    }

    private static void assertNear(double expected, double actual, double eps, String msg) {
        if (Math.abs(expected - actual) > eps) {
            throw new AssertionError(msg + " — expected: <" + expected + "> but got: <" + actual + ">");
        }
    }

    public static void main(String[] args) {
        testPureAlcoholCalculation();
        testStreakAndMilestones();
        testDrinkingTodayResetsStreak();
        testWeeklyDeltaCalculation();
        testBuddyOrderSwap();
        testCsvExport();
        testCsvRoundTripImport();
        testReminderScheduleNextTrigger();
        testQuickAmountsCustomization();
        testMonthlyCalendarGrid();
        testMultilingualCsvImport();
        System.out.println("ALL 11 DOMAIN UNIT TESTS PASSED!");
    }

    private static void testPureAlcoholCalculation() {
        assertNear(20.0, DrinkCategory.calculatePureAlcoholGrams(500, 5.0), 0.001, "500ml beer 5%");
        assertNear(19.2, DrinkCategory.calculatePureAlcoholGrams(200, 12.0), 0.001, "200ml wine 12%");
        assertNear(16.0, DrinkCategory.calculatePureAlcoholGrams(50, 40.0), 0.001, "50ml spirits 40%");
    }

    private static void testStreakAndMilestones() {
        LocalDate today = LocalDate.of(2026, 12, 25);
        LocalDate start = LocalDate.of(2026, 12, 15);
        // Drank on Dec 21 -> Dec 22..25 = 4 dry days, Dec 15..20 = 6 dry days (longest)
        List<Models.DrinkEntry> entries = Collections.singletonList(
                new Models.DrinkEntry(1, "2026-12-21", 1_766_300_000_000L, DrinkCategory.BEER, 500, 5.0)
        );
        DiaryStatsCalculator.GamificationStats stats =
                DiaryStatsCalculator.calculate(entries, start, today, 3);

        assertEq(true, stats.isTodayAlcoholFree, "today alcohol free");
        assertEq(4, stats.currentDryStreakDays, "current streak");
        assertEq(6, stats.longestDryStreakDays, "longest streak");
        assertEq(3, stats.achievedMilestone.days, "achieved milestone");
        assertEq(7, stats.nextMilestone.days, "next milestone");
        assertEq(3, stats.daysToNextMilestone, "days to next milestone");
        assertEq(10, stats.dryDaysLast30, "dry days last 30");
        assertEq(11, stats.trackedDaysLast30, "tracked days last 30");
        assertEq(3, stats.buddyContactCount, "buddy contacts");
        assertEq(7, stats.lastSevenDays.size(), "7 day dots");
        assertEq(DiaryStatsCalculator.DayTrackingState.ALCOHOL_FREE, stats.lastSevenDays.get(6).state, "today dot");
    }

    private static void testDrinkingTodayResetsStreak() {
        LocalDate today = LocalDate.of(2026, 12, 25);
        LocalDate start = LocalDate.of(2026, 12, 20);
        List<Models.DrinkEntry> entries = Collections.singletonList(
                new Models.DrinkEntry(1, "2026-12-25", 1_766_650_000_000L, DrinkCategory.WINE, 200, 12.0)
        );
        DiaryStatsCalculator.GamificationStats stats =
                DiaryStatsCalculator.calculate(entries, start, today, 0);

        assertEq(false, stats.isTodayAlcoholFree, "today drank");
        assertEq(0, stats.currentDryStreakDays, "streak reset");
        assertEq(5, stats.longestDryStreakDays, "longest preserved");
    }

    private static void testWeeklyDeltaCalculation() {
        LocalDate today = LocalDate.of(2026, 12, 25);
        LocalDate start = LocalDate.of(2026, 12, 10);
        // Prev week (Dec 12..18): 1000ml beer = 40g; Current week (Dec 19..25): 500ml beer = 20g -> -50%
        List<Models.DrinkEntry> entries = Arrays.asList(
                new Models.DrinkEntry(1, "2026-12-14", 1_765_700_000_000L, DrinkCategory.BEER, 1000, 5.0),
                new Models.DrinkEntry(2, "2026-12-22", 1_766_400_000_000L, DrinkCategory.BEER, 500, 5.0)
        );
        DiaryStatsCalculator.GamificationStats stats =
                DiaryStatsCalculator.calculate(entries, start, today, 1);

        assertNear(20.0, stats.current7DaysAlcoholGrams, 0.01, "current 7d grams");
        assertNear(40.0, stats.previous7DaysAlcoholGrams, 0.01, "prev 7d grams");
        assertEq(-50, stats.weeklyChangePercent, "weekly delta -50%");
    }

    private static void testBuddyOrderSwap() {
        List<Models.Buddy> buddies = Arrays.asList(
                new Models.Buddy(1, "Anna", "+49111", 0),
                new Models.Buddy(2, "Max", "+49222", 1),
                new Models.Buddy(3, "Lisa", "+49333", 2)
        );
        List<Models.Buddy> moved = BuddyOrderHelper.move(buddies, 2, 1);
        assertEq("Anna", moved.get(0).name, "first unchanged");
        assertEq("Lisa", moved.get(1).name, "lisa moved up");
        assertEq("Max", moved.get(2).name, "max moved down");
        assertEq(0, moved.get(0).sortOrder, "sortOrder 0");
        assertEq(1, moved.get(1).sortOrder, "sortOrder 1");
        assertEq(2, moved.get(2).sortOrder, "sortOrder 2");
    }

    private static void testCsvExport() {
        LocalDate start = LocalDate.of(2026, 12, 23);
        LocalDate today = LocalDate.of(2026, 12, 25);
        long ts = LocalDate.of(2026, 12, 24).atTime(20, 15).toInstant(ZoneOffset.UTC).toEpochMilli();
        List<Models.DrinkEntry> entries = Collections.singletonList(
                new Models.DrinkEntry(1, "2026-12-24", ts, DrinkCategory.BEER, 500, 5.0)
        );
        String csv = CsvExporter.buildDiaryCsv(entries, start, today, ZoneOffset.UTC);
        if (!csv.startsWith("\uFEFF")) {
            throw new AssertionError("CSV should start with UTF-8 BOM");
        }
        String[] lines = csv.substring(1).trim().split("\n");
        assertEq(4, lines.length, "4 CSV rows");
        assertEq("Datum;Uhrzeit;Kategorie;Menge_ml;Alkoholgehalt_Prozent;Reinalkohol_g;Tagesstatus", lines[0], "header");
        assertEq("2026-12-23;;Alkoholfrei;0;0,0;0,0;Alkoholfrei", lines[1], "dry day 23");
        assertEq("2026-12-24;20:15;Bier;500;5,0;20,0;Konsum", lines[2], "drink day 24");
        assertEq("2026-12-25;;Alkoholfrei;0;0,0;0,0;Alkoholfrei", lines[3], "dry day 25");
    }

    private static void testCsvRoundTripImport() {
        LocalDate start = LocalDate.of(2026, 12, 20);
        LocalDate today = LocalDate.of(2026, 12, 25);
        long ts1 = LocalDate.of(2026, 12, 21).atTime(19, 30).toInstant(ZoneOffset.UTC).toEpochMilli();
        long ts2 = LocalDate.of(2026, 12, 24).atTime(21, 5).toInstant(ZoneOffset.UTC).toEpochMilli();
        List<Models.DrinkEntry> original = Arrays.asList(
                new Models.DrinkEntry(1, "2026-12-21", ts1, DrinkCategory.WINE, 200, 12.5),
                new Models.DrinkEntry(2, "2026-12-24", ts2, DrinkCategory.SPIRITS, 50, 40.0)
        );

        String csv = CsvExporter.buildDiaryCsv(original, start, today, ZoneOffset.UTC);
        CsvImporter.ParsedCsv parsed = CsvImporter.parseDiaryCsv(csv, ZoneOffset.UTC);

        assertEq(0, parsed.skippedInvalidRows, "no invalid rows");
        assertEq(start, parsed.earliestTrackedDate, "earliest dry day preserved");
        assertEq(2, parsed.entries.size(), "2 drink entries imported");
        assertEq("2026-12-21", parsed.entries.get(0).dateIso, "entry 0 date");
        assertEq(DrinkCategory.WINE, parsed.entries.get(0).category, "entry 0 category");
        assertEq(200, parsed.entries.get(0).volumeMl, "entry 0 ml");
        assertNear(12.5, parsed.entries.get(0).abvPercent, 0.01, "entry 0 abv");
        assertEq(ts1, parsed.entries.get(0).timestampMillis, "entry 0 timestamp");
        assertEq(DrinkCategory.SPIRITS, parsed.entries.get(1).category, "entry 1 category");
        assertEq(50, parsed.entries.get(1).volumeMl, "entry 1 ml");
        assertEq(ts2, parsed.entries.get(1).timestampMillis, "entry 1 timestamp");
    }

    private static void testReminderScheduleNextTrigger() {
        ZonedDateTime afternoon = ZonedDateTime.of(2026, 12, 25, 18, 30, 0, 0, ZoneOffset.UTC);
        long sameDay = ReminderScheduleCalculator.computeNextTriggerMillis(20, 0, afternoon);
        ZonedDateTime sameDayDt = Instant.ofEpochMilli(sameDay).atZone(ZoneOffset.UTC);
        assertEq(25, sameDayDt.getDayOfMonth(), "same day reminder");
        assertEq(20, sameDayDt.getHour(), "hour 20");
        assertEq(0, sameDayDt.getMinute(), "minute 00");

        ZonedDateTime lateEvening = ZonedDateTime.of(2026, 12, 25, 20, 0, 0, 0, ZoneOffset.UTC);
        long nextDay = ReminderScheduleCalculator.computeNextTriggerMillis(20, 0, lateEvening);
        ZonedDateTime nextDayDt = Instant.ofEpochMilli(nextDay).atZone(ZoneOffset.UTC);
        assertEq(26, nextDayDt.getDayOfMonth(), "next day when target already reached");
        assertEq(20, nextDayDt.getHour(), "next day hour 20");
    }

    private static void testQuickAmountsCustomization() {
        List<Integer> parsed = QuickAmountHelper.parseStoredAmounts("20, 40, 20, 330, -5, 9999");
        assertEq(Arrays.asList(20, 40, 330), parsed, "valid deduplicated amounts");
        assertEq("20,40,330", QuickAmountHelper.serializeAmounts(parsed), "serialized amounts");
        assertEq(QuickAmountHelper.DEFAULT_AMOUNTS, QuickAmountHelper.parseStoredAmounts(""), "fallback to defaults");
    }

    private static void testMonthlyCalendarGrid() {
        // Dec 2026 starts on Tuesday (index 1 in Monday-first grid) and has 31 days
        List<LocalDate> grid = QuickAmountHelper.buildMondayFirstMonthGrid(YearMonth.of(2026, 12));
        assertEq(35, grid.size(), "5 full weeks (35 cells)");
        assertEq(null, grid.get(0), "Monday before Dec 1 is empty");
        assertEq(LocalDate.of(2026, 12, 1), grid.get(1), "Tuesday is Dec 1");
        assertEq(LocalDate.of(2026, 12, 31), grid.get(31), "Thursday is Dec 31");
        assertEq(null, grid.get(34), "trailing empty cell");
    }

    private static void testMultilingualCsvImport() {
        String csv = "Date;Time;Category;Volume_ml;ABV;Pure_g;Status\n"
                + "2026-12-20;;Alcohol-free;0;0.0;0.0;Alcohol-free\n"
                + "2026-12-21;19:00;Beer;500;5.0;20.0;Logged\n"
                + "2026-12-22;;Sans alcool;0;0,0;0,0;Sans alcool\n"
                + "2026-12-23;20:30;Bière;330;5,0;13,2;Consommé\n"
                + "2026-12-24;21:00;Vin;200;12,0;19,2;Consommé\n"
                + "2026-12-25;22:00;Spiritueux;40;40,0;12,8;Consommé\n";
        CsvImporter.ParsedCsv parsed = CsvImporter.parseDiaryCsv(csv, ZoneOffset.UTC);
        assertEq(0, parsed.skippedInvalidRows, "zero skipped rows in EN/FR CSV");
        assertEq(LocalDate.of(2026, 12, 20), parsed.earliestTrackedDate, "earliest tracked dry day preserved");
        assertEq(4, parsed.entries.size(), "4 drink entries parsed across EN/FR");
        assertEq(DrinkCategory.BEER, parsed.entries.get(0).category, "Beer -> BEER");
        assertEq(DrinkCategory.BEER, parsed.entries.get(1).category, "Bière -> BEER");
        assertEq(DrinkCategory.WINE, parsed.entries.get(2).category, "Vin -> WINE");
        assertEq(DrinkCategory.SPIRITS, parsed.entries.get(3).category, "Spiritueux -> SPIRITS");
    }
}
