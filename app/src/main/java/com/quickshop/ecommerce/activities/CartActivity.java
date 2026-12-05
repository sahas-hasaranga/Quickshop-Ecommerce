package com.quickshop.ecommerce.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.adapters.CartAdapter;
import com.quickshop.ecommerce.utils.BottomNavHelper;
import com.quickshop.ecommerce.utils.CartManager;

import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    private CartManager cartManager;
    private CartAdapter cartAdapter;

    private ImageView btnCartBack;
    private TextView txtCartItemCountHeader;
    private TextView btnClearCart;

    private NestedScrollView cartScrollView;
    private RecyclerView recyclerCart;
    private LinearLayout layoutEmptyCart;
    private Button btnEmptyStartShopping;

    private EditText editPromoCode;
    private Button btnApplyPromo;
    private TextView txtPromoStatus;

    private TextView txtSummarySubtotal;
    private TextView txtSummaryDelivery;
    private LinearLayout rowDiscount;
    private TextView txtSummaryDiscount;
    private TextView txtSummaryTotal;

    private LinearLayout bottomCartBar;
    private TextView txtBottomBarTotal;
    private Button btnProceedCheckout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartManager = CartManager.getInstance(this);

        initViews();
        setupRecycler();
        BottomNavHelper.setup(this, BottomNavHelper.TAB_CART);
        updateUI();

        cartManager.addListener(this::updateUI);
    }

    private void initViews() {
        btnCartBack = findViewById(R.id.btnCartBack);
        txtCartItemCountHeader = findViewById(R.id.txtCartItemCountHeader);
        btnClearCart = findViewById(R.id.btnClearCart);

        cartScrollView = findViewById(R.id.cartScrollView);
        recyclerCart = findViewById(R.id.recyclerCart);
        layoutEmptyCart = findViewById(R.id.layoutEmptyCart);
        btnEmptyStartShopping = findViewById(R.id.btnEmptyStartShopping);

        editPromoCode = findViewById(R.id.editPromoCode);
        btnApplyPromo = findViewById(R.id.btnApplyPromo);
        txtPromoStatus = findViewById(R.id.txtPromoStatus);

        txtSummarySubtotal = findViewById(R.id.txtSummarySubtotal);
        txtSummaryDelivery = findViewById(R.id.txtSummaryDelivery);
        rowDiscount = findViewById(R.id.rowDiscount);
        txtSummaryDiscount = findViewById(R.id.txtSummaryDiscount);
        txtSummaryTotal = findViewById(R.id.txtSummaryTotal);

        bottomCartBar = findViewById(R.id.bottomCartBar);
        txtBottomBarTotal = findViewById(R.id.txtBottomBarTotal);
        btnProceedCheckout = findViewById(R.id.btnProceedCheckout);

        btnCartBack.setOnClickListener(v -> finish());

        btnClearCart.setOnClickListener(v -> {
            cartManager.clearCart();
            Toast.makeText(this, "Cart cleared", Toast.LENGTH_SHORT).show();
        });

        btnEmptyStartShopping.setOnClickListener(v -> finish());

        btnApplyPromo.setOnClickListener(v -> {
            String code = editPromoCode.getText().toString().trim();
            if (code.isEmpty()) {
                Toast.makeText(this, "Please enter a coupon code", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean success = cartManager.applyPromoCode(code);
            if (success) {
                txtPromoStatus.setVisibility(View.VISIBLE);
                txtPromoStatus.setText(String.format("Coupon '%s' applied successfully! 🎉", code.toUpperCase()));
                Toast.makeText(this, "Discount Applied!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Invalid coupon code. Try SAVE15 or QUICK50", Toast.LENGTH_LONG).show();
            }
        });

        btnProceedCheckout.setOnClickListener(v -> {
            if (cartManager.getCartItems().isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
            startActivity(intent);
        });
    }

    private void setupRecycler() {
        recyclerCart.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(this, cartManager.getCartItems());
        recyclerCart.setAdapter(cartAdapter);
    }

    private void updateUI() {
        BottomNavHelper.updateCartBadge(this);
        int count = cartManager.getTotalItemCount();
        txtCartItemCountHeader.setText(String.format(Locale.US, "%d Item%s", count, count == 1 ? "" : "s"));

        if (count == 0) {
            cartScrollView.setVisibility(View.GONE);
            bottomCartBar.setVisibility(View.GONE);
            btnClearCart.setVisibility(View.GONE);
            layoutEmptyCart.setVisibility(View.VISIBLE);
        } else {
            cartScrollView.setVisibility(View.VISIBLE);
            bottomCartBar.setVisibility(View.VISIBLE);
            btnClearCart.setVisibility(View.VISIBLE);
            layoutEmptyCart.setVisibility(View.GONE);

            cartAdapter.updateCartItems(cartManager.getCartItems());

            txtSummarySubtotal.setText(String.format(Locale.US, "Rs. %,.0f", cartManager.getSubtotal()));
            txtSummaryDelivery.setText(String.format(Locale.US, "Rs. %,.0f", cartManager.getDeliveryFee()));

            double discount = cartManager.getDiscount();
            if (discount > 0) {
                rowDiscount.setVisibility(View.VISIBLE);
                txtSummaryDiscount.setText(String.format(Locale.US, "- Rs. %,.0f", discount));
            } else {
                rowDiscount.setVisibility(View.GONE);
            }

            double total = cartManager.getTotalAmount();
            txtSummaryTotal.setText(String.format(Locale.US, "Rs. %,.0f", total));
            txtBottomBarTotal.setText(String.format(Locale.US, "Rs. %,.0f", total));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }
}
