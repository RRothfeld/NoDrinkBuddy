package de.nodrinkbuddy.app.data;

import android.content.Context;
import android.content.SharedPreferences;

import de.nodrinkbuddy.app.domain.QuickAmountHelper;

import java.time.LocalDate;
import java.util.List;

public class AppPreferences {
    private static final String PREFS_NAME = "no_drink_buddy_prefs";
    private static final String KEY_FIRST_TRACKING_DATE = "first_tracking_date";
    private static final String KEY_SMS_TEMPLATE = "sms_template";
    private static final String KEY_BEER_ABV = "beer_abv";
    private static final String KEY_WINE_ABV = "wine_abv";
    private static final String KEY_SPIRITS_ABV = "spirits_abv";
    private static final String KEY_REMINDER_ENABLED = "reminder_enabled";
    private static final String KEY_REMINDER_HOUR = "reminder_hour";
    private static final String KEY_REMINDER_MINUTE = "reminder_minute";
    private static final String KEY_BEER_AMOUNTS = "beer_amounts_ml";
    private static final String KEY_WINE_AMOUNTS = "wine_amounts_ml";
    private static final String KEY_SPIRITS_AMOUNTS = "spirits_amounts_ml";

    public static final int DEFAULT_REMINDER_HOUR = 20;
    public static final int DEFAULT_REMINDER_MINUTE = 0;

    public static final String DEFAULT_SMS_TEMPLATE =
            "Hallo, ich habe gerade das Bedürfnis etwas zu trinken und bräuchte etwas Ablenkung. Hast du kurz Zeit zu telefonieren oder dich mit mir zu treffen?";

    private final SharedPreferences prefs;

    public AppPreferences(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public Models.AppSettings loadSettings() {
        return loadSettings(DEFAULT_SMS_TEMPLATE);
    }

    public Models.AppSettings loadSettings(String localizedDefaultSmsTemplate) {
        String storedDate = prefs.getString(KEY_FIRST_TRACKING_DATE, null);
        LocalDate firstDate;
        if (storedDate != null) {
            try {
                firstDate = LocalDate.parse(storedDate);
            } catch (Exception e) {
                firstDate = LocalDate.now();
            }
        } else {
            firstDate = LocalDate.now();
            prefs.edit().putString(KEY_FIRST_TRACKING_DATE, firstDate.toString()).apply();
        }

        String fallbackSms = (localizedDefaultSmsTemplate != null && !localizedDefaultSmsTemplate.trim().isEmpty())
                ? localizedDefaultSmsTemplate
                : DEFAULT_SMS_TEMPLATE;
        String sms = prefs.getString(KEY_SMS_TEMPLATE, null);
        if (sms == null || sms.trim().isEmpty() || DEFAULT_SMS_TEMPLATE.equals(sms)) {
            sms = fallbackSms;
        }

        double beer = DrinkCategory.roundToOneDecimal(
                prefs.getFloat(KEY_BEER_ABV, (float) DrinkCategory.BEER.getDefaultAbvPercent())
        );
        double wine = DrinkCategory.roundToOneDecimal(
                prefs.getFloat(KEY_WINE_ABV, (float) DrinkCategory.WINE.getDefaultAbvPercent())
        );
        double spirits = DrinkCategory.roundToOneDecimal(
                prefs.getFloat(KEY_SPIRITS_ABV, (float) DrinkCategory.SPIRITS.getDefaultAbvPercent())
        );

        boolean reminderEnabled = prefs.getBoolean(KEY_REMINDER_ENABLED, false);
        int reminderHour = prefs.getInt(KEY_REMINDER_HOUR, DEFAULT_REMINDER_HOUR);
        int reminderMinute = prefs.getInt(KEY_REMINDER_MINUTE, DEFAULT_REMINDER_MINUTE);

        List<Integer> beerAmounts = QuickAmountHelper.parseStoredAmounts(prefs.getString(KEY_BEER_AMOUNTS, null));
        List<Integer> wineAmounts = QuickAmountHelper.parseStoredAmounts(prefs.getString(KEY_WINE_AMOUNTS, null));
        List<Integer> spiritsAmounts = QuickAmountHelper.parseStoredAmounts(prefs.getString(KEY_SPIRITS_AMOUNTS, null));

        return new Models.AppSettings(
                firstDate,
                sms,
                beer,
                wine,
                spirits,
                reminderEnabled,
                reminderHour,
                reminderMinute,
                beerAmounts,
                wineAmounts,
                spiritsAmounts
        );
    }

    public void ensureFirstTrackingDateNotAfter(LocalDate date) {
        LocalDate current = loadSettings().firstTrackingDate;
        if (date.isBefore(current)) {
            prefs.edit().putString(KEY_FIRST_TRACKING_DATE, date.toString()).apply();
        }
    }

    public void updateSmsTemplate(String template) {
        if (template == null || template.trim().isEmpty()) {
            prefs.edit().remove(KEY_SMS_TEMPLATE).apply();
        } else {
            prefs.edit().putString(KEY_SMS_TEMPLATE, template.trim()).apply();
        }
    }

    public void resetSmsTemplate() {
        prefs.edit().remove(KEY_SMS_TEMPLATE).apply();
    }

    public void updateAbv(DrinkCategory category, double abvPercent) {
        double clamped = Math.max(0.1, Math.min(80.0, DrinkCategory.roundToOneDecimal(abvPercent)));
        String key;
        switch (category) {
            case BEER:
                key = KEY_BEER_ABV;
                break;
            case WINE:
                key = KEY_WINE_ABV;
                break;
            case SPIRITS:
                key = KEY_SPIRITS_ABV;
                break;
            default:
                return;
        }
        prefs.edit().putFloat(key, (float) clamped).apply();
    }

    public void updateQuickAmounts(DrinkCategory category, List<Integer> amounts) {
        String serialized = QuickAmountHelper.serializeAmounts(amounts);
        prefs.edit().putString(amountsKeyFor(category), serialized).apply();
    }

    public void resetQuickAmounts(DrinkCategory category) {
        updateQuickAmounts(category, QuickAmountHelper.DEFAULT_AMOUNTS);
    }

    private String amountsKeyFor(DrinkCategory category) {
        switch (category) {
            case BEER:
                return KEY_BEER_AMOUNTS;
            case WINE:
                return KEY_WINE_AMOUNTS;
            case SPIRITS:
                return KEY_SPIRITS_AMOUNTS;
            default:
                return KEY_BEER_AMOUNTS;
        }
    }

    public void updateReminder(boolean enabled, int hour, int minute) {
        int safeHour = Math.max(0, Math.min(23, hour));
        int safeMin = Math.max(0, Math.min(59, minute));
        prefs.edit()
                .putBoolean(KEY_REMINDER_ENABLED, enabled)
                .putInt(KEY_REMINDER_HOUR, safeHour)
                .putInt(KEY_REMINDER_MINUTE, safeMin)
                .apply();
    }
}
