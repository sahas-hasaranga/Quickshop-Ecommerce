package com.quickshop.ecommerce.utils;

import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lightweight async REST API client for the QuickShop Fastify + SQLite backend.
 * Uses 127.0.0.1:3000 over USB (via `adb reverse tcp:3000 tcp:3000`).
 * For production hosting (Render / Railway / VPS), replace BASE_URL with your HTTPS domain.
 */
public final class ApiClient {

    public static final String BASE_URL = "http://127.0.0.1:3000/api";

    private static final ExecutorService executor = Executors.newCachedThreadPool();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface ApiCallback {
        void onSuccess(int statusCode, String responseBody);
        void onFailure(int statusCode, String errorMessage);
    }

    private ApiClient() {}

    public static void get(String path, String bearerToken, ApiCallback callback) {
        request("GET", path, null, bearerToken, callback);
    }

    public static void post(String path, String jsonBody, String bearerToken, ApiCallback callback) {
        request("POST", path, jsonBody, bearerToken, callback);
    }

    public static void put(String path, String jsonBody, String bearerToken, ApiCallback callback) {
        request("PUT", path, jsonBody, bearerToken, callback);
    }

    public static void patch(String path, String jsonBody, String bearerToken, ApiCallback callback) {
        request("PATCH", path, jsonBody, bearerToken, callback);
    }

    public static void delete(String path, String bearerToken, ApiCallback callback) {
        request("DELETE", path, null, bearerToken, callback);
    }

    private static void request(String method, String path, String jsonBody, String bearerToken, ApiCallback callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(BASE_URL + path);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod(method);
                conn.setConnectTimeout(3500);
                conn.setReadTimeout(5000);
                conn.setRequestProperty("Accept", "application/json");
                if (bearerToken != null && !bearerToken.isEmpty()) {
                    conn.setRequestProperty("Authorization", "Bearer " + bearerToken);
                }

                if (jsonBody != null) {
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
                    }
                }

                int code = conn.getResponseCode();
                InputStream stream = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
                StringBuilder sb = new StringBuilder();
                if (stream != null) {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            sb.append(line);
                        }
                    }
                }
                String body = sb.toString();

                if (code >= 200 && code < 300) {
                    if (callback != null) {
                        mainHandler.post(() -> callback.onSuccess(code, body));
                    }
                } else {
                    if (callback != null) {
                        mainHandler.post(() -> callback.onFailure(code, body));
                    }
                }
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : "Network error";
                if (callback != null) {
                    mainHandler.post(() -> callback.onFailure(0, msg));
                }
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }
}
