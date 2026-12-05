package com.quickshop.ecommerce.utils;

import android.content.Context;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.Product;

public final class ImageLoader {

    private ImageLoader() {}

    public static void loadProductImage(Context context, Product product, ImageView target, int cornerRadiusDp) {
        if (context == null || product == null || target == null) return;

        int fallbackRes = product.getImageResId() != 0 ? product.getImageResId() : R.drawable.img_prod_tshirt;
        String url = product.getImageUrl();

        if (url != null && !url.trim().isEmpty()) {
            int radiusPx = Math.round(cornerRadiusDp * context.getResources().getDisplayMetrics().density);
            Glide.with(context)
                    .load(url.trim())
                    .transform(new CenterCrop(), new RoundedCorners(Math.max(1, radiusPx)))
                    .placeholder(fallbackRes)
                    .error(fallbackRes)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .into(target);
        } else {
            target.setImageResource(fallbackRes);
        }
    }
}
