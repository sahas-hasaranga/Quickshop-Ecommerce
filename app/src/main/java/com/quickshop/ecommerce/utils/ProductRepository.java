package com.quickshop.ecommerce.utils;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.Category;
import com.quickshop.ecommerce.models.Product;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * 100% Backend-driven Product Repository (no hardcoded products).
 * Fetches, creates, and deletes products directly via the QuickShop Fastify + SQLite REST API.
 */
public class ProductRepository {

    public interface OnProductsUpdatedListener {
        void onProductsUpdated();
    }

    private static ProductRepository instance;
    private final List<Product> products = new ArrayList<>();
    private final List<Category> categories = new ArrayList<>();
    private final List<OnProductsUpdatedListener> listeners = new ArrayList<>();
    private final Gson gson = new Gson();

    private ProductRepository() {
        initCategories();
    }

    public static synchronized ProductRepository getInstance() {
        if (instance == null) {
            instance = new ProductRepository();
        }
        return instance;
    }

    public synchronized void init(Context context) {
        syncFromBackend();
    }

    public void syncFromBackend() {
        ApiClient.get("/products", null, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(int statusCode, String responseBody) {
                try {
                    JsonObject obj = JsonParser.parseString(responseBody).getAsJsonObject();
                    Type listType = new TypeToken<ArrayList<Product>>() {}.getType();
                    List<Product> apiProducts = gson.fromJson(obj.get("products"), listType);
                    if (apiProducts != null) {
                        for (Product p : apiProducts) {
                            if (p.getImageResId() == 0) {
                                p.setImageResId(getFallbackDrawableForCategory(p.getCategory()));
                            }
                        }
                        products.clear();
                        products.addAll(apiProducts);
                        notifyListeners();
                    }
                } catch (Exception ignored) {}
            }

            @Override
            public void onFailure(int statusCode, String errorMessage) {
                // Backend unreachable; keep current list empty until server is available
            }
        });
    }

    private int getFallbackDrawableForCategory(String catId) {
        if (catId == null) return R.drawable.img_prod_tshirt;
        switch (catId.toLowerCase()) {
            case "electronics": return R.drawable.img_prod_headphones;
            case "footwear": return R.drawable.img_prod_shoes;
            case "grocery": return R.drawable.img_prod_coffee;
            case "beauty": return R.drawable.img_prod_perfume;
            case "fashion": return R.drawable.img_prod_backpack;
            default: return R.drawable.img_prod_tshirt;
        }
    }

    public void addListener(OnProductsUpdatedListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(OnProductsUpdatedListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (OnProductsUpdatedListener listener : new ArrayList<>(listeners)) {
            listener.onProductsUpdated();
        }
    }

    private void initCategories() {
        categories.add(new Category("all", "All Items", R.drawable.ic_categories));
        categories.add(new Category("electronics", "Electronics", R.drawable.ic_cat_electronics));
        categories.add(new Category("fashion", "Fashion", R.drawable.ic_cat_fashion));
        categories.add(new Category("footwear", "Footwear", R.drawable.ic_cat_footwear));
        categories.add(new Category("grocery", "Groceries", R.drawable.ic_cat_grocery));
        categories.add(new Category("beauty", "Beauty & Care", R.drawable.ic_cat_beauty));
        categories.add(new Category("home", "Home Living", R.drawable.ic_cat_home));
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    public List<Category> getCategories() {
        return new ArrayList<>(categories);
    }

    public List<Product> getProductsByCategory(String categoryId) {
        if (categoryId.equalsIgnoreCase("all")) {
            return getAllProducts();
        }
        List<Product> filtered = new ArrayList<>();
        for (Product p : products) {
            if (p.getCategory() != null && p.getCategory().equalsIgnoreCase(categoryId)) {
                filtered.add(p);
            }
        }
        return filtered;
    }

    public List<Product> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllProducts();
        }
        String lowerQuery = query.toLowerCase().trim();
        List<Product> results = new ArrayList<>();
        for (Product p : products) {
            if ((p.getName() != null && p.getName().toLowerCase().contains(lowerQuery)) ||
                (p.getCategory() != null && p.getCategory().toLowerCase().contains(lowerQuery)) ||
                (p.getDescription() != null && p.getDescription().toLowerCase().contains(lowerQuery))) {
                results.add(p);
            }
        }
        return results;
    }

    public Product getProductById(String id) {
        for (Product p : products) {
            if (p.getId() != null && p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public void addProduct(Product product) {
        if (product != null) {
            products.add(0, product);
            notifyListeners();
            ApiClient.post("/products", gson.toJson(product), null, new ApiClient.ApiCallback() {
                @Override
                public void onSuccess(int statusCode, String responseBody) {
                    syncFromBackend();
                }

                @Override
                public void onFailure(int statusCode, String errorMessage) {}
            });
        }
    }

    public void deleteProduct(String productId) {
        if (productId == null) return;
        for (int i = 0; i < products.size(); i++) {
            if (productId.equals(products.get(i).getId())) {
                products.remove(i);
                break;
            }
        }
        notifyListeners();
        ApiClient.delete("/products/" + productId, null, null);
    }
}
