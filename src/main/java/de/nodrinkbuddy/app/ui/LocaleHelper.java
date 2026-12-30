package de.nodrinkbuddy.app.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;

import de.nodrinkbuddy.app.R;

import java.util.Locale;

public final class LocaleHelper {
    private static final String PREFS_NAME = "no_drink_buddy_prefs";
    private static final String KEY_APP_LANGUAGE = "app_language";

    public static final String LANG_SYSTEM = "system";
    public static final String LANG_EN = "en";
    public static final String LANG_DE = "de";
    public static final String LANG_FR = "fr";

    private LocaleHelper() {}

    public static String getSavedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String code = prefs.getString(KEY_APP_LANGUAGE, LANG_SYSTEM);
        if (LANG_EN.equals(code) || LANG_DE.equals(code) || LANG_FR.equals(code)) {
            return code;
        }
        return LANG_SYSTEM;
    }

    public static void saveLanguage(Context context, String languageCode) {
        String safe = (LANG_EN.equals(languageCode) || LANG_DE.equals(languageCode) || LANG_FR.equals(languageCode))
                ? languageCode
                : LANG_SYSTEM;
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_APP_LANGUAGE, safe)
                .commit();
    }

    public static Context wrapContext(Context base) {
        String code = getSavedLanguage(base);
        if (LANG_SYSTEM.equals(code)) {
            Locale sysLocale = Resources.getSystem().getConfiguration().getLocales().get(0);
            if (sysLocale != null) {
                Locale.setDefault(sysLocale);
            }
            return base;
        }

        Locale locale = localeForCode(code);
        Locale.setDefault(locale);

        Configuration config = new Configuration(base.getResources().getConfiguration());
        config.setLocale(locale);
        return base.createConfigurationContext(config);
    }

    public static Locale activeLocale(Context context) {
        String code = getSavedLanguage(context);
        if (!LANG_SYSTEM.equals(code)) {
            return localeForCode(code);
        }
        Locale loc = context.getResources().getConfiguration().getLocales().get(0);
        return loc != null ? loc : Locale.getDefault();
    }

    public static String displayLabel(Context context, String code) {
        if (LANG_EN.equals(code)) return context.getString(R.string.lang_en);
        if (LANG_DE.equals(code)) return context.getString(R.string.lang_de);
        if (LANG_FR.equals(code)) return context.getString(R.string.lang_fr);
        return context.getString(R.string.lang_system);
    }

    private static Locale localeForCode(String code) {
        if (LANG_DE.equals(code)) return Locale.GERMAN;
        if (LANG_FR.equals(code)) return Locale.FRENCH;
        return Locale.ENGLISH;
    }
}
