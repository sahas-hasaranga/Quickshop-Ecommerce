package com.quickshop.ecommerce.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.quickshop.ecommerce.models.CartItem;
import com.quickshop.ecommerce.models.Product;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static final String PREF_NAME = "quickshop_cart_pref";
    private static final String KEY_CART_ITEMS = "cart_items";

    private static CartManager instance;
    private final SharedPreferences prefs;
    private final List<CartItem> cartItems;
    private final Gson gson;
    private final List<OnCartChangeListener> listeners = new ArrayList<>();

    private String appliedPromoCode = null;
    private double promoDiscount = 0.0;
    private static final double STANDARD_DELIVERY_FEE = 450.0;

    public interface OnCartChangeListener {
        void onCartChanged();
    }

    private CartManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        cartItems = loadCartItems();
    }

    public static synchronized CartManager getInstance(Context context) {
        if (instance == null) {
            instance = new CartManager(context);
        }
        return instance;
    }

    private List<CartItem> loadCartItems() {
        String json = prefs.getString(KEY_CART_ITEMS, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<CartItem>>() {}.getType();
        return gson.fromJson(json, type);
    }

    private void saveCartItems() {
        String json = gson.toJson(cartItems);
        prefs.edit().putString(KEY_CART_ITEMS, json).apply();
        notifyListeners();
    }

    public void addListener(OnCartChangeListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(OnCartChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (OnCartChangeListener listener : listeners) {
            if (listener != null) {
                listener.onCartChanged();
            }
        }
    }

    public void addToCart(Product product, int quantity, String size, String color) {
        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equals(product.getId()) &&
                item.getSelectedSize().equals(size) &&
                item.getSelectedColor().equals(color)) {
                item.setQuantity(item.getQuantity() + quantity);
                saveCartItems();
                return;
            }
        }
        cartItems.add(new CartItem(product, quantity, size, color));
        saveCartItems();
    }

    public void updateQuantity(int position, int newQuantity) {
        if (position >= 0 && position < cartItems.size()) {
            if (newQuantity <= 0) {
                cartItems.remove(position);
            } else {
                cartItems.get(position).setQuantity(newQuantity);
            }
            saveCartItems();
        }
    }

    public void removeItem(int position) {
        if (position >= 0 && position < cartItems.size()) {
            cartItems.remove(position);
            saveCartItems();
        }
    }

    public void clearCart() {
        cartItems.clear();
        appliedPromoCode = null;
        promoDiscount = 0.0;
        saveCartItems();
    }

    public List<CartItem> getCartItems() {
        return new ArrayList<>(cartItems);
    }

    public int getTotalItemCount() {
        int count = 0;
        for (CartItem item : cartItems) {
            count += item.getQuantity();
        }
        return count;
    }

    public double getSubtotal() {
        double subtotal = 0;
        for (CartItem item : cartItems) {
            subtotal += item.getTotalPrice();
        }
        return subtotal;
    }

    public boolean applyPromoCode(String code) {
        if (code == null) return false;
        String trimmed = code.trim().toUpperCase();
        if (trimmed.equals("SAVE15")) {
            appliedPromoCode = trimmed;
            promoDiscount = getSubtotal() * 0.15;
            notifyListeners();
            return true;
        } else if (trimmed.equals("QUICK50")) {
            appliedPromoCode = trimmed;
            promoDiscount = Math.min(getSubtotal(), 500.0);
            notifyListeners();
            return true;
        }
        return false;
    }

    public String getAppliedPromoCode() {
        return appliedPromoCode;
    }

    public double getDiscount() {
        if (appliedPromoCode == null) return 0;
        if (appliedPromoCode.equals("SAVE15")) {
            return getSubtotal() * 0.15;
        } else if (appliedPromoCode.equals("QUICK50")) {
            return Math.min(getSubtotal(), 500.0);
        }
        return 0;
    }

    public double getDeliveryFee() {
        return cartItems.isEmpty() ? 0.0 : STANDARD_DELIVERY_FEE;
    }

    public double getTotalAmount() {
        if (cartItems.isEmpty()) return 0;
        return Math.max(0, getSubtotal() - getDiscount() + getDeliveryFee());
    }
}
