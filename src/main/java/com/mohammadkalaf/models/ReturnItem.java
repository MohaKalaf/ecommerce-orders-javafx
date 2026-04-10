package com.mohammadkalaf.models;

public class ReturnItem {
    private int returnItemId;
    private int returnId;
    private int orderDetailId;
    private int returnQuantity;

    // Constructor for instantiating a new return item prior to database insertion.
    public ReturnItem(int orderDetailId, int returnQuantity) {
        this.orderDetailId = orderDetailId;
        this.returnQuantity = returnQuantity;
    }

    // --- Getters & Setters ---
    public int getReturnItemId() { return returnItemId; }
    public void setReturnItemId(int returnItemId) { this.returnItemId = returnItemId; }

    public int getReturnId() { return returnId; }
    public void setReturnId(int returnId) { this.returnId = returnId; }

    public int getOrderDetailId() { return orderDetailId; }
    public void setOrderDetailId(int orderDetailId) { this.orderDetailId = orderDetailId; }

    public int getReturnQuantity() { return returnQuantity; }
    public void setReturnQuantity(int returnQuantity) { this.returnQuantity = returnQuantity; }
}