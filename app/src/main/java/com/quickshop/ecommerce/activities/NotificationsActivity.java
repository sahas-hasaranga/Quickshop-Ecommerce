package com.quickshop.ecommerce.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.adapters.NotificationAdapter;
import com.quickshop.ecommerce.models.NotificationItem;
import com.quickshop.ecommerce.utils.AppNotificationManager;
import com.quickshop.ecommerce.utils.CartManager;

import java.util.List;

public class NotificationsActivity extends AppCompatActivity {

    private AppNotificationManager notificationManager;
    private RecyclerView recyclerNotifications;
    private LinearLayout layoutEmptyNotifications;
    private NotificationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        notificationManager = AppNotificationManager.getInstance(this);

        ImageView btnNotifBack = findViewById(R.id.btnNotifBack);
        TextView btnMarkAllRead = findViewById(R.id.btnMarkAllRead);
        recyclerNotifications = findViewById(R.id.recyclerNotifications);
        layoutEmptyNotifications = findViewById(R.id.layoutEmptyNotifications);

        btnNotifBack.setOnClickListener(v -> finish());
        btnMarkAllRead.setOnClickListener(v -> {
            notificationManager.markAllAsRead();
            loadNotifications();
            Toast.makeText(this, "All notifications marked as read", Toast.LENGTH_SHORT).show();
        });

        recyclerNotifications.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationAdapter(this, notificationManager.getNotifications(), this::handleNotificationClick);
        recyclerNotifications.setAdapter(adapter);

        loadNotifications();
        notificationManager.addListener(this::loadNotifications);
        notificationManager.syncFromBackend();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (notificationManager != null) {
            notificationManager.removeListener(this::loadNotifications);
        }
    }

    private void handleNotificationClick(NotificationItem item) {
        notificationManager.markAsRead(item.getId());
        loadNotifications();

        if ("order".equalsIgnoreCase(item.getType()) && item.getReferenceId() != null && !item.getReferenceId().isEmpty()) {
            Intent intent = new Intent(this, OrderDetailTrackingActivity.class);
            intent.putExtra("orderId", item.getReferenceId());
            startActivity(intent);
        } else if ("promo".equalsIgnoreCase(item.getType()) && item.getReferenceId() != null && !item.getReferenceId().isEmpty()) {
            CartManager.getInstance(this).applyPromoCode(item.getReferenceId());
            Toast.makeText(this, "Coupon '" + item.getReferenceId() + "' applied to your cart!", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadNotifications() {
        List<NotificationItem> list = notificationManager.getNotifications();
        if (list.isEmpty()) {
            recyclerNotifications.setVisibility(View.GONE);
            layoutEmptyNotifications.setVisibility(View.VISIBLE);
        } else {
            recyclerNotifications.setVisibility(View.VISIBLE);
            layoutEmptyNotifications.setVisibility(View.GONE);
            adapter.updateItems(list);
        }
    }
}
