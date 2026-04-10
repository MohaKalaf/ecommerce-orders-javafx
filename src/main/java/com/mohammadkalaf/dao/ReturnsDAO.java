package com.mohammadkalaf.dao;

import com.mohammadkalaf.models.ReturnItem;
import com.mohammadkalaf.models.ReturnRequest;
import com.mohammadkalaf.utils.DatabaseConnection;

import java.sql.*;

public class ReturnsDAO {

    // Processes a return request by inserting the parent record, inserting the child item records,
    // and updating the original order's status to reflect the return. Rolls back entirely upon failure.
    public boolean submitReturnRequest(ReturnRequest request) {
        String insertReturnSql = "INSERT INTO returns(order_id, reason, details, return_status) VALUES(?, ?, ?, ?)";
        String insertReturnItemSql = "INSERT INTO return_items(return_id, order_detail_id, return_quantity) VALUES(?, ?, ?)";
        String updateOrderStatusSql = "UPDATE orders SET status = 'Returned' WHERE order_id = ?";

        Connection conn = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false); // Begin transaction

            // 1. Insert the parent Return record
            try (PreparedStatement returnStmt = conn.prepareStatement(insertReturnSql, Statement.RETURN_GENERATED_KEYS)) {
                returnStmt.setInt(1, request.getOrderId());
                returnStmt.setString(2, request.getReason());
                returnStmt.setString(3, request.getDetails());
                returnStmt.setString(4, request.getReturnStatus());

                returnStmt.executeUpdate();

                // Retrieve the generated return_id
                ResultSet generatedKeys = returnStmt.getGeneratedKeys();
                int newReturnId;
                if (generatedKeys.next()) {
                    newReturnId = generatedKeys.getInt(1);
                    request.setReturnId(newReturnId);
                } else {
                    throw new SQLException("Return request creation failed, no ID obtained.");
                }

                // 2. Insert all specific items affected by this return
                try (PreparedStatement itemStmt = conn.prepareStatement(insertReturnItemSql)) {
                    for (ReturnItem item : request.getReturnedItems()) {
                        itemStmt.setInt(1, newReturnId);
                        itemStmt.setInt(2, item.getOrderDetailId());
                        itemStmt.setInt(3, item.getReturnQuantity());
                        itemStmt.addBatch();
                    }
                    itemStmt.executeBatch();
                }

                // 3. Update the overarching Order status to 'Returned'
                try (PreparedStatement updateOrderStmt = conn.prepareStatement(updateOrderStatusSql)) {
                    updateOrderStmt.setInt(1, request.getOrderId());
                    updateOrderStmt.executeUpdate();
                }
            }

            // Commit all changes if execution reaches this point successfully
            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Return transaction failed. Executing rollback. Error: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Rollback failed: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Failed to close connection: " + e.getMessage());
                }
            }
        }
    }
}