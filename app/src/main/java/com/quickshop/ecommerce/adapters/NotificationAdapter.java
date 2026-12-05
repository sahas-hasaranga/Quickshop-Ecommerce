package com.quickshop.ecommerce.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.NotificationItem;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotifViewHolder> {

    public interface OnNotificationClickListener {
        void onNotificationClick(NotificationItem item);
    }

    private final Context context;
    private List<NotificationItem> items;
    private final OnNotificationClickListener listener;

    public NotificationAdapter(Context context, List<NotificationItem> items, OnNotificationClickListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    public void updateItems(List<NotificationItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotifViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new NotifViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotifViewHolder holder, int position) {
        NotificationItem item = items.get(position);
        holder.txtTitle.setText(item.getTitle());
        holder.txtMessage.setText(item.getMessage());
        holder.txtTime.setText(item.getTimestamp());
        holder.viewUnreadDot.setVisibility(item.isRead() ? View.GONE : View.VISIBLE);

        if ("order".equalsIgnoreCase(item.getType())) {
            holder.imgIcon.setImageResource(R.drawable.ic_local_shipping);
            holder.imgIcon.setColorFilter(ContextCompat.getColor(context, R.color.accent));
        } else if ("promo".equalsIgnoreCase(item.getType())) {
            holder.imgIcon.setImageResource(R.drawable.ic_shopping_bag);
            holder.imgIcon.setColorFilter(ContextCompat.getColor(context, R.color.warning));
        } else {
            holder.imgIcon.setImageResource(R.drawable.ic_notifications);
            holder.imgIcon.setColorFilter(ContextCompat.getColor(context, R.color.primary));
        }

        holder.itemView.setAlpha(item.isRead() ? 0.78f : 1.0f);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onNotificationClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class NotifViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon;
        TextView txtTitle, txtMessage, txtTime;
        View viewUnreadDot;

        NotifViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgNotifIcon);
            txtTitle = itemView.findViewById(R.id.txtNotifTitle);
            txtMessage = itemView.findViewById(R.id.txtNotifMessage);
            txtTime = itemView.findViewById(R.id.txtNotifTime);
            viewUnreadDot = itemView.findViewById(R.id.viewUnreadDot);
        }
    }
}
