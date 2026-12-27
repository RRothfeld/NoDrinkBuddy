package de.nodrinkbuddy.app.data;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CsvExporter {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final Locale GERMAN = Locale.GERMANY;

    private CsvExporter() {}

    /**
     * Generates a UTF-8 (with BOM) semicolon-separated CSV compatible with German Excel/Calc.
     * Includes every logged drink entry plus explicit 'Alkoholfrei' rows for tracked dry days.
     */
    public static String buildDiaryCsv(
            List<Models.DrinkEntry> entries,
            LocalDate firstTrackingDate,
            LocalDate today,
            ZoneId zoneId
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append("Datum;Uhrzeit;Kategorie;Menge_ml;Alkoholgehalt_Prozent;Reinalkohol_g;Tagesstatus\n");

        Map<LocalDate, List<Models.DrinkEntry>> byDate = new HashMap<>();
        LocalDate earliestEntry = null;
        LocalDate latestEntry = null;

        List<Models.DrinkEntry> sorted = new ArrayList<>(entries);
        sorted.sort(Comparator.comparing((Models.DrinkEntry e) -> e.dateIso)
                .thenComparingLong(e -> e.timestampMillis));

        for (Models.DrinkEntry e : sorted) {
            try {
                LocalDate d = LocalDate.parse(e.dateIso);
                byDate.computeIfAbsent(d, k -> new ArrayList<>()).add(e);
                if (earliestEntry == null || d.isBefore(earliestEntry)) earliestEntry = d;
                if (latestEntry == null || d.isAfter(latestEntry)) latestEntry = d;
            } catch (Exception ignored) {
                // Skip malformed dates
            }
        }

        LocalDate startDate = firstTrackingDate;
        if (earliestEntry != null && earliestEntry.isBefore(startDate)) {
            startDate = earliestEntry;
        }
        if (startDate.isAfter(today)) {
            startDate = today;
        }

        LocalDate endDate = today;
        if (latestEntry != null && latestEntry.isAfter(endDate)) {
            endDate = latestEntry;
        }

        LocalDate cursor = startDate;
        while (!cursor.isAfter(endDate)) {
            List<Models.DrinkEntry> dayEntries = byDate.get(cursor);
            if (dayEntries == null || dayEntries.isEmpty()) {
                sb.append(cursor)
                        .append(";;Alkoholfrei;0;0,0;0,0;Alkoholfrei\n");
            } else {
                for (Models.DrinkEntry e : dayEntries) {
                    String timeStr = Instant.ofEpochMilli(e.timestampMillis)
                            .atZone(zoneId)
                            .toLocalTime()
                            .format(TIME_FORMATTER);
                    String abvStr = String.format(GERMAN, "%.1f", e.abvPercent);
                    String pureStr = String.format(GERMAN, "%.1f", e.getPureAlcoholGrams());
                    sb.append(cursor).append(';')
                            .append(timeStr).append(';')
                            .append(escapeCsv(e.category.getDisplayName())).append(';')
                            .append(e.volumeMl).append(';')
                            .append(abvStr).append(';')
                            .append(pureStr).append(';')
                            .append("Konsum\n");
                }
            }
            cursor = cursor.plusDays(1);
        }

        return sb.toString();
    }

    public static File writeCsvToShareCache(Context context, String csvContent, LocalDate today) throws IOException {
        File dir = new File(context.getCacheDir(), "exports");
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        File file = new File(dir, "no-drink-buddy-tagebuch-" + today + ".csv");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(csvContent.getBytes(StandardCharsets.UTF_8));
        }
        return file;
    }

    private static String escapeCsv(String value) {
        if (value.indexOf(';') >= 0 || value.indexOf('"') >= 0 || value.indexOf('\n') >= 0) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
