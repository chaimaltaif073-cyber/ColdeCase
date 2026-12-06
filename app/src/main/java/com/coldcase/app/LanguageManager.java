package com.coldcase.app;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import java.util.Locale;

public class LanguageManager {

    private static final String PREF_NAME = "ColdCaseAuthPrefs";
    private static final String KEY_LANGUAGE = "app_language";

    public static void changeLanguage(String languageCode) {
        try {
            AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(languageCode)
            );
        } catch (Exception ignored) {
        }
    }

    public static void setLanguage(Context context, String languageCode) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply();

        changeLanguage(languageCode);
        updateResources(context, languageCode);
    }

    public static String getLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String savedLang = prefs.getString(KEY_LANGUAGE, null);

        if (savedLang != null && !savedLang.isEmpty()) {
            return savedLang;
        }

        try {
            LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
            if (!locales.isEmpty() && locales.get(0) != null) {
                return locales.get(0).getLanguage();
            }
        } catch (Exception ignored) {
        }

        return "en";
    }

    public static ContextWrapper wrap(Context context) {
        String lang = getLanguage(context);
        return new ContextWrapper(updateResources(context, lang));
    }

    private static Context updateResources(Context context, String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Resources res = context.getResources();
        Configuration config = new Configuration(res.getConfiguration());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale);
            LocaleList localeList = new LocaleList(locale);
            LocaleList.setDefault(localeList);
            config.setLocales(localeList);
            return context.createConfigurationContext(config);
        } else {
            config.locale = locale;
            res.updateConfiguration(config, res.getDisplayMetrics());
            return context;
        }
    }
}
