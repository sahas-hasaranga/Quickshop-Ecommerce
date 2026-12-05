package com.quickshop.ecommerce.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.Category;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private final Context context;
    private final List<Category> categories;
    private String selectedCategoryId = "all";
    private final OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    public CategoryAdapter(Context context, List<Category> categories, OnCategoryClickListener listener) {
        this.context = context;
        this.categories = categories;
        this.listener = listener;
    }

    public void setSelectedCategoryId(String id) {
        this.selectedCategoryId = id;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.txtCategoryName.setText(category.getName());
        holder.imgCategoryIcon.setImageResource(category.getIconResId());

        boolean isSelected = category.getId().equalsIgnoreCase(selectedCategoryId);
        if (isSelected) {
            holder.layoutCategory.setBackgroundResource(R.drawable.bg_chip_selected);
            holder.txtCategoryName.setTextColor(ContextCompat.getColor(context, R.color.white));
            holder.imgCategoryIcon.setColorFilter(ContextCompat.getColor(context, R.color.white));
        } else {
            holder.layoutCategory.setBackgroundResource(R.drawable.bg_chip_unselected);
            holder.txtCategoryName.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
            holder.imgCategoryIcon.setColorFilter(ContextCompat.getColor(context, R.color.text_primary));
        }

        holder.itemView.setOnClickListener(v -> {
            selectedCategoryId = category.getId();
            notifyDataSetChanged();
            if (listener != null) {
                listener.onCategoryClick(category);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        LinearLayout layoutCategory;
        ImageView imgCategoryIcon;
        TextView txtCategoryName;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutCategory = itemView.findViewById(R.id.layoutCategory);
            imgCategoryIcon = itemView.findViewById(R.id.imgCategoryIcon);
            txtCategoryName = itemView.findViewById(R.id.txtCategoryName);
        }
    }
}
