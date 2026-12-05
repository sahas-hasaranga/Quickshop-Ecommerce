package com.quickshop.ecommerce.models;

import java.io.Serializable;

public class Review implements Serializable {
    private String id;
    private String productId;
    private String userName;
    private float rating;
    private String comment;
    private String date;

    public Review(String id, String productId, String userName, float rating, String comment, String date) {
        this.id = id;
        this.productId = productId;
        this.userName = userName;
        this.rating = rating;
        this.comment = comment;
        this.date = date;
    }

    public String getId() { return id; }
    public String getProductId() { return productId; }
    public String getUserName() { return userName; }
    public float getRating() { return rating; }
    public String getComment() { return comment; }
    public String getDate() { return date; }
}
