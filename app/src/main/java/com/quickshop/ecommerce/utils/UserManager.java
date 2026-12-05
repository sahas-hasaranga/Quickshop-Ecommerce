package com.quickshop.ecommerce.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.quickshop.ecommerce.models.User;

import java.util.HashMap;
import java.util.Map;

public class UserManager {
    private static final String PREF_NAME = "quickshop_user_pref";
    private static final String KEY_CURRENT_USER = "current_user";
    private static final String KEY_AUTH_TOKEN = "auth_token";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_DARK_MODE = "is_dark_mode";

    public interface AuthCallback {
        void onSuccess(User user);
        void onError(String message);
    }

    public interface SimpleCallback {
        void onSuccess(String message);
        void onError(String message);
    }

    private static UserManager instance;
    private final SharedPreferences prefs;
    private final Gson gson;
    private User currentUser;
    private String authToken;

    private UserManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
        loadUserSession();
    }

    public static synchronized UserManager getInstance(Context context) {
        if (instance == null) {
            instance = new UserManager(context);
        }
        return instance;
    }

    private void loadUserSession() {
        String json = prefs.getString(KEY_CURRENT_USER, null);
        if (json != null) {
            currentUser = gson.fromJson(json, User.class);
        }
        authToken = prefs.getString(KEY_AUTH_TOKEN, null);
    }

    public String getAuthToken() {
        return authToken;
    }

    public void login(String email, String password, AuthCallback callback) {
        if (email == null || email.trim().isEmpty()) {
            callback.onError("Email is required");
            return;
        }
        if (password == null || password.length() < 6) {
            callback.onError("Password must be at least 6 characters");
            return;
        }

        Map<String, String> payload = new HashMap<>();
        payload.put("email", email.trim());
        payload.put("password", password);

        ApiClient.post("/auth/login", gson.toJson(payload), null, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(int statusCode, String responseBody) {
                try {
                    JsonObject obj = JsonParser.parseString(responseBody).getAsJsonObject();
                    authToken = obj.has("token") ? obj.get("token").getAsString() : null;
                    currentUser = gson.fromJson(obj.get("user"), User.class);
                    saveUserSession(true);
                    callback.onSuccess(currentUser);
                } catch (Exception e) {
                    callback.onError("Invalid server response");
                }
            }

            @Override
            public void onFailure(int statusCode, String errorMessage) {
                if (statusCode == 401 || statusCode == 400) {
                    callback.onError(extractError(errorMessage, "Invalid email or password"));
                } else {
                    callback.onError("Cannot reach QuickShop server. Make sure backend is running.");
                }
            }
        });
    }

    public void register(String name, String email, String phone, String address, String city,
                         String password, AuthCallback callback) {
        if (name == null || name.trim().isEmpty()) {
            callback.onError("Full name is required");
            return;
        }
        if (email == null || email.trim().isEmpty()) {
            callback.onError("Email is required");
            return;
        }
        if (password == null || password.length() < 6) {
            callback.onError("Password must be at least 6 characters");
            return;
        }

        Map<String, String> payload = new HashMap<>();
        payload.put("name", name.trim());
        payload.put("email", email.trim());
        payload.put("phone", phone != null ? phone.trim() : "");
        payload.put("address", address != null ? address.trim() : "");
        payload.put("city", city != null ? city.trim() : "");
        payload.put("password", password);

        ApiClient.post("/auth/register", gson.toJson(payload), null, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(int statusCode, String responseBody) {
                try {
                    JsonObject obj = JsonParser.parseString(responseBody).getAsJsonObject();
                    authToken = obj.has("token") ? obj.get("token").getAsString() : null;
                    currentUser = gson.fromJson(obj.get("user"), User.class);
                    saveUserSession(true);
                    callback.onSuccess(currentUser);
                } catch (Exception e) {
                    callback.onError("Invalid server response");
                }
            }

            @Override
            public void onFailure(int statusCode, String errorMessage) {
                if (statusCode == 400 || statusCode == 409) {
                    callback.onError(extractError(errorMessage, "Registration failed"));
                } else {
                    callback.onError("Cannot reach QuickShop server. Make sure backend is running.");
                }
            }
        });
    }

    public void sendPasswordReset(String email, SimpleCallback callback) {
        if (email == null || email.trim().isEmpty()) {
            callback.onError("Please enter your email address first");
            return;
        }
        callback.onSuccess("Contact QuickShop support or reset password via admin portal for " + email.trim());
    }

    public void refreshCurrentUserFromCloud(AuthCallback callback) {
        if (authToken == null || authToken.isEmpty()) return;
        ApiClient.get("/users/me", authToken, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(int statusCode, String responseBody) {
                try {
                    JsonObject obj = JsonParser.parseString(responseBody).getAsJsonObject();
                    User loaded = gson.fromJson(obj.get("user"), User.class);
                    if (loaded != null) {
                        currentUser = loaded;
                        saveUserSession(true);
                        if (callback != null) callback.onSuccess(currentUser);
                    }
                } catch (Exception ignored) {}
            }

            @Override
            public void onFailure(int statusCode, String errorMessage) {}
        });
    }

    public void updateProfile(String name, String phone, String address, String city) {
        if (currentUser != null) {
            currentUser.setName(name);
            currentUser.setPhone(phone);
            currentUser.setAddress(address);
            currentUser.setCity(city);
            saveUserSession(isLoggedIn());

            if (authToken != null && !authToken.isEmpty()) {
                Map<String, String> payload = new HashMap<>();
                payload.put("name", name);
                payload.put("phone", phone);
                payload.put("address", address);
                payload.put("city", city);
                ApiClient.put("/users/me", gson.toJson(payload), authToken, null);
            }
        }
    }

    private String extractError(String rawBody, String fallback) {
        try {
            JsonObject obj = JsonParser.parseString(rawBody).getAsJsonObject();
            if (obj.has("error")) return obj.get("error").getAsString();
        } catch (Exception ignored) {}
        return fallback;
    }

    private void saveUserSession(boolean isLoggedIn) {
        prefs.edit()
                .putString(KEY_CURRENT_USER, gson.toJson(currentUser))
                .putString(KEY_AUTH_TOKEN, authToken)
                .putBoolean(KEY_IS_LOGGED_IN, isLoggedIn)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false) && currentUser != null;
    }

    public void logout() {
        currentUser = null;
        authToken = null;
        prefs.edit()
                .remove(KEY_CURRENT_USER)
                .remove(KEY_AUTH_TOKEN)
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .apply();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
        AppCompatDelegate.setDefaultNightMode(
                enabled ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    public void applyTheme() {
        setDarkMode(isDarkMode());
    }
}
