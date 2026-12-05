package com.quickshop.ecommerce.models;

import java.io.Serializable;

public class NotificationItem implements Serializable {
    private String id;
    private String title;
    private String message;
    private String timestamp;
    private String type; // "order", "promo", "system"
    private String referenceId; // e.g. orderId
    private boolean read;

    public NotificationItem() {}

    public NotificationItem(String id, String title, String message, String timestamp, String type, String referenceId, boolean read) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.type = type;
        this.referenceId = referenceId;
        this.read = read;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
}
