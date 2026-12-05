package com.quickshop.ecommerce.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Product implements Serializable {
    private String id;
    private String name;
    private String category;
    private double price;
    private double oldPrice;
    private float rating;
    private int reviewCount;
    private String description;
    private int imageResId;
    private String imageUrl;
    private boolean inStock;
    private boolean isFavorite;
    private List<String> sizes;
    private List<String> colors;

    // Required empty constructor for Cloud Firestore
    public Product() {
        this.sizes = new ArrayList<>();
        this.colors = new ArrayList<>();
        this.inStock = true;
    }

    public Product(String id, String name, String category, double price, double oldPrice,
                   float rating, int reviewCount, String description, int imageResId,
                   boolean inStock, List<String> sizes, List<String> colors) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.oldPrice = oldPrice;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.description = description;
        this.imageResId = imageResId;
        this.imageUrl = "";
        this.inStock = inStock;
        this.isFavorite = false;
        this.sizes = sizes != null ? sizes : new ArrayList<>();
        this.colors = colors != null ? colors : new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getOldPrice() { return oldPrice; }
    public void setOldPrice(double oldPrice) { this.oldPrice = oldPrice; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getImageResId() { return imageResId; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isInStock() { return inStock; }
    public void setInStock(boolean inStock) { this.inStock = inStock; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    public List<String> getSizes() { return sizes; }
    public void setSizes(List<String> sizes) { this.sizes = sizes; }

    public List<String> getColors() { return colors; }
    public void setColors(List<String> colors) { this.colors = colors; }

    public int getDiscountPercent() {
        if (oldPrice > price && oldPrice > 0) {
            return (int) Math.round(((oldPrice - price) / oldPrice) * 100);
        }
        return 0;
    }
}
