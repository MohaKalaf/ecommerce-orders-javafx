package com.mohammadkalaf.dao;

import com.mohammadkalaf.models.Admin;
import com.mohammadkalaf.models.User;
import com.mohammadkalaf.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminDAO {

    // Upgrades a generic authenticated User object into a fully detailed Admin object
    public Admin getAdminDetails(User baseUser) {
        String sql = "SELECT name FROM admins WHERE admin_id = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, baseUser.getSpecificRoleId());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Admin(
                            baseUser.getUserId(),
                            baseUser.getFirstName(),
                            baseUser.getLastName(),
                            baseUser.getEmail(),
                            baseUser.getRole(),
                            baseUser.getSpecificRoleId()
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to fetch admin details: " + e.getMessage());
        }
        return null;
    }
}