package com.example.ecommerceapp.models;

import java.io.Serializable;

public class BuyNowSession {

    private static BuyNowSession instance;

    private String productId;
    private String productName;
    private String productImage;
    private int productPrice;
    private int quantity;
    private int totalAmount;
    private boolean hasData = false;

    private BuyNowSession() {}

    public static synchronized BuyNowSession getInstance() {
        if (instance == null) {
            instance = new BuyNowSession();
        }
        return instance;
    }

    public void setDirectBuyProduct(String productId, String productName, String productImage, int productPrice, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.productImage = productImage;
        this.productPrice = productPrice;
        this.quantity = quantity;
        this.totalAmount = productPrice * quantity;
        this.hasData = true;
    }

    public boolean hasData() {
        return hasData;
    }

    public int getTotalAmount() {
        return totalAmount;
    }
    
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getProductImage() { return productImage; }
    public int getProductPrice() { return productPrice; }
    public int getQuantity() { return quantity; }

    public void clear() {
        hasData = false;
        productId = null;
        productName = null;
        productImage = null;
        productPrice = 0;
        quantity = 0;
        totalAmount = 0;
    }
}
