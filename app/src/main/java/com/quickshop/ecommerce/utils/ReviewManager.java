package com.quickshop.ecommerce.utils;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.quickshop.ecommerce.models.Review;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 100% Backend-driven Review Manager (no hardcoded reviews).
 */
public class ReviewManager {

    public interface OnReviewsLoadedListener {
        void onReviewsLoaded(List<Review> reviews);
    }

    private static ReviewManager instance;
    private final Gson gson = new Gson();
    private final Map<String, List<Review>> cache = new HashMap<>();

    private ReviewManager(Context context) {}

    public static synchronized ReviewManager getInstance(Context context) {
        if (instance == null) {
            instance = new ReviewManager(context);
        }
        return instance;
    }

    public List<Review> getReviewsForProduct(String productId) {
        List<Review> list = cache.get(productId);
        return list != null ? new ArrayList<>(list) : new ArrayList<>();
    }

    public void fetchReviewsFromBackend(String productId, OnReviewsLoadedListener listener) {
        ApiClient.get("/products/" + productId + "/reviews", null, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(int statusCode, String responseBody) {
                try {
                    JsonObject obj = JsonParser.parseString(responseBody).getAsJsonObject();
                    Type listType = new TypeToken<ArrayList<Review>>() {}.getType();
                    List<Review> reviews = gson.fromJson(obj.get("reviews"), listType);
                    if (reviews != null) {
                        cache.put(productId, reviews);
                        if (listener != null) listener.onReviewsLoaded(new ArrayList<>(reviews));
                    }
                } catch (Exception ignored) {}
            }

            @Override
            public void onFailure(int statusCode, String errorMessage) {}
        });
    }

    public void addReview(String productId, String userName, float rating, String comment) {
        List<Review> list = cache.computeIfAbsent(productId, k -> new ArrayList<>());
        String date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        String id = "rev_" + System.currentTimeMillis();
        list.add(0, new Review(id, productId, userName, rating, comment, date));

        Map<String, Object> payload = new HashMap<>();
        payload.put("userName", userName);
        payload.put("rating", rating);
        payload.put("comment", comment);
        ApiClient.post("/products/" + productId + "/reviews", gson.toJson(payload), null, null);
    }
}
