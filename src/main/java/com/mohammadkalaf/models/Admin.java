package com.mohammadkalaf.models;

public class Admin extends User {

    // Constructor maps the joined database records into the specialized Admin session object.
    public Admin(int userId, String firstName, String lastName, String email, String role, int adminId) {
        super(userId, firstName, lastName, email, role);
        this.setSpecificRoleId(adminId);
    }

    // --- Polymorphic Implementation ---
    // Returns the designated FXML interface for administrator privileges.
    @Override
    public String getDashboardView() {
        return "AdminOrdersDashboard.fxml";
    }
}