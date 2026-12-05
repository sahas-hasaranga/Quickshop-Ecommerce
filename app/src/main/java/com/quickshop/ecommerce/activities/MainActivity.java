package com.quickshop.ecommerce.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.adapters.CategoryAdapter;
import com.quickshop.ecommerce.adapters.ProductAdapter;
import com.quickshop.ecommerce.models.Category;
import com.quickshop.ecommerce.models.Product;
import com.quickshop.ecommerce.utils.AppNotificationManager;
import com.quickshop.ecommerce.utils.CartManager;
import com.quickshop.ecommerce.utils.ProductRepository;
import com.quickshop.ecommerce.utils.WishlistManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private ProductRepository productRepository;
    private CartManager cartManager;
    private WishlistManager wishlistManager;

    private RecyclerView recyclerCategories;
    private RecyclerView recyclerProducts;
    private CategoryAdapter categoryAdapter;
    private ProductAdapter productAdapter;

    private EditText editSearch;
    private ImageView btnClearSearch;
    private TextView txtProductsHeader;
    private TextView txtProductsCount;
    private LinearLayout layoutEmptyState;
    private RelativeLayout promoBanner;

    private TextView txtHeaderNotifBadge;
    private TextView txtNavCartBadge;
    private RelativeLayout btnHeaderNotifications;
    private AppNotificationManager notificationManager;

    // Bottom nav tabs
    private LinearLayout tabHome;
    private LinearLayout tabWishlist;
    private RelativeLayout tabCart;
    private LinearLayout tabOrders;
    private LinearLayout tabProfile;
    private ImageView imgTabHome, imgTabWishlist, imgTabCart, imgTabOrders, imgTabProfile;
    private TextView txtTabHome, txtTabWishlist, txtTabCart, txtTabOrders, txtTabProfile;

    private boolean isShowingWishlistOnly = false;
    private String currentCategory = "all";

    private final ProductRepository.OnProductsUpdatedListener productsUpdatedListener = this::applyFilters;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        com.quickshop.ecommerce.utils.UserManager.getInstance(this).applyTheme();
        setContentView(R.layout.activity_main);

        productRepository = ProductRepository.getInstance();
        productRepository.init(this);
        cartManager = CartManager.getInstance(this);
        wishlistManager = WishlistManager.getInstance(this);
        notificationManager = AppNotificationManager.getInstance(this);

        initViews();
        setupCategoriesRecycler();
        setupProductsRecycler();
        setupSearch();
        setupBottomNavigation();
        setupCartBadges();

        productRepository.addListener(productsUpdatedListener);
        notificationManager.addListener(this::updateBadgeUI);

        // Banner Click
        promoBanner.setOnClickListener(v -> {
            Toast.makeText(this, "Coupon 'SAVE15' applied in cart for 15% discount!", Toast.LENGTH_LONG).show();
            cartManager.applyPromoCode("SAVE15");
        });
    }

    private void initViews() {
        recyclerCategories = findViewById(R.id.recyclerCategories);
        recyclerProducts = findViewById(R.id.recyclerProducts);
        editSearch = findViewById(R.id.editSearch);
        btnClearSearch = findViewById(R.id.btnClearSearch);
        txtProductsHeader = findViewById(R.id.txtProductsHeader);
        txtProductsCount = findViewById(R.id.txtProductsCount);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        promoBanner = findViewById(R.id.promoBanner);

        txtHeaderNotifBadge = findViewById(R.id.txtHeaderNotifBadge);
        txtNavCartBadge = findViewById(R.id.txtNavCartBadge);
        btnHeaderNotifications = findViewById(R.id.btnHeaderNotifications);

        tabHome = findViewById(R.id.tabHome);
        tabWishlist = findViewById(R.id.tabWishlist);
        tabCart = findViewById(R.id.tabCart);
        tabOrders = findViewById(R.id.tabOrders);

        imgTabHome = findViewById(R.id.imgTabHome);
        imgTabWishlist = findViewById(R.id.imgTabWishlist);
        imgTabCart = findViewById(R.id.imgTabCart);
        imgTabOrders = findViewById(R.id.imgTabOrders);

        txtTabHome = findViewById(R.id.txtTabHome);
        txtTabWishlist = findViewById(R.id.txtTabWishlist);
        txtTabCart = findViewById(R.id.txtTabCart);
        txtTabOrders = findViewById(R.id.txtTabOrders);

        tabProfile = findViewById(R.id.tabProfile);
        imgTabProfile = findViewById(R.id.imgTabProfile);
        txtTabProfile = findViewById(R.id.txtTabProfile);

        btnHeaderNotifications.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, NotificationsActivity.class));
        });
    }

    private void setupCategoriesRecycler() {
        recyclerCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        categoryAdapter = new CategoryAdapter(this, productRepository.getCategories(), category -> {
            currentCategory = category.getId();
            isShowingWishlistOnly = false;
            applyFilters();
        });
        recyclerCategories.setAdapter(categoryAdapter);
    }

    private void setupProductsRecycler() {
        recyclerProducts.setLayoutManager(new GridLayoutManager(this, 2));
        productAdapter = new ProductAdapter(this, productRepository.getAllProducts(), product -> {
            Intent intent = new Intent(MainActivity.this, ProductDetailActivity.class);
            intent.putExtra("productId", product.getId());
            startActivity(intent);
        });
        recyclerProducts.setAdapter(productAdapter);
        updateProductCount(productRepository.getAllProducts().size());
    }

    private void setupSearch() {
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                btnClearSearch.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnClearSearch.setOnClickListener(v -> editSearch.setText(""));
    }

    private void applyFilters() {
        String query = editSearch.getText().toString().trim();
        List<Product> baseList;

        if (isShowingWishlistOnly) {
            Set<String> wishlistIds = wishlistManager.getWishlistIds();
            baseList = new ArrayList<>();
            for (Product p : productRepository.getAllProducts()) {
                if (wishlistIds.contains(p.getId())) {
                    baseList.add(p);
                }
            }
            txtProductsHeader.setText("My Wishlist Items");
        } else if (!currentCategory.equalsIgnoreCase("all")) {
            baseList = productRepository.getProductsByCategory(currentCategory);
            txtProductsHeader.setText("Category: " + currentCategory.toUpperCase(Locale.US));
        } else {
            baseList = productRepository.getAllProducts();
            txtProductsHeader.setText(R.string.popular_products);
        }

        List<Product> filtered = new ArrayList<>();
        if (query.isEmpty()) {
            filtered.addAll(baseList);
        } else {
            String lower = query.toLowerCase(Locale.US);
            for (Product p : baseList) {
                if (p.getName().toLowerCase(Locale.US).contains(lower) ||
                    p.getDescription().toLowerCase(Locale.US).contains(lower)) {
                    filtered.add(p);
                }
            }
        }

        productAdapter.updateProducts(filtered);
        updateProductCount(filtered.size());

        if (filtered.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            recyclerProducts.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            recyclerProducts.setVisibility(View.VISIBLE);
        }
    }

    private void updateProductCount(int count) {
        txtProductsCount.setText(String.format(Locale.US, "%d Item%s", count, count == 1 ? "" : "s"));
    }

    private void setupBottomNavigation() {
        tabHome.setOnClickListener(v -> {
            highlightTab(0);
            isShowingWishlistOnly = false;
            currentCategory = "all";
            categoryAdapter.setSelectedCategoryId("all");
            editSearch.setText("");
            applyFilters();
        });

        tabWishlist.setOnClickListener(v -> {
            highlightTab(1);
            isShowingWishlistOnly = true;
            editSearch.setText("");
            applyFilters();
        });

        tabCart.setOnClickListener(v -> openCart());

        tabOrders.setOnClickListener(v -> {
            highlightTab(3);
            Intent intent = new Intent(MainActivity.this, OrdersHistoryActivity.class);
            startActivity(intent);
        });

        tabProfile.setOnClickListener(v -> {
            highlightTab(4);
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
    }

    private void highlightTab(int index) {
        int primary = ContextCompat.getColor(this, R.color.primary);
        int secondary = ContextCompat.getColor(this, R.color.text_secondary);

        imgTabHome.setColorFilter(index == 0 ? primary : secondary);
        txtTabHome.setTextColor(index == 0 ? primary : secondary);

        imgTabWishlist.setColorFilter(index == 1 ? primary : secondary);
        txtTabWishlist.setTextColor(index == 1 ? primary : secondary);

        imgTabCart.setColorFilter(index == 2 ? primary : secondary);
        txtTabCart.setTextColor(index == 2 ? primary : secondary);

        imgTabOrders.setColorFilter(index == 3 ? primary : secondary);
        txtTabOrders.setTextColor(index == 3 ? primary : secondary);

        imgTabProfile.setColorFilter(index == 4 ? primary : secondary);
        txtTabProfile.setTextColor(index == 4 ? primary : secondary);
    }

    private void setupCartBadges() {
        updateBadgeUI();
        cartManager.addListener(this::updateBadgeUI);
    }

    private void updateBadgeUI() {
        int cartCount = cartManager.getTotalItemCount();
        if (cartCount > 0) {
            txtNavCartBadge.setVisibility(View.VISIBLE);
            txtNavCartBadge.setText(String.valueOf(cartCount));
        } else {
            txtNavCartBadge.setVisibility(View.GONE);
        }

        int unreadNotifs = notificationManager.getUnreadCount();
        if (unreadNotifs > 0) {
            txtHeaderNotifBadge.setVisibility(View.VISIBLE);
            txtHeaderNotifBadge.setText(String.valueOf(unreadNotifs));
        } else {
            txtHeaderNotifBadge.setVisibility(View.GONE);
        }
    }

    private void openCart() {
        Intent intent = new Intent(MainActivity.this, CartActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleOpenTabIntent(intent);
    }

    private void handleOpenTabIntent(Intent intent) {
        if (intent == null) return;
        String openTab = intent.getStringExtra("openTab");
        if ("wishlist".equalsIgnoreCase(openTab)) {
            highlightTab(1);
            isShowingWishlistOnly = true;
            editSearch.setText("");
            applyFilters();
        } else if ("home".equalsIgnoreCase(openTab)) {
            highlightTab(0);
            isShowingWishlistOnly = false;
            currentCategory = "all";
            if (categoryAdapter != null) categoryAdapter.setSelectedCategoryId("all");
            editSearch.setText("");
            applyFilters();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        highlightTab(isShowingWishlistOnly ? 1 : 0);
        notificationManager.syncFromBackend();
        productRepository.syncFromBackend();
        updateBadgeUI();
        applyFilters();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (productRepository != null) {
            productRepository.removeListener(productsUpdatedListener);
        }
    }
}
