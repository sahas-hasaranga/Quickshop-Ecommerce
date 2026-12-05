package com.quickshop.ecommerce.utils;

import android.content.Context;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Safely checks whether Firebase is configured (google-services.json present)
 * and provides FirebaseAuth / FirebaseFirestore instances without crashing
 * when running before Firebase Console setup.
 */
public final class FirebaseHelper {

    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_PRODUCTS = "products";
    public static final String COLLECTION_ORDERS = "orders";

    private FirebaseHelper() {}

    public static boolean isFirebaseReady(Context context) {
        if (context == null) return false;
        try {
            if (!FirebaseApp.getApps(context.getApplicationContext()).isEmpty()) {
                return true;
            }
            return FirebaseApp.initializeApp(context.getApplicationContext()) != null;
        } catch (Exception e) {
            return false;
        }
    }

    public static FirebaseAuth getAuth(Context context) {
        return isFirebaseReady(context) ? FirebaseAuth.getInstance() : null;
    }

    public static FirebaseFirestore getFirestore(Context context) {
        return isFirebaseReady(context) ? FirebaseFirestore.getInstance() : null;
    }
}
