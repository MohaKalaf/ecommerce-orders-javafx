package com.mohammadkalaf.models;

public class Customer extends User {
    private String billingAddress;
    private String deliveryAddress;

    // Constructor maps the joined database records into the specialized Customer session object.
    public Customer(int userId, String firstName, String lastName, String email, String role, int customerId, String billingAddress, String deliveryAddress) {
        super(userId, firstName, lastName, email, role);
        this.setSpecificRoleId(customerId);
        this.billingAddress = billingAddress;
        this.deliveryAddress = deliveryAddress;
    }

    // --- Polymorphic Implementation ---
    // Returns the designated FXML interface restricted to customer-specific views.
    @Override
    public String getDashboardView() {
        return "CustomerOrdersDashboard.fxml";
    }

    public String getBillingAddress() { return billingAddress; }
    public void setBillingAddress(String billingAddress) { this.billingAddress = billingAddress; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
}