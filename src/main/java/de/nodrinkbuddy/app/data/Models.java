package de.nodrinkbuddy.app.data;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public final class Models {
    private Models() {}

    public static final class DrinkEntry {
        public final long id;
        public final String dateIso;
        public final long timestampMillis;
        public final DrinkCategory category;
        public final int volumeMl;
        public final double abvPercent;

        public DrinkEntry(
                long id,
                String dateIso,
                long timestampMillis,
                DrinkCategory category,
                int volumeMl,
                double abvPercent
        ) {
            this.id = id;
            this.dateIso = dateIso;
            this.timestampMillis = timestampMillis;
            this.category = category;
            this.volumeMl = volumeMl;
            this.abvPercent = abvPercent;
        }

        public double getPureAlcoholGrams() {
            return DrinkCategory.calculatePureAlcoholGrams(volumeMl, abvPercent);
        }
    }

    public static final class Buddy {
        public final long id;
        public final String name;
        public final String phoneNumber;
        public final int sortOrder;

        public Buddy(long id, String name, String phoneNumber, int sortOrder) {
            this.id = id;
            this.name = name;
            this.phoneNumber = phoneNumber;
            this.sortOrder = sortOrder;
        }

        public Buddy withSortOrder(int newOrder) {
            return new Buddy(id, name, phoneNumber, newOrder);
        }
    }

    public static final class AppSettings {
        public final LocalDate firstTrackingDate;
        public final String smsTemplate;
        public final double beerAbv;
        public final double wineAbv;
        public final double spiritsAbv;
        public final boolean reminderEnabled;
        public final int reminderHour;
        public final int reminderMinute;
        public final List<Integer> beerAmountsMl;
        public final List<Integer> wineAmountsMl;
        public final List<Integer> spiritsAmountsMl;

        public AppSettings(
                LocalDate firstTrackingDate,
                String smsTemplate,
                double beerAbv,
                double wineAbv,
                double spiritsAbv,
                boolean reminderEnabled,
                int reminderHour,
                int reminderMinute,
                List<Integer> beerAmountsMl,
                List<Integer> wineAmountsMl,
                List<Integer> spiritsAmountsMl
        ) {
            this.firstTrackingDate = firstTrackingDate;
            this.smsTemplate = smsTemplate;
            this.beerAbv = beerAbv;
            this.wineAbv = wineAbv;
            this.spiritsAbv = spiritsAbv;
            this.reminderEnabled = reminderEnabled;
            this.reminderHour = reminderHour;
            this.reminderMinute = reminderMinute;
            this.beerAmountsMl = Collections.unmodifiableList(beerAmountsMl);
            this.wineAmountsMl = Collections.unmodifiableList(wineAmountsMl);
            this.spiritsAmountsMl = Collections.unmodifiableList(spiritsAmountsMl);
        }

        public double abvFor(DrinkCategory category) {
            switch (category) {
                case BEER:
                    return beerAbv;
                case WINE:
                    return wineAbv;
                case SPIRITS:
                    return spiritsAbv;
                default:
                    return category.getDefaultAbvPercent();
            }
        }

        public List<Integer> quickAmountsFor(DrinkCategory category) {
            switch (category) {
                case BEER:
                    return beerAmountsMl;
                case WINE:
                    return wineAmountsMl;
                case SPIRITS:
                    return spiritsAmountsMl;
                default:
                    return beerAmountsMl;
            }
        }
    }
}
