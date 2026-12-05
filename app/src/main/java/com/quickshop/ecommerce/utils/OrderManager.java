package com.quickshop.ecommerce.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.quickshop.ecommerce.models.Order;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class OrderManager {
    private static final String PREF_NAME = "quickshop_orders_pref";
    private static final String KEY_ORDERS = "past_orders";

    public interface OnOrdersUpdatedListener {
        void onOrdersUpdated();
    }

    private static OrderManager instance;
    private final Context appContext;
    private final SharedPreferences prefs;
    private final List<Order> orders;
    private final List<OnOrdersUpdatedListener> listeners = new ArrayList<>();
    private final Gson gson;
    private boolean cloudListenerAttached = false;

    private OrderManager(Context context) {
        this.appContext = context.getApplicationContext();
        this.prefs = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
        this.orders = loadOrders();
        attachFirestoreSync();
    }

    public static synchronized OrderManager getInstance(Context context) {
        if (instance == null) {
            instance = new OrderManager(context);
        }
        return instance;
    }

    private List<Order> loadOrders() {
        String json = prefs.getString(KEY_ORDERS, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<Order>>() {}.getType();
        List<Order> loaded = gson.fromJson(json, type);
        return loaded != null ? loaded : new ArrayList<>();
    }

    private void saveOrders() {
        String json = gson.toJson(orders);
        prefs.edit().putString(KEY_ORDERS, json).apply();
    }

    private void attachFirestoreSync() {
        if (cloudListenerAttached) return;
        cloudListenerAttached = true;
        syncFromBackend();
    }

    public void syncFromBackend() {
        ApiClient.get("/orders", null, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(int statusCode, String responseBody) {
                try {
                    com.google.gson.JsonObject obj = com.google.gson.JsonParser.parseString(responseBody).getAsJsonObject();
                    Type listType = new TypeToken<ArrayList<Order>>() {}.getType();
                    List<Order> apiOrders = gson.fromJson(obj.get("orders"), listType);
                    if (apiOrders != null) {
                        orders.clear();
                        orders.addAll(apiOrders);
                        saveOrders();
                        notifyListeners();
                    }
                } catch (Exception ignored) {}
            }

            @Override
            public void onFailure(int statusCode, String errorMessage) {}
        });
    }

    public void addListener(OnOrdersUpdatedListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(OnOrdersUpdatedListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (OnOrdersUpdatedListener listener : new ArrayList<>(listeners)) {
            listener.onOrdersUpdated();
        }
    }

    public void addOrder(Order order) {
        orders.add(0, order); // Most recent first
        saveOrders();
        notifyListeners();

        ApiClient.post("/orders", gson.toJson(order), null, null);
    }

    public void updateOrderStatus(String orderId, String newStatus) {
        for (Order o : orders) {
            if (o.getOrderId() != null && o.getOrderId().equalsIgnoreCase(orderId)) {
                o.setStatus(newStatus);
                break;
            }
        }
        saveOrders();
        notifyListeners();
        AppNotificationManager.getInstance(appContext).addNotification(
                "Order #" + orderId + " Updated",
                "Your order status is now: " + newStatus,
                "order",
                orderId
        );

        java.util.Map<String, String> payload = new java.util.HashMap<>();
        payload.put("status", newStatus);
        ApiClient.patch("/orders/" + orderId + "/status", gson.toJson(payload), null, null);
    }

    public List<Order> getOrders() {
        return new ArrayList<>(orders);
    }

    public Order getOrderById(String orderId) {
        for (Order o : orders) {
            if (o.getOrderId() != null && o.getOrderId().equalsIgnoreCase(orderId)) {
                return o;
            }
        }
        return null;
    }
}
