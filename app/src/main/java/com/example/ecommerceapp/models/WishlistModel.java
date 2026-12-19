package com.example.ecommerceapp.models;

import com.google.firebase.Timestamp;

public class WishlistModel {
    private String productId;
    private String productName;
    private String productImage;
    private int productPrice;
    private Timestamp timestamp;

    public WishlistModel() {}

    public WishlistModel(String productId, String productName, String productImage, int productPrice, Timestamp timestamp) {
        this.productId = productId;
        this.productName = productName;
        this.productImage = productImage;
        this.productPrice = productPrice;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public int getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(int productPrice) {
        this.productPrice = productPrice;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }
}
