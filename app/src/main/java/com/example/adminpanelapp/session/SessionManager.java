package com.example.adminpanelapp.session;

import android.content.Context;

public class SessionManager {
    private static final String PREFS = "session";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_ROLE = "role";

    public static void save(Context c, String token, String role) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_ROLE, role)
                .apply();
    }

    public static String token(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_TOKEN, null);
    }

    public static String role(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_ROLE, null);
    }

    public static void clear(Context c) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().clear().apply();
    }
}
