package com.example.ecommerceapp.models;

import com.google.firebase.firestore.DocumentId;
import java.io.Serializable;

public class NewProductsModel implements Serializable {

    @DocumentId
    private String productId; // Automatically gets the document ID from Firestore

    String description;
    String name;
    String rating;
    int price;
    String img_url;
    String category;

    public NewProductsModel() {
    }

    public NewProductsModel(String description, String name, String rating, int price, String img_url, String category) {
        this.description = description;
        this.name = name;
        this.rating = rating;
        this.price = price;
        this.img_url = img_url;
        this.category = category;
    }

    // Getter and Setter for productId
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    // Existing Getters and Setters
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }
    public String getImg_url() { return img_url; }
    public void setImg_url(String img_url) { this.img_url = img_url; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
