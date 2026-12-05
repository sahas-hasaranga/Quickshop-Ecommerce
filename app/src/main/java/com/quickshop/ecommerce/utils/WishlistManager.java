package com.quickshop.ecommerce.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

public class WishlistManager {
    private static final String PREF_NAME = "quickshop_wishlist_pref";
    private static final String KEY_WISHLIST = "wishlist_ids";

    private static WishlistManager instance;
    private final SharedPreferences prefs;
    private final Set<String> wishlistIds;
    private final Gson gson;

    private WishlistManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        wishlistIds = loadWishlist();
    }

    public static synchronized WishlistManager getInstance(Context context) {
        if (instance == null) {
            instance = new WishlistManager(context);
        }
        return instance;
    }

    private Set<String> loadWishlist() {
        String json = prefs.getString(KEY_WISHLIST, null);
        if (json == null) {
            return new HashSet<>();
        }
        Type type = new TypeToken<HashSet<String>>() {}.getType();
        return gson.fromJson(json, type);
    }

    private void saveWishlist() {
        String json = gson.toJson(wishlistIds);
        prefs.edit().putString(KEY_WISHLIST, json).apply();
    }

    public boolean isWishlisted(String productId) {
        return wishlistIds.contains(productId);
    }

    public boolean toggleWishlist(String productId) {
        if (wishlistIds.contains(productId)) {
            wishlistIds.remove(productId);
            saveWishlist();
            return false;
        } else {
            wishlistIds.add(productId);
            saveWishlist();
            return true;
        }
    }

    public Set<String> getWishlistIds() {
        return new HashSet<>(wishlistIds);
    }
}
