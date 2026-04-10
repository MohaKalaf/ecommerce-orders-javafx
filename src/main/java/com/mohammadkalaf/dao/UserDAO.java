// UserDAO.java
package com.mohammadkalaf.dao;

import com.mohammadkalaf.models.Admin;
import com.mohammadkalaf.models.Customer;
import com.mohammadkalaf.models.User;
import com.mohammadkalaf.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User authenticateUser(String email, String password) {
        String sql = "SELECT user_id, first_name, last_name, email, role FROM users WHERE email = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("user_id");
                    String firstName = rs.getString("first_name");
                    String lastName = rs.getString("last_name");
                    String fetchedEmail = rs.getString("email");
                    String role = rs.getString("role");

                    if ("admin".equalsIgnoreCase(role)) {
                        return fetchAdminDetails(userId, firstName, lastName, fetchedEmail, role, conn);
                    } else if ("customer".equalsIgnoreCase(role)) {
                        return fetchCustomerDetails(userId, firstName, lastName, fetchedEmail, role, conn);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Database authentication failed: " + e.getMessage());
        }
        return null;
    }

    public List<Customer> searchCustomers(String keyword) {
        List<Customer> results = new ArrayList<>();
        String sql = "SELECT u.user_id, u.first_name, u.last_name, u.email, u.role, c.customer_id, c.billing_address, c.delivery_address " +
                "FROM users u " +
                "JOIN customers c ON u.user_id = c.customer_id " +
                "WHERE LOWER(u.role) = 'customer' AND (LOWER(u.first_name) LIKE LOWER(?) OR LOWER(u.last_name) LIKE LOWER(?) OR LOWER(u.email) LIKE LOWER(?))";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new Customer(
                            rs.getInt("user_id"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("email"),
                            rs.getString("role"),
                            rs.getInt("customer_id"),
                            rs.getString("billing_address"),
                            rs.getString("delivery_address")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to execute customer search query: " + e.getMessage());
        }
        return results;
    }

    private Admin fetchAdminDetails(int userId, String firstName, String lastName, String email, String role, Connection conn) throws SQLException {
        String sql = "SELECT admin_id FROM admins WHERE admin_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Admin(
                            userId, firstName, lastName, email, role,
                            rs.getInt("admin_id")
                    );
                }
            }
        }
        return null;
    }

    private Customer fetchCustomerDetails(int userId, String firstName, String lastName, String email, String role, Connection conn) throws SQLException {
        String sql = "SELECT customer_id, billing_address, delivery_address FROM customers WHERE customer_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                            userId, firstName, lastName, email, role,
                            rs.getInt("customer_id"),
                            rs.getString("billing_address"),
                            rs.getString("delivery_address")
                    );
                }
            }
        }
        return null;
    }
}