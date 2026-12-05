package com.quickshop.ecommerce.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.activities.OrderDetailTrackingActivity;
import com.quickshop.ecommerce.models.CartItem;
import com.quickshop.ecommerce.models.Order;

import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    private final Context context;
    private final List<Order> orders;
    private final OnOrderClickListener customListener;

    public OrderAdapter(Context context, List<Order> orders) {
        this(context, orders, null);
    }

    public OrderAdapter(Context context, List<Order> orders, OnOrderClickListener customListener) {
        this.context = context;
        this.orders = orders;
        this.customListener = customListener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);

        holder.txtOrderId.setText(order.getOrderId());
        holder.txtOrderDate.setText(order.getOrderDate());
        holder.txtOrderStatus.setText(order.getStatus());

        if ("Delivered".equalsIgnoreCase(order.getStatus())) {
            holder.txtOrderStatus.setBackgroundResource(R.drawable.bg_chip_selected);
        } else {
            holder.txtOrderStatus.setBackgroundResource(R.drawable.bg_button_accent);
        }

        // Build item summary string
        StringBuilder summary = new StringBuilder();
        int count = order.getItems() != null ? order.getItems().size() : 0;
        summary.append(count).append(" item").append(count > 1 ? "s • " : " • ");
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            CartItem first = order.getItems().get(0);
            summary.append(first.getProduct().getName());
            if (count > 1) {
                summary.append(" + ").append(count - 1).append(" more");
            }
        }
        holder.txtOrderItemsSummary.setText(summary.toString());
        holder.txtOrderPaymentMethod.setText("Paid via " + order.getPaymentMethod());
        holder.txtOrderTotal.setText(String.format(Locale.US, "Rs. %,.0f", order.getTotalAmount()));

        holder.itemView.setOnClickListener(v -> {
            if (customListener != null) {
                customListener.onOrderClick(order);
            } else {
                android.content.Intent intent = new android.content.Intent(context, OrderDetailTrackingActivity.class);
                intent.putExtra("orderId", order.getOrderId());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView txtOrderId;
        TextView txtOrderStatus;
        TextView txtOrderDate;
        TextView txtOrderItemsSummary;
        TextView txtOrderPaymentMethod;
        TextView txtOrderTotal;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            txtOrderId = itemView.findViewById(R.id.txtOrderId);
            txtOrderStatus = itemView.findViewById(R.id.txtOrderStatus);
            txtOrderDate = itemView.findViewById(R.id.txtOrderDate);
            txtOrderItemsSummary = itemView.findViewById(R.id.txtOrderItemsSummary);
            txtOrderPaymentMethod = itemView.findViewById(R.id.txtOrderPaymentMethod);
            txtOrderTotal = itemView.findViewById(R.id.txtOrderTotal);
        }
    }
}
