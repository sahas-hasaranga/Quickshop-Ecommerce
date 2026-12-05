package com.quickshop.ecommerce.models;

import java.io.Serializable;

public class User implements Serializable {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String role; // "customer" or "admin"

    // Required empty constructor for Cloud Firestore
    public User() {
        this.role = "customer";
    }

    public User(String id, String name, String email, String phone, String address, String city) {
        this(id, name, email, phone, address, city, "customer");
    }

    public User(String id, String name, String email, String phone, String address, String city, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.city = city;
        this.role = role != null ? role : "customer";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getRole() { return role != null ? role : "customer"; }
    public void setRole(String role) { this.role = role; }

    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role) || "seller".equalsIgnoreCase(role);
    }
}
