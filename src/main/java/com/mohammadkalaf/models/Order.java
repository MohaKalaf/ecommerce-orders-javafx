package com.mohammadkalaf.models;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private int orderId;
    private String orderNumber;
    private String customerName;
    private int customerId;
    private String date;
    private String status;
    private double totalOrderPrice;

    // An order encapsulates its line items
    private List<OrderDetails> lineItems;

    // Constructor for creating a new order
    public Order(String orderNumber, String customerName, int customerId, String date, String status, double totalOrderPrice) {
        this.orderNumber = orderNumber;
        this.customerName = customerName;
        this.customerId = customerId;
        this.date = date;
        this.status = status;
        this.totalOrderPrice = totalOrderPrice;
        this.lineItems = new ArrayList<>();
    }

    // Constructor for retrieving an existing order from the database
    public Order(int orderId, String orderNumber, String customerName, int customerId, String date, String status, double totalOrderPrice) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.customerName = customerName;
        this.customerId = customerId;
        this.date = date;
        this.status = status;
        this.totalOrderPrice = totalOrderPrice;
        this.lineItems = new ArrayList<>();
    }

    // --- Getters & Setters ---
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getTotalOrderPrice() { return totalOrderPrice; }
    public void setTotalOrderPrice(double totalOrderPrice) { this.totalOrderPrice = totalOrderPrice; }

    public List<OrderDetails> getLineItems() { return lineItems; }
    public void addLineItem(OrderDetails item) { this.lineItems.add(item); }
    public void setLineItems(List<OrderDetails> lineItems) { this.lineItems = lineItems; }
}