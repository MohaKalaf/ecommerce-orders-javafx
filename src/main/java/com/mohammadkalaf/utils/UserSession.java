package com.mohammadkalaf.utils;

import com.mohammadkalaf.models.User;
import com.mohammadkalaf.models.Product; // Import Product model
import com.mohammadkalaf.models.Order; // Import Order model
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class UserSession {

    private static UserSession instance;
    private User currentUser;
    private String activeTab = "Orders"; // Tracks active sidebar item

    // Tracks the products selected before checkout
    private ObservableList<Product> draftOrderItems;

    // Tracks the order selected for viewing or editing
    private Order selectedOrder;

    private UserSession() {
        // Initialize as an empty list to prevent NullPointerExceptions
        // if a user navigates to the cart before adding anything.
        draftOrderItems = FXCollections.observableArrayList();
    }

    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public String getActiveTab() {
        return activeTab;
    }

    public void setActiveTab(String activeTab) {
        this.activeTab = activeTab;
    }

    // Draft Order Methods

    public ObservableList<Product> getDraftOrderItems() {
        return draftOrderItems;
    }

    public void setDraftOrderItems(ObservableList<Product> draftOrderItems) {
        // Replaces the session cart with the list from the Products page
        this.draftOrderItems = FXCollections.observableArrayList(draftOrderItems);
    }

    // Selected Order Methods

    public Order getSelectedOrder() {
        return selectedOrder;
    }

    public void setSelectedOrder(Order selectedOrder) {
        this.selectedOrder = selectedOrder;
    }

    public void cleanUserSession() {
        this.currentUser = null;
        this.activeTab = "Orders";
        this.selectedOrder = null;
        if (this.draftOrderItems != null) {
            this.draftOrderItems.clear(); // Clear the cart when user logs out
        }
    }
}