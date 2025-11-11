package com.example.itmba2_b33project.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class AppPreference {
    private static final String PREF_NAME = "theme_prefs";
    private static final String KEY_IS_DARK_MODE = "is_dark_mode";
    private static final String KEY_ALLOW_MUSIC = "allow_music";

    private SharedPreferences sharedPreferences;

    public AppPreference(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void setDarkMode(boolean isDarkMode) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_IS_DARK_MODE, isDarkMode);
        editor.apply();
    }

    public boolean isDarkMode() {
        return sharedPreferences.getBoolean(KEY_IS_DARK_MODE, false); // default is light mode
    }

    public void setAllowMusic(boolean allow) {
        sharedPreferences.edit().putBoolean(KEY_ALLOW_MUSIC, allow).apply();
    }

    public boolean isMusicAllowed() {
        return sharedPreferences.getBoolean(KEY_ALLOW_MUSIC, true); // default: allowed
    }
}
