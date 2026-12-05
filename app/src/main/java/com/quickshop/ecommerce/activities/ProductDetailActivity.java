package com.quickshop.ecommerce.activities;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.Product;
import com.quickshop.ecommerce.utils.CartManager;
import com.quickshop.ecommerce.utils.ImageLoader;
import com.quickshop.ecommerce.utils.ProductRepository;
import com.quickshop.ecommerce.utils.WishlistManager;

import java.util.List;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    private Product product;
    private CartManager cartManager;
    private WishlistManager wishlistManager;

    private ImageView btnBack;
    private ImageView btnDetailWishlist;
    private RelativeLayout btnDetailCart;
    private TextView txtDetailCartBadge;

    private ImageView imgDetailProduct;
    private TextView txtDetailCategory;
    private TextView txtStockStatus;
    private TextView txtDetailName;
    private TextView txtDetailRating;
    private TextView txtDetailReviewCount;
    private TextView txtDetailPrice;
    private TextView txtDetailOldPrice;
    private TextView txtDetailDiscount;
    private TextView txtDetailDescription;

    private LinearLayout layoutSizeContainer;
    private LinearLayout layoutColorContainer;
    private ImageView btnDetailMinus;
    private ImageView btnDetailPlus;
    private TextView txtDetailQuantity;

    private LinearLayout btnAddToCart;
    private LinearLayout btnBuyNow;

    private String selectedSize = "Standard";
    private String selectedColor = "Default";
    private int quantity = 1;

    private com.quickshop.ecommerce.utils.ReviewManager reviewManager;
    private com.quickshop.ecommerce.adapters.ReviewAdapter reviewAdapter;
    private androidx.recyclerview.widget.RecyclerView recyclerReviews;
    private android.widget.Button btnWriteReview;
    private TextView txtReviewsSubtitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        String productId = getIntent().getStringExtra("productId");
        product = ProductRepository.getInstance().getProductById(productId);

        if (product == null) {
            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cartManager = CartManager.getInstance(this);
        wishlistManager = WishlistManager.getInstance(this);
        reviewManager = com.quickshop.ecommerce.utils.ReviewManager.getInstance(this);

        initViews();
        populateData();
        setupVariantSelectors();
        setupQuantityStepper();
        setupActionButtons();
        setupReviewsSection();
        updateCartBadge();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnDetailWishlist = findViewById(R.id.btnDetailWishlist);
        btnDetailCart = findViewById(R.id.btnDetailCart);
        txtDetailCartBadge = findViewById(R.id.txtDetailCartBadge);

        imgDetailProduct = findViewById(R.id.imgDetailProduct);
        txtDetailCategory = findViewById(R.id.txtDetailCategory);
        txtStockStatus = findViewById(R.id.txtStockStatus);
        txtDetailName = findViewById(R.id.txtDetailName);
        txtDetailRating = findViewById(R.id.txtDetailRating);
        txtDetailReviewCount = findViewById(R.id.txtDetailReviewCount);
        txtDetailPrice = findViewById(R.id.txtDetailPrice);
        txtDetailOldPrice = findViewById(R.id.txtDetailOldPrice);
        txtDetailDiscount = findViewById(R.id.txtDetailDiscount);
        txtDetailDescription = findViewById(R.id.txtDetailDescription);

        layoutSizeContainer = findViewById(R.id.layoutSizeContainer);
        layoutColorContainer = findViewById(R.id.layoutColorContainer);
        btnDetailMinus = findViewById(R.id.btnDetailMinus);
        btnDetailPlus = findViewById(R.id.btnDetailPlus);
        txtDetailQuantity = findViewById(R.id.txtDetailQuantity);

        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnBuyNow = findViewById(R.id.btnBuyNow);

        btnBack.setOnClickListener(v -> finish());
        btnDetailCart.setOnClickListener(v -> {
            Intent intent = new Intent(this, CartActivity.class);
            startActivity(intent);
        });
    }

    private void populateData() {
        ImageLoader.loadProductImage(this, product, imgDetailProduct, 16);
        txtDetailCategory.setText(product.getCategory().toUpperCase(Locale.US));
        txtDetailName.setText(product.getName());
        txtDetailRating.setText(String.format(Locale.US, "%.1f", product.getRating()));
        txtDetailReviewCount.setText(String.format(Locale.US, "(%d Reviews)", product.getReviewCount()));
        txtDetailPrice.setText(String.format(Locale.US, "Rs. %,.0f", product.getPrice()));

        if (product.getOldPrice() > product.getPrice()) {
            txtDetailOldPrice.setVisibility(View.VISIBLE);
            txtDetailOldPrice.setText(String.format(Locale.US, "Rs. %,.0f", product.getOldPrice()));
            txtDetailOldPrice.setPaintFlags(txtDetailOldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

            int discount = product.getDiscountPercent();
            txtDetailDiscount.setVisibility(View.VISIBLE);
            txtDetailDiscount.setText(String.format(Locale.US, "%d%% OFF", discount));
        } else {
            txtDetailOldPrice.setVisibility(View.GONE);
            txtDetailDiscount.setVisibility(View.GONE);
        }

        txtDetailDescription.setText(product.getDescription());
        updateWishlistIcon();

        btnDetailWishlist.setOnClickListener(v -> {
            boolean nowWishlisted = wishlistManager.toggleWishlist(product.getId());
            updateWishlistIcon();
            Toast.makeText(this, nowWishlisted ? "Saved to Wishlist ❤️" : "Removed from Wishlist", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateWishlistIcon() {
        boolean isWishlisted = wishlistManager.isWishlisted(product.getId());
        btnDetailWishlist.setImageResource(isWishlisted ? R.drawable.ic_heart_filled : R.drawable.ic_heart);
    }

    private void setupVariantSelectors() {
        List<String> sizes = product.getSizes();
        if (sizes != null && !sizes.isEmpty()) {
            selectedSize = sizes.get(0);
            renderSizeChips(sizes);
        }

        List<String> colors = product.getColors();
        if (colors != null && !colors.isEmpty()) {
            selectedColor = colors.get(0);
            renderColorChips(colors);
        }
    }

    private void renderSizeChips(List<String> sizes) {
        layoutSizeContainer.removeAllViews();
        for (String size : sizes) {
            TextView chip = new TextView(this);
            chip.setText(size);
            chip.setTextSize(12);
            chip.setPadding(28, 16, 28, 16);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMarginEnd(20);
            chip.setLayoutParams(params);

            boolean isSelected = size.equals(selectedSize);
            chip.setBackgroundResource(isSelected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
            chip.setTextColor(ContextCompat.getColor(this, isSelected ? R.color.white : R.color.text_primary));

            chip.setOnClickListener(v -> {
                selectedSize = size;
                renderSizeChips(sizes);
            });

            layoutSizeContainer.addView(chip);
        }
    }

    private void renderColorChips(List<String> colors) {
        layoutColorContainer.removeAllViews();
        for (String color : colors) {
            TextView chip = new TextView(this);
            chip.setText(color);
            chip.setTextSize(12);
            chip.setPadding(28, 16, 28, 16);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMarginEnd(20);
            chip.setLayoutParams(params);

            boolean isSelected = color.equals(selectedColor);
            chip.setBackgroundResource(isSelected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
            chip.setTextColor(ContextCompat.getColor(this, isSelected ? R.color.white : R.color.text_primary));

            chip.setOnClickListener(v -> {
                selectedColor = color;
                renderColorChips(colors);
            });

            layoutColorContainer.addView(chip);
        }
    }

    private void setupQuantityStepper() {
        txtDetailQuantity.setText(String.valueOf(quantity));

        btnDetailPlus.setOnClickListener(v -> {
            quantity++;
            txtDetailQuantity.setText(String.valueOf(quantity));
        });

        btnDetailMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                txtDetailQuantity.setText(String.valueOf(quantity));
            }
        });
    }

    private void setupActionButtons() {
        btnAddToCart.setOnClickListener(v -> {
            cartManager.addToCart(product, quantity, selectedSize, selectedColor);
            Toast.makeText(this, quantity + "x " + product.getName() + " added to Cart! 🛒", Toast.LENGTH_SHORT).show();
            updateCartBadge();
        });

        btnBuyNow.setOnClickListener(v -> {
            cartManager.addToCart(product, quantity, selectedSize, selectedColor);
            Intent intent = new Intent(ProductDetailActivity.this, CheckoutActivity.class);
            startActivity(intent);
        });
    }

    private void updateCartBadge() {
        int count = cartManager.getTotalItemCount();
        if (count > 0) {
            txtDetailCartBadge.setVisibility(View.VISIBLE);
            txtDetailCartBadge.setText(String.valueOf(count));
        } else {
            txtDetailCartBadge.setVisibility(View.GONE);
        }
    }

    private void setupReviewsSection() {
        recyclerReviews = findViewById(R.id.recyclerReviews);
        btnWriteReview = findViewById(R.id.btnWriteReview);
        txtReviewsSubtitle = findViewById(R.id.txtReviewsSubtitle);

        recyclerReviews.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
        reviewAdapter = new com.quickshop.ecommerce.adapters.ReviewAdapter(this, reviewManager.getReviewsForProduct(product.getId()));
        recyclerReviews.setAdapter(reviewAdapter);

        updateReviewsCountHeader();
        reviewManager.fetchReviewsFromBackend(product.getId(), reviews -> {
            reviewAdapter.updateReviews(reviews);
            updateReviewsCountHeader();
        });

        btnWriteReview.setOnClickListener(v -> showWriteReviewDialog());
    }

    private void updateReviewsCountHeader() {
        java.util.List<com.quickshop.ecommerce.models.Review> reviews = reviewManager.getReviewsForProduct(product.getId());
        if (reviews.isEmpty()) {
            txtReviewsSubtitle.setText("No reviews yet. Be the first to review!");
        } else {
            float sum = 0;
            for (com.quickshop.ecommerce.models.Review r : reviews) {
                sum += r.getRating();
            }
            float avg = sum / reviews.size();
            txtReviewsSubtitle.setText(String.format(Locale.US, "%.1f rating • %d reviews", avg, reviews.size()));
        }
    }

    private void showWriteReviewDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_write_review, null);
        builder.setView(dialogView);

        android.app.AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        android.widget.RatingBar ratingBarInput = dialogView.findViewById(R.id.ratingBarInput);
        android.widget.EditText editReviewName = dialogView.findViewById(R.id.editReviewName);
        android.widget.EditText editReviewComment = dialogView.findViewById(R.id.editReviewComment);
        android.widget.Button btnCancel = dialogView.findViewById(R.id.btnCancelReview);
        android.widget.Button btnSubmit = dialogView.findViewById(R.id.btnSubmitReview);

        com.quickshop.ecommerce.models.User user = com.quickshop.ecommerce.utils.UserManager.getInstance(this).getCurrentUser();
        if (user != null && user.getName() != null) {
            editReviewName.setText(user.getName());
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSubmit.setOnClickListener(v -> {
            String name = editReviewName.getText().toString().trim();
            String comment = editReviewComment.getText().toString().trim();
            float rating = ratingBarInput.getRating();

            if (name.isEmpty()) {
                editReviewName.setError("Name is required");
                return;
            }
            if (comment.isEmpty()) {
                editReviewComment.setError("Please write your feedback");
                return;
            }

            reviewManager.addReview(product.getId(), name, rating, comment);
            reviewAdapter.updateReviews(reviewManager.getReviewsForProduct(product.getId()));
            updateReviewsCountHeader();

            Toast.makeText(this, "Thank you! Review submitted successfully ⭐", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
        updateWishlistIcon();
        if (reviewAdapter != null) {
            reviewAdapter.updateReviews(reviewManager.getReviewsForProduct(product.getId()));
            updateReviewsCountHeader();
        }
    }
}
