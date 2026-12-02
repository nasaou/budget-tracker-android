package com.example.aura.data.local;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionStorage {
    private static final String PREFS_NAME = "aura_session";
    private static final String KEY_LOGGED_IN = "is_logged_in";

    private final SharedPreferences preferences;

    public SessionStorage(Context context) {
        this.preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_LOGGED_IN, false);
    }

    public void setLoggedIn(boolean loggedIn) {
        preferences.edit().putBoolean(KEY_LOGGED_IN, loggedIn).apply();
    }
}
