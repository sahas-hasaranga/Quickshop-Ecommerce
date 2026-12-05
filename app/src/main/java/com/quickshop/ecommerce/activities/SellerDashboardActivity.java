package com.quickshop.ecommerce.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.adapters.OrderAdapter;
import com.quickshop.ecommerce.models.Order;
import com.quickshop.ecommerce.utils.OrderManager;
import com.quickshop.ecommerce.utils.ProductRepository;

import java.util.List;
import java.util.Locale;

public class SellerDashboardActivity extends AppCompatActivity {

    private OrderManager orderManager;
    private ProductRepository productRepository;

    private TextView txtSellerRevenue;
    private TextView txtSellerOrderCount;
    private TextView txtSellerProductCount;
    private RecyclerView recyclerSellerOrders;
    private TextView txtNoOrdersSeller;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_dashboard);

        orderManager = OrderManager.getInstance(this);
        productRepository = ProductRepository.getInstance();

        initViews();
        loadDashboardData();
    }

    private void initViews() {
        ImageView btnSellerBack = findViewById(R.id.btnSellerBack);
        Button btnNavAddProduct = findViewById(R.id.btnNavAddProduct);
        txtSellerRevenue = findViewById(R.id.txtSellerRevenue);
        txtSellerOrderCount = findViewById(R.id.txtSellerOrderCount);
        txtSellerProductCount = findViewById(R.id.txtSellerProductCount);
        recyclerSellerOrders = findViewById(R.id.recyclerSellerOrders);
        txtNoOrdersSeller = findViewById(R.id.txtNoOrdersSeller);

        btnSellerBack.setOnClickListener(v -> finish());
        btnNavAddProduct.setOnClickListener(v -> {
            Intent intent = new Intent(SellerDashboardActivity.this, AddProductActivity.class);
            startActivity(intent);
        });
    }

    private void loadDashboardData() {
        List<Order> orders = orderManager.getOrders();
        int productCount = productRepository.getAllProducts().size();
        txtSellerProductCount.setText(String.format(Locale.US, "%d Items", productCount));

        double revenue = 0;
        for (Order o : orders) {
            revenue += o.getTotalAmount();
        }
        txtSellerRevenue.setText(String.format(Locale.US, "Rs. %,.0f", revenue));
        txtSellerOrderCount.setText(String.format(Locale.US, "%d Orders", orders.size()));

        if (orders.isEmpty()) {
            recyclerSellerOrders.setVisibility(View.GONE);
            txtNoOrdersSeller.setVisibility(View.VISIBLE);
        } else {
            recyclerSellerOrders.setVisibility(View.VISIBLE);
            txtNoOrdersSeller.setVisibility(View.GONE);

            recyclerSellerOrders.setLayoutManager(new LinearLayoutManager(this));
            OrderAdapter adapter = new OrderAdapter(this, orders, this::showUpdateStatusDialog);
            recyclerSellerOrders.setAdapter(adapter);
        }
    }

    private void showUpdateStatusDialog(Order order) {
        final String[] statuses = {"Processing", "Packed", "Out for Delivery", "Delivered", "Cancelled"};
        new AlertDialog.Builder(this)
                .setTitle("Update Status: #" + order.getOrderId())
                .setItems(statuses, (dialog, which) -> {
                    String selectedStatus = statuses[which];
                    orderManager.updateOrderStatus(order.getOrderId(), selectedStatus);
                    loadDashboardData();
                    Toast.makeText(this, "Order #" + order.getOrderId() + " marked as " + selectedStatus, Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton("View Tracking", (dialog, which) -> {
                    Intent intent = new Intent(SellerDashboardActivity.this, OrderDetailTrackingActivity.class);
                    intent.putExtra("orderId", order.getOrderId());
                    startActivity(intent);
                })
                .setNegativeButton("Close", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        orderManager.syncFromBackend();
        loadDashboardData();
    }
}
