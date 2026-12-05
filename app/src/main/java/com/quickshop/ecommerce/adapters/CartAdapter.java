package com.quickshop.ecommerce.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.CartItem;
import com.quickshop.ecommerce.utils.CartManager;
import com.quickshop.ecommerce.utils.ImageLoader;

import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final Context context;
    private List<CartItem> cartItems;
    private final CartManager cartManager;

    public CartAdapter(Context context, List<CartItem> cartItems) {
        this.context = context;
        this.cartItems = cartItems;
        this.cartManager = CartManager.getInstance(context);
    }

    public void updateCartItems(List<CartItem> newItems) {
        this.cartItems = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);

        ImageLoader.loadProductImage(context, item.getProduct(), holder.imgCartProduct, 10);
        holder.txtCartTitle.setText(item.getProduct().getName());
        holder.txtCartVariant.setText(String.format("Size: %s • Color: %s", item.getSelectedSize(), item.getSelectedColor()));
        holder.txtCartPrice.setText(String.format(Locale.US, "Rs. %,.0f", item.getTotalPrice()));
        holder.txtCartQuantity.setText(String.valueOf(item.getQuantity()));

        holder.btnPlus.setOnClickListener(v -> {
            cartManager.updateQuantity(holder.getAdapterPosition(), item.getQuantity() + 1);
        });

        holder.btnMinus.setOnClickListener(v -> {
            cartManager.updateQuantity(holder.getAdapterPosition(), item.getQuantity() - 1);
        });

        holder.btnDeleteCartItem.setOnClickListener(v -> {
            cartManager.removeItem(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCartProduct;
        TextView txtCartTitle;
        TextView txtCartVariant;
        TextView txtCartPrice;
        TextView txtCartQuantity;
        ImageView btnMinus;
        ImageView btnPlus;
        ImageView btnDeleteCartItem;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCartProduct = itemView.findViewById(R.id.imgCartProduct);
            txtCartTitle = itemView.findViewById(R.id.txtCartTitle);
            txtCartVariant = itemView.findViewById(R.id.txtCartVariant);
            txtCartPrice = itemView.findViewById(R.id.txtCartPrice);
            txtCartQuantity = itemView.findViewById(R.id.txtCartQuantity);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnDeleteCartItem = itemView.findViewById(R.id.btnDeleteCartItem);
        }
    }
}
