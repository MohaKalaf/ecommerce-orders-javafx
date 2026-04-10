package com.mohammadkalaf.models;

// Declared as an abstract class because a generic 'User' should never be instantiated directly.
// It serves strictly as a base session object to hold core authentication data shared across all roles.
public abstract class User {
    private int userId;
    private String firstName;
    private String lastName;
    private String email;
    private String role;

    // Holds the specific ID linking this session to either the admins or customers table.
    private Integer specificRoleId;

    public User(int userId, String firstName, String lastName, String email, String role) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
    }

    // --- Abstract Method demonstrating Polymorphism ---
    // Forces all inheriting subclasses to explicitly define their respective dashboard views.
    // This allows the SignInController to route users dynamically without utilizing rigid if/else checks.
    public abstract String getDashboardView();

    // --- Getters & Setters ---
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Integer getSpecificRoleId() { return specificRoleId; }
    public void setSpecificRoleId(Integer specificRoleId) { this.specificRoleId = specificRoleId; }
}