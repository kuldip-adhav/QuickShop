package com.example.ecommerceapp.models;

import com.google.firebase.Timestamp;
import java.io.Serializable;
import java.util.Date; 
import java.util.List;

public class OrderModel implements Serializable {

    private String orderId;
    private String userId;
    private String orderStatus;
    private String paymentMethod;
    private Date orderDate; 
    private double totalAmount;
    private List<MyCartModel> products;
    private Timestamp orderTime;

    public OrderModel() {
        // Public no-arg constructor needed for Firestore
    }

    // Getters and setters for all fields
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Date getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<MyCartModel> getProducts() {
        return products;
    }

    public void setProducts(List<MyCartModel> products) {
        this.products = products;
    }

    public Timestamp getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(Timestamp orderTime) {
        this.orderTime = orderTime;
    }
}
