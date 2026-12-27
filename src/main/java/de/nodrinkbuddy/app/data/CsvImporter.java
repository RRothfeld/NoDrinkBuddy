package de.nodrinkbuddy.app.data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class CsvImporter {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("H:mm");

    private CsvImporter() {}

    public static final class ParsedCsv {
        public final List<Models.DrinkEntry> entries;
        public final LocalDate earliestTrackedDate;
        public final int skippedInvalidRows;

        public ParsedCsv(
                List<Models.DrinkEntry> entries,
                LocalDate earliestTrackedDate,
                int skippedInvalidRows
        ) {
            this.entries = entries;
            this.earliestTrackedDate = earliestTrackedDate;
            this.skippedInvalidRows = skippedInvalidRows;
        }
    }

    /**
     * Parses CSV content in the exact format produced by CsvExporter:
     * Datum;Uhrzeit;Kategorie;Menge_ml;Alkoholgehalt_Prozent;Reinalkohol_g;Tagesstatus
     * Also tolerates UTF-8 BOM, CRLF line endings, quoted fields, and comma decimals.
     */
    public static ParsedCsv parseDiaryCsv(String rawCsv, ZoneId zoneId) {
        List<Models.DrinkEntry> entries = new ArrayList<>();
        LocalDate earliestDate = null;
        int skippedInvalid = 0;

        if (rawCsv == null || rawCsv.trim().isEmpty()) {
            return new ParsedCsv(entries, null, 0);
        }

        String cleaned = rawCsv.startsWith("\uFEFF") ? rawCsv.substring(1) : rawCsv;
        String[] lines = cleaned.split("\\r?\\n");
        char delimiter = ';';

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            // Detect header row & delimiter
            if (i == 0 && line.toLowerCase().startsWith("datum")) {
                if (!line.contains(";") && line.contains(",")) {
                    delimiter = ',';
                }
                continue;
            }

            List<String> cols = splitCsvLine(line, delimiter);
            if (cols.size() < 4) {
                skippedInvalid++;
                continue;
            }

            LocalDate date;
            try {
                date = LocalDate.parse(cols.get(0).trim());
            } catch (Exception e) {
                skippedInvalid++;
                continue;
            }

            if (earliestDate == null || date.isBefore(earliestDate)) {
                earliestDate = date;
            }

            String timeCol = cols.get(1).trim();
            String catCol = cols.get(2).trim();
            String mlCol = cols.get(3).trim();
            String abvCol = cols.size() > 4 ? cols.get(4).trim() : "";
            String statusCol = cols.size() > 6 ? cols.get(6).trim() : "";

            // Alcohol-free day row: preserves earliest tracked date without adding a drink entry
            if (catCol.equalsIgnoreCase("Alkoholfrei")
                    || statusCol.equalsIgnoreCase("Alkoholfrei")
                    || mlCol.equals("0")) {
                continue;
            }

            DrinkCategory category = parseCategory(catCol);
            if (category == null) {
                skippedInvalid++;
                continue;
            }

            int volumeMl;
            try {
                volumeMl = Integer.parseInt(mlCol);
            } catch (Exception e) {
                skippedInvalid++;
                continue;
            }
            if (volumeMl <= 0) {
                continue;
            }

            double abv = category.getDefaultAbvPercent();
            if (!abvCol.isEmpty()) {
                try {
                    double parsedAbv = Double.parseDouble(abvCol.replace(',', '.'));
                    if (parsedAbv > 0.0 && parsedAbv <= 100.0) {
                        abv = DrinkCategory.roundToOneDecimal(parsedAbv);
                    }
                } catch (Exception ignored) {
                    // Fallback to category default ABV
                }
            }

            LocalTime time = LocalTime.NOON;
            if (!timeCol.isEmpty()) {
                try {
                    time = LocalTime.parse(timeCol, TIME_FMT);
                } catch (Exception ignored) {
                    // Fallback to 12:00
                }
            }

            long tsMillis = date.atTime(time).atZone(zoneId).toInstant().toEpochMilli();
            entries.add(new Models.DrinkEntry(
                    0L,
                    date.toString(),
                    tsMillis,
                    category,
                    volumeMl,
                    abv
            ));
        }

        return new ParsedCsv(entries, earliestDate, skippedInvalid);
    }

    private static DrinkCategory parseCategory(String raw) {
        if (raw == null) return null;
        String lower = raw.trim().toLowerCase();
        switch (lower) {
            case "bier":
            case "beer":
                return DrinkCategory.BEER;
            case "wein":
            case "wine":
                return DrinkCategory.WINE;
            case "spirituosen":
            case "spirits":
                return DrinkCategory.SPIRITS;
            default:
                return null;
        }
    }

    private static List<String> splitCsvLine(String line, char delimiter) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == delimiter) {
                    result.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }
        result.add(current.toString());
        return result;
    }
}
