package com.mohammadkalaf.dao;

import com.mohammadkalaf.models.Customer;
import com.mohammadkalaf.models.User;
import com.mohammadkalaf.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerDAO {

    // Upgrades a generic authenticated User object into a fully detailed Customer object
    public Customer getCustomerDetails(User baseUser) {
        String sql = "SELECT billing_address, delivery_address FROM customers WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, baseUser.getSpecificRoleId());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                            baseUser.getUserId(),
                            baseUser.getFirstName(),
                            baseUser.getLastName(),
                            baseUser.getEmail(),
                            baseUser.getRole(),
                            baseUser.getSpecificRoleId(),
                            rs.getString("billing_address"),
                            rs.getString("delivery_address")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to fetch customer details: " + e.getMessage());
        }
        return null; // Return null if the customer record is orphaned or missing
    }
}