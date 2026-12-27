package de.nodrinkbuddy.app.domain;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class QuickAmountHelper {
    public static final int MIN_AMOUNT_ML = 1;
    public static final int MAX_AMOUNT_ML = 5000;
    public static final int MAX_BUTTONS_PER_CATEGORY = 8;
    public static final List<Integer> DEFAULT_AMOUNTS = Collections.unmodifiableList(
            Arrays.asList(10, 50, 200, 500)
    );

    private QuickAmountHelper() {}

    public static List<Integer> parseStoredAmounts(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return new ArrayList<>(DEFAULT_AMOUNTS);
        }
        List<Integer> out = new ArrayList<>();
        String[] parts = raw.split("[,;\\s]+");
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) continue;
            try {
                int val = Integer.parseInt(trimmed);
                if (val >= MIN_AMOUNT_ML && val <= MAX_AMOUNT_ML && !out.contains(val)) {
                    out.add(val);
                    if (out.size() >= MAX_BUTTONS_PER_CATEGORY) break;
                }
            } catch (NumberFormatException ignored) {}
        }
        if (out.isEmpty()) {
            return new ArrayList<>(DEFAULT_AMOUNTS);
        }
        return out;
    }

    public static String serializeAmounts(List<Integer> amounts) {
        List<Integer> safe = sanitize(amounts);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < safe.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(safe.get(i));
        }
        return sb.toString();
    }

    public static List<Integer> sanitize(List<Integer> amounts) {
        if (amounts == null || amounts.isEmpty()) {
            return new ArrayList<>(DEFAULT_AMOUNTS);
        }
        List<Integer> out = new ArrayList<>();
        for (Integer v : amounts) {
            if (v != null && v >= MIN_AMOUNT_ML && v <= MAX_AMOUNT_ML && !out.contains(v)) {
                out.add(v);
                if (out.size() >= MAX_BUTTONS_PER_CATEGORY) break;
            }
        }
        if (out.isEmpty()) {
            return new ArrayList<>(DEFAULT_AMOUNTS);
        }
        return out;
    }

    /**
     * Builds a Monday-first calendar grid (null for leading/trailing padding cells) for a given month.
     */
    public static List<LocalDate> buildMondayFirstMonthGrid(YearMonth month) {
        List<LocalDate> cells = new ArrayList<>();
        LocalDate firstDay = month.atDay(1);
        int leadingEmpty = firstDay.getDayOfWeek().getValue() - 1; // Monday=1 -> 0, Sunday=7 -> 6
        for (int i = 0; i < leadingEmpty; i++) {
            cells.add(null);
        }
        int daysInMonth = month.lengthOfMonth();
        for (int day = 1; day <= daysInMonth; day++) {
            cells.add(month.atDay(day));
        }
        while (cells.size() % 7 != 0) {
            cells.add(null);
        }
        return cells;
    }
}
