package com.quickshop.ecommerce.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.quickshop.ecommerce.R;

import java.util.Locale;

public class OrderSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_success);

        String orderId = getIntent().getStringExtra("orderId");
        double totalAmount = getIntent().getDoubleExtra("totalAmount", 0.0);

        TextView txtSuccessOrderId = findViewById(R.id.txtSuccessOrderId);
        TextView txtSuccessTotal = findViewById(R.id.txtSuccessTotal);
        Button btnSuccessViewOrders = findViewById(R.id.btnSuccessViewOrders);
        Button btnSuccessHome = findViewById(R.id.btnSuccessHome);

        if (orderId != null) {
            txtSuccessOrderId.setText("#" + orderId);
        }
        txtSuccessTotal.setText(String.format(Locale.US, "Rs. %,.0f", totalAmount));

        btnSuccessViewOrders.setOnClickListener(v -> {
            Intent intent = new Intent(this, OrdersHistoryActivity.class);
            startActivity(intent);
            finish();
        });

        btnSuccessHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
