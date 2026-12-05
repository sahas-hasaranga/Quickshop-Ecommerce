package com.quickshop.ecommerce.utils;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.quickshop.ecommerce.models.NotificationItem;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 100% Backend-driven Notification Manager (no hardcoded notifications).
 */
public class AppNotificationManager {

    public interface OnNotificationsUpdatedListener {
        void onNotificationsUpdated();
    }

    private static AppNotificationManager instance;
    private final Gson gson = new Gson();
    private final List<NotificationItem> notifications = new ArrayList<>();
    private final List<OnNotificationsUpdatedListener> listeners = new ArrayList<>();

    private AppNotificationManager(Context context) {
        syncFromBackend();
    }

    public static synchronized AppNotificationManager getInstance(Context context) {
        if (instance == null) {
            instance = new AppNotificationManager(context);
        }
        return instance;
    }

    public void syncFromBackend() {
        ApiClient.get("/notifications", null, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(int statusCode, String responseBody) {
                try {
                    JsonObject obj = JsonParser.parseString(responseBody).getAsJsonObject();
                    Type listType = new TypeToken<ArrayList<NotificationItem>>() {}.getType();
                    List<NotificationItem> loaded = gson.fromJson(obj.get("notifications"), listType);
                    if (loaded != null) {
                        notifications.clear();
                        notifications.addAll(loaded);
                        notifyListeners();
                    }
                } catch (Exception ignored) {}
            }

            @Override
            public void onFailure(int statusCode, String errorMessage) {}
        });
    }

    private String getCurrentTimestamp() {
        return new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(new Date());
    }

    public void addNotification(String title, String message, String type, String referenceId) {
        NotificationItem item = new NotificationItem(
                "notif_" + System.currentTimeMillis(),
                title,
                message,
                getCurrentTimestamp(),
                type,
                referenceId != null ? referenceId : "",
                false
        );
        notifications.add(0, item);
        notifyListeners();
    }

    public List<NotificationItem> getNotifications() {
        return new ArrayList<>(notifications);
    }

    public int getUnreadCount() {
        int count = 0;
        for (NotificationItem item : notifications) {
            if (!item.isRead()) count++;
        }
        return count;
    }

    public void markAsRead(String id) {
        for (NotificationItem item : notifications) {
            if (item.getId() != null && item.getId().equals(id)) {
                item.setRead(true);
                break;
            }
        }
        notifyListeners();
        ApiClient.patch("/notifications/" + id + "/read", "{}", null, null);
    }

    public void markAllAsRead() {
        for (NotificationItem item : notifications) {
            item.setRead(true);
        }
        notifyListeners();
        ApiClient.patch("/notifications/read-all", "{}", null, null);
    }

    public void addListener(OnNotificationsUpdatedListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(OnNotificationsUpdatedListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (OnNotificationsUpdatedListener listener : new ArrayList<>(listeners)) {
            listener.onNotificationsUpdated();
        }
    }
}
