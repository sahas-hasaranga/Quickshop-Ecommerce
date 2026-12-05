package com.quickshop.ecommerce.adapters;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.Product;
import com.quickshop.ecommerce.utils.CartManager;
import com.quickshop.ecommerce.utils.ImageLoader;
import com.quickshop.ecommerce.utils.WishlistManager;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final Context context;
    private List<Product> productList;
    private final OnProductClickListener listener;
    private final WishlistManager wishlistManager;
    private final NumberFormat currencyFormat;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public ProductAdapter(Context context, List<Product> productList, OnProductClickListener listener) {
        this.context = context;
        this.productList = productList != null ? productList : new ArrayList<>();
        this.listener = listener;
        this.wishlistManager = WishlistManager.getInstance(context);
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "LK"));
    }

    public void updateProducts(List<Product> newProducts) {
        this.productList = newProducts != null ? newProducts : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        ImageLoader.loadProductImage(context, product, holder.imgProduct, 12);
        holder.txtProductCategory.setText(product.getCategory());
        holder.txtProductName.setText(product.getName());
        holder.txtProductRating.setText(String.format(Locale.US, "%.1f", product.getRating()));
        holder.txtReviewCount.setText(String.format(Locale.US, "(%d)", product.getReviewCount()));

        holder.txtProductPrice.setText(String.format(Locale.US, "Rs. %,.0f", product.getPrice()));

        if (product.getOldPrice() > product.getPrice()) {
            holder.txtProductOldPrice.setVisibility(View.VISIBLE);
            holder.txtProductOldPrice.setText(String.format(Locale.US, "Rs. %,.0f", product.getOldPrice()));
            holder.txtProductOldPrice.setPaintFlags(holder.txtProductOldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

            int discount = product.getDiscountPercent();
            if (discount > 0) {
                holder.txtDiscountBadge.setVisibility(View.VISIBLE);
                holder.txtDiscountBadge.setText(String.format(Locale.US, "-%d%%", discount));
            } else {
                holder.txtDiscountBadge.setVisibility(View.GONE);
            }
        } else {
            holder.txtProductOldPrice.setVisibility(View.GONE);
            holder.txtDiscountBadge.setVisibility(View.GONE);
        }

        boolean isWishlisted = wishlistManager.isWishlisted(product.getId());
        holder.btnFavorite.setImageResource(isWishlisted ? R.drawable.ic_heart_filled : R.drawable.ic_heart);

        holder.btnFavorite.setOnClickListener(v -> {
            boolean nowWishlisted = wishlistManager.toggleWishlist(product.getId());
            holder.btnFavorite.setImageResource(nowWishlisted ? R.drawable.ic_heart_filled : R.drawable.ic_heart);
            Toast.makeText(context, nowWishlisted ? "Added to Wishlist ❤️" : "Removed from Wishlist", Toast.LENGTH_SHORT).show();
        });

        holder.btnQuickAdd.setOnClickListener(v -> {
            String defaultSize = (!product.getSizes().isEmpty()) ? product.getSizes().get(0) : "Standard";
            String defaultColor = (!product.getColors().isEmpty()) ? product.getColors().get(0) : "Default";
            CartManager.getInstance(context).addToCart(product, 1, defaultSize, defaultColor);
            Toast.makeText(context, product.getName() + " added to cart! 🛒", Toast.LENGTH_SHORT).show();
        });

        holder.cardProduct.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductClick(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        CardView cardProduct;
        ImageView imgProduct;
        TextView txtDiscountBadge;
        ImageView btnFavorite;
        TextView txtProductCategory;
        TextView txtProductName;
        TextView txtProductRating;
        TextView txtReviewCount;
        TextView txtProductPrice;
        TextView txtProductOldPrice;
        LinearLayout btnQuickAdd;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            cardProduct = itemView.findViewById(R.id.cardProduct);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            txtDiscountBadge = itemView.findViewById(R.id.txtDiscountBadge);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
            txtProductCategory = itemView.findViewById(R.id.txtProductCategory);
            txtProductName = itemView.findViewById(R.id.txtProductName);
            txtProductRating = itemView.findViewById(R.id.txtProductRating);
            txtReviewCount = itemView.findViewById(R.id.txtReviewCount);
            txtProductPrice = itemView.findViewById(R.id.txtProductPrice);
            txtProductOldPrice = itemView.findViewById(R.id.txtProductOldPrice);
            btnQuickAdd = itemView.findViewById(R.id.btnQuickAdd);
        }
    }
}
