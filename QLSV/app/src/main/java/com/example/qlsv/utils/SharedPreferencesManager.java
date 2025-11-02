package com.example.qlsv.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.qlsv.Entity.AdminUser;

public class SharedPreferencesManager {
    private static final String PREF_NAME = "MyAppPrefs";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_NAME = "admin_name";
    private static final String KEY_AVATAR = "admin_avatar";
    private static final String KEY_ADMIN_ID = "admin_id";
    private static final String KEY_ADMIN_USERNAME = "admin_username";
    private static final String KEY_ADMIN_PASSWORD = "admin_password";
    private static final String KEY_ADMIN_EMAIL = "admin_email";

    private SharedPreferences sharedPreferences;


    public SharedPreferencesManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveToken(String token) {
        sharedPreferences.edit().putString(KEY_TOKEN, token).apply();
    }

    public String getToken() {
        return sharedPreferences.getString(KEY_TOKEN, null);
    }

    public void saveAdminInfo(AdminUser admin) {
        if (admin != null) {
            sharedPreferences.edit()
                    .putInt(KEY_ADMIN_ID, admin.getId())
                    .putString(KEY_NAME, admin.getFullName())
                    .putString(KEY_AVATAR, admin.getAvatarUrl())
                    .putString(KEY_ADMIN_USERNAME, admin.getUsername())
                    .putString(KEY_ADMIN_PASSWORD, admin.getPassword())
                    .putString(KEY_ADMIN_EMAIL, admin.getEmail())
                    .apply();
        }
    }

    public String getAdminUsername() {
        return sharedPreferences.getString(KEY_ADMIN_USERNAME, "");
    }
    public String getAdminPassword() {
        return sharedPreferences.getString(KEY_ADMIN_PASSWORD, "");
    }
    public int getAdminId() {
        return sharedPreferences.getInt(KEY_ADMIN_ID, -1);
    }
    public String getAdminName() {
        return sharedPreferences.getString(KEY_NAME, "Admin");
    }

    public String getAdminAvatar() {
        return sharedPreferences.getString(KEY_AVATAR, null);
    }
    public String getAdminEmail() {
        return sharedPreferences.getString(KEY_ADMIN_EMAIL, "");
    }
    public void clearAll() {
        sharedPreferences.edit().clear().apply();
    }
}
