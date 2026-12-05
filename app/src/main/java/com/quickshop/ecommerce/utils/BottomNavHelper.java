package com.quickshop.ecommerce.utils;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.activities.CartActivity;
import com.quickshop.ecommerce.activities.MainActivity;
import com.quickshop.ecommerce.activities.OrdersHistoryActivity;
import com.quickshop.ecommerce.activities.ProfileActivity;

/**
 * Shared Bottom Navigation Bar controller so Home, Wishlist, Cart, Orders, and Profile
 * all display a consistent, interactive bottom navigation bar with live cart badge.
 */
public final class BottomNavHelper {

    public static final int TAB_HOME = 0;
    public static final int TAB_WISHLIST = 1;
    public static final int TAB_CART = 2;
    public static final int TAB_ORDERS = 3;
    public static final int TAB_PROFILE = 4;

    private BottomNavHelper() {}

    public static void setup(Activity activity, int activeTab) {
        LinearLayout tabHome = activity.findViewById(R.id.tabHome);
        LinearLayout tabWishlist = activity.findViewById(R.id.tabWishlist);
        RelativeLayout tabCart = activity.findViewById(R.id.tabCart);
        LinearLayout tabOrders = activity.findViewById(R.id.tabOrders);
        LinearLayout tabProfile = activity.findViewById(R.id.tabProfile);

        if (tabHome == null) return;

        highlightTab(activity, activeTab);
        updateCartBadge(activity);

        tabHome.setOnClickListener(v -> {
            if (activeTab == TAB_HOME) return;
            Intent intent = new Intent(activity, MainActivity.class);
            intent.putExtra("openTab", "home");
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            activity.overridePendingTransition(0, 0);
            if (!(activity instanceof MainActivity)) activity.finish();
        });

        tabWishlist.setOnClickListener(v -> {
            if (activeTab == TAB_WISHLIST) return;
            Intent intent = new Intent(activity, MainActivity.class);
            intent.putExtra("openTab", "wishlist");
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            activity.overridePendingTransition(0, 0);
            if (!(activity instanceof MainActivity)) activity.finish();
        });

        tabCart.setOnClickListener(v -> {
            if (activeTab == TAB_CART) return;
            Intent intent = new Intent(activity, CartActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            activity.startActivity(intent);
            activity.overridePendingTransition(0, 0);
            if (!(activity instanceof MainActivity)) activity.finish();
        });

        tabOrders.setOnClickListener(v -> {
            if (activeTab == TAB_ORDERS) return;
            Intent intent = new Intent(activity, OrdersHistoryActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            activity.startActivity(intent);
            activity.overridePendingTransition(0, 0);
            if (!(activity instanceof MainActivity)) activity.finish();
        });

        tabProfile.setOnClickListener(v -> {
            if (activeTab == TAB_PROFILE) return;
            Intent intent = new Intent(activity, ProfileActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            activity.startActivity(intent);
            activity.overridePendingTransition(0, 0);
            if (!(activity instanceof MainActivity)) activity.finish();
        });
    }

    public static void highlightTab(Activity activity, int activeTab) {
        int primary = ContextCompat.getColor(activity, R.color.primary);
        int secondary = ContextCompat.getColor(activity, R.color.text_secondary);

        setTabState(activity.findViewById(R.id.imgTabHome), activity.findViewById(R.id.txtTabHome), activeTab == TAB_HOME, primary, secondary);
        setTabState(activity.findViewById(R.id.imgTabWishlist), activity.findViewById(R.id.txtTabWishlist), activeTab == TAB_WISHLIST, primary, secondary);
        setTabState(activity.findViewById(R.id.imgTabCart), activity.findViewById(R.id.txtTabCart), activeTab == TAB_CART, primary, secondary);
        setTabState(activity.findViewById(R.id.imgTabOrders), activity.findViewById(R.id.txtTabOrders), activeTab == TAB_ORDERS, primary, secondary);
        setTabState(activity.findViewById(R.id.imgTabProfile), activity.findViewById(R.id.txtTabProfile), activeTab == TAB_PROFILE, primary, secondary);
    }

    private static void setTabState(ImageView icon, TextView label, boolean active, int primary, int secondary) {
        if (icon != null) icon.setColorFilter(active ? primary : secondary);
        if (label != null) {
            label.setTextColor(active ? primary : secondary);
            label.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    public static void updateCartBadge(Activity activity) {
        TextView badge = activity.findViewById(R.id.txtNavCartBadge);
        if (badge == null) return;
        int count = CartManager.getInstance(activity).getTotalItemCount();
        if (count > 0) {
            badge.setVisibility(View.VISIBLE);
            badge.setText(String.valueOf(count));
        } else {
            badge.setVisibility(View.GONE);
        }
    }
}
