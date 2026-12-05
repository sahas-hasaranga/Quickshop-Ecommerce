package com.quickshop.ecommerce.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.adapters.OrderAdapter;
import com.quickshop.ecommerce.models.Order;
import com.quickshop.ecommerce.utils.BottomNavHelper;
import com.quickshop.ecommerce.utils.OrderManager;

import java.util.List;

public class OrdersHistoryActivity extends AppCompatActivity {

    private OrderManager orderManager;
    private RecyclerView recyclerOrders;
    private LinearLayout layoutEmptyOrders;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders_history);

        orderManager = OrderManager.getInstance(this);

        ImageView btnOrdersBack = findViewById(R.id.btnOrdersBack);
        recyclerOrders = findViewById(R.id.recyclerOrders);
        layoutEmptyOrders = findViewById(R.id.layoutEmptyOrders);
        Button btnEmptyOrdersShop = findViewById(R.id.btnEmptyOrdersShop);

        btnOrdersBack.setOnClickListener(v -> finish());
        btnEmptyOrdersShop.setOnClickListener(v -> finish());

        BottomNavHelper.setup(this, BottomNavHelper.TAB_ORDERS);
        loadOrders();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.updateCartBadge(this);
        orderManager.syncFromBackend();
        loadOrders();
    }

    private void loadOrders() {
        List<Order> orders = orderManager.getOrders();
        if (orders.isEmpty()) {
            recyclerOrders.setVisibility(View.GONE);
            layoutEmptyOrders.setVisibility(View.VISIBLE);
        } else {
            recyclerOrders.setVisibility(View.VISIBLE);
            layoutEmptyOrders.setVisibility(View.GONE);

            recyclerOrders.setLayoutManager(new LinearLayoutManager(this));
            OrderAdapter adapter = new OrderAdapter(this, orders);
            recyclerOrders.setAdapter(adapter);
        }
    }
}
