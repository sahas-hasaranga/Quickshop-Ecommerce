package com.quickshop.ecommerce.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Order implements Serializable {
    private String orderId;
    private String userId;
    private String orderDate;
    private long createdAt;
    private String customerName;
    private String phoneNumber;
    private String address;
    private String city;
    private List<CartItem> items;
    private double subtotal;
    private double discount;
    private double deliveryFee;
    private double totalAmount;
    private String paymentMethod;
    private String status; // "Processing", "Packed", "Out for Delivery", "Delivered", "Cancelled"

    // Required empty constructor for Cloud Firestore
    public Order() {
        this.items = new ArrayList<>();
    }

    public Order(String orderId, String orderDate, String customerName, String phoneNumber,
                 String address, String city, List<CartItem> items, double subtotal,
                 double discount, double deliveryFee, double totalAmount,
                 String paymentMethod, String status) {
        this.orderId = orderId;
        this.userId = "";
        this.orderDate = orderDate;
        this.createdAt = System.currentTimeMillis();
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.city = city;
        this.items = items != null ? items : new ArrayList<>();
        this.subtotal = subtotal;
        this.discount = discount;
        this.deliveryFee = deliveryFee;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.status = status;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
