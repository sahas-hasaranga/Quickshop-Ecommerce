package com.quickshop.ecommerce.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.Order;
import com.quickshop.ecommerce.utils.OrderManager;

import java.util.Locale;

public class OrderDetailTrackingActivity extends AppCompatActivity {

    private Order order;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail_tracking);

        String orderId = getIntent().getStringExtra("orderId");
        order = OrderManager.getInstance(this).getOrderById(orderId);

        if (order == null) {
            Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
    }

    private void initViews() {
        ImageView btnTrackBack = findViewById(R.id.btnTrackBack);
        TextView txtTrackOrderId = findViewById(R.id.txtTrackOrderId);
        TextView txtTrackStatusBadge = findViewById(R.id.txtTrackStatusBadge);
        TextView txtTrackOrderDate = findViewById(R.id.txtTrackOrderDate);

        ImageView imgStep2 = findViewById(R.id.imgStep2);
        ImageView imgStep3 = findViewById(R.id.imgStep3);
        ImageView imgStep4 = findViewById(R.id.imgStep4);
        View lineStep2to3 = findViewById(R.id.lineStep2to3);
        View lineStep3to4 = findViewById(R.id.lineStep3to4);

        Button btnCallCourier = findViewById(R.id.btnCallCourier);
        TextView txtTrackCustomerName = findViewById(R.id.txtTrackCustomerName);
        TextView txtTrackAddress = findViewById(R.id.txtTrackAddress);
        TextView txtTrackPaymentSummary = findViewById(R.id.txtTrackPaymentSummary);
        TextView txtTrackTotalAmount = findViewById(R.id.txtTrackTotalAmount);

        btnTrackBack.setOnClickListener(v -> finish());

        txtTrackOrderId.setText("#" + order.getOrderId());
        txtTrackStatusBadge.setText(order.getStatus());
        txtTrackOrderDate.setText("Placed on " + order.getOrderDate());

        txtTrackCustomerName.setText(String.format("%s (%s)", order.getCustomerName(), order.getPhoneNumber()));
        txtTrackAddress.setText(String.format("%s, %s", order.getAddress(), order.getCity()));
        txtTrackPaymentSummary.setText("Payment Method: " + order.getPaymentMethod());
        txtTrackTotalAmount.setText(String.format(Locale.US, "Rs. %,.0f", order.getTotalAmount()));

        int accentColor = ContextCompat.getColor(this, R.color.accent);
        int hintColor = ContextCompat.getColor(this, R.color.text_hint);

        // Update progress indicators according to order status
        String status = order.getStatus();
        if ("Packed".equalsIgnoreCase(status)) {
            imgStep2.setColorFilter(accentColor);
            lineStep2to3.setBackgroundColor(accentColor);
        } else if ("Out for Delivery".equalsIgnoreCase(status)) {
            imgStep2.setColorFilter(accentColor);
            lineStep2to3.setBackgroundColor(accentColor);
            imgStep3.setColorFilter(accentColor);
            lineStep3to4.setBackgroundColor(accentColor);
        } else if ("Delivered".equalsIgnoreCase(status)) {
            imgStep2.setColorFilter(accentColor);
            lineStep2to3.setBackgroundColor(accentColor);
            imgStep3.setColorFilter(accentColor);
            lineStep3to4.setBackgroundColor(accentColor);
            imgStep4.setColorFilter(accentColor);
        }

        btnCallCourier.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:0779988112"));
            startActivity(callIntent);
        });
    }
}
