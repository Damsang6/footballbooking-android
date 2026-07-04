package com.example.footballbooking.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.footballbooking.models.User;
import com.google.gson.Gson;

public class SharedPrefManager {

    private static final String TAG = "SharedPrefManager";

    private static final String SHARED_PREF_NAME = "football_booking_pref";

    private static final String KEY_USER = "key_user";
    private static final String KEY_TOKEN = "key_token";
    private static final String KEY_IS_LOGGED_IN = "key_is_logged_in";

    private static SharedPrefManager instance;

    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;


    // ==================================================
    // CONSTRUCTOR
    // ==================================================
    private SharedPrefManager(Context context) {

        sharedPreferences =
                context.getSharedPreferences(
                        SHARED_PREF_NAME,
                        Context.MODE_PRIVATE
                );

        editor = sharedPreferences.edit();
    }


    // ==================================================
    // SINGLETON
    // ==================================================
    public static synchronized SharedPrefManager getInstance(Context context) {

        if (instance == null) {

            instance =
                    new SharedPrefManager(
                            context.getApplicationContext()
                    );
        }

        return instance;
    }


    // ==================================================
    // USER
    // ==================================================
    public void saveUser(User user) {

        if (user == null) return;

        Gson gson = new Gson();

        String json = gson.toJson(user);

        Log.d(TAG, "Save User: " + json);

        editor.putString(KEY_USER, json);
        editor.apply();
    }


    public User getUser() {

        String json = sharedPreferences.getString(KEY_USER, null);

        if (json == null) return null;

        try {

            return new Gson().fromJson(json, User.class);

        } catch (Exception e) {

            Log.e(TAG, "Parse user error", e);
            return null;
        }
    }


    // ==================================================
    // TOKEN
    // ==================================================
    public void saveToken(String token) {

        if (token == null || token.trim().isEmpty()) {

            Log.e(TAG, "Save token FAILED (null)");

            return;
        }

        Log.d(TAG, "Save Token: " + token);

        editor.putString(KEY_TOKEN, token);

        // ❗ QUAN TRỌNG
        editor.commit(); // đảm bảo lưu ngay
    }


    public String getToken() {

        String token =
                sharedPreferences.getString(KEY_TOKEN, null);

        Log.d(TAG, "Get Token: " + token);

        if (token == null || token.trim().isEmpty()) {

            return null;
        }

        return token;
    }


    // ==================================================
    // LOGIN STATE
    // ==================================================
    public void setLoggedIn(boolean value) {

        editor.putBoolean(KEY_IS_LOGGED_IN, value);
        editor.apply();
    }


    public boolean isLoggedIn() {

        return sharedPreferences.getBoolean(
                KEY_IS_LOGGED_IN,
                false
        );
    }


    // ==================================================
    // ROLE
    // ==================================================
    public boolean isAdmin() {

        User user = getUser();

        return user != null
                && "admin".equalsIgnoreCase(user.getRole());
    }


    // ==================================================
    // BALANCE
    // ==================================================
    public void updateBalance(double balance) {

        User user = getUser();

        if (user != null) {

            user.setBalance(balance);

            saveUser(user);
        }
    }


    public double getUserBalance() {

        User user = getUser();

        return user != null
                ? user.getBalance()
                : 0.0;
    }


    // ==================================================
    // CLEAR
    // ==================================================
    public void clear() {

        Log.d(TAG, "Clear all data");

        editor.clear();
        editor.commit();

        instance = null; // ❗ reset singleton
    }
}
