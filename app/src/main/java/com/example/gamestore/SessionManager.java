package com.example.gamestore;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private static final String PREF_NAME = "GameStoreSession";
    private static final String KEY_IS_LOGGEDIN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";
    private static final String KEY_BALANCE = "balance";

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(User user) {
        editor.putBoolean(KEY_IS_LOGGEDIN, true);
        editor.putInt(KEY_USER_ID, user.getUserId());
        editor.putString(KEY_USERNAME, user.getUsername());
        editor.putString(KEY_EMAIL, user.getEmail());
        editor.putString(KEY_ROLE, user.getRole());
        editor.putFloat(KEY_BALANCE, (float) user.getBalance());
        editor.commit();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGEDIN, false);
    }

    public User getCurrentUser() {
        if (!isLoggedIn()) {
            return null;
        }
        return new User(
                pref.getInt(KEY_USER_ID, 0),
                pref.getString(KEY_USERNAME, ""),
                pref.getString(KEY_EMAIL, ""),
                pref.getString(KEY_ROLE, ""),
                pref.getFloat(KEY_BALANCE, 0)
        );
    }

    public void updateBalance(double newBalance) {
        editor.putFloat(KEY_BALANCE, (float) newBalance);
        editor.commit();
    }

    public void logout() {
        editor.clear();
        editor.commit();
    }
}