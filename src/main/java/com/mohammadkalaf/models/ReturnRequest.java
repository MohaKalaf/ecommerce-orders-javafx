package com.mohammadkalaf.models;

import java.util.ArrayList;
import java.util.List;

public class ReturnRequest {
    private int returnId;
    private int orderId;
    private String reason;
    private String details;
    private String requestDate;
    private String returnStatus;

    // Encapsulates the specific items being returned from the original order
    private List<ReturnItem> returnedItems;

    // Constructor for creating a new return request submission.
    public ReturnRequest(int orderId, String reason, String details) {
        this.orderId = orderId;
        this.reason = reason;
        this.details = details;
        this.returnStatus = "Pending"; // Default status upon creation
        this.returnedItems = new ArrayList<>();
    }

    // --- Getters & Setters ---
    public int getReturnId() { return returnId; }
    public void setReturnId(int returnId) { this.returnId = returnId; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getRequestDate() { return requestDate; }
    public void setRequestDate(String requestDate) { this.requestDate = requestDate; }

    public String getReturnStatus() { return returnStatus; }
    public void setReturnStatus(String returnStatus) { this.returnStatus = returnStatus; }

    public List<ReturnItem> getReturnedItems() { return returnedItems; }
    public void addReturnItem(ReturnItem item) { this.returnedItems.add(item); }
}