package com.mohammadkalaf.dao;

import com.mohammadkalaf.models.Order;
import com.mohammadkalaf.models.OrderDetails;
import com.mohammadkalaf.utils.DatabaseConnection;
import com.mohammadkalaf.utils.InvoiceGenerator;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    // Processes a complete order transaction: inserts the main order, retrieves the generated ID,
    // and inserts all associated line items. Will roll back entirely if any step fails.
    public boolean placeOrder(Order order) {
        String insertOrderSql = "INSERT INTO orders(order_number, customer_id, date, status, total_order_price) VALUES(?, ?, ?, ?, ?)";
        String insertDetailsSql = "INSERT INTO order_details(order_id, product_id, product_name, unit_price, quantity) VALUES(?, ?, ?, ?, ?)";

        Connection conn = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();

            // Disable auto-commit to begin the transaction block
            conn.setAutoCommit(false);

            // Insert the main Order record
            try (PreparedStatement orderStmt = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                orderStmt.setString(1, order.getOrderNumber());
                // Use the numerical ID from the Order object
                orderStmt.setInt(2, order.getCustomerId());
                orderStmt.setString(3, order.getDate());
                orderStmt.setString(4, order.getStatus());
                orderStmt.setDouble(5, order.getTotalOrderPrice());

                orderStmt.executeUpdate();

                ResultSet generatedKeys = orderStmt.getGeneratedKeys();
                int newOrderId;
                if (generatedKeys.next()) {
                    newOrderId = generatedKeys.getInt(1);
                    order.setOrderId(newOrderId);
                } else {
                    throw new SQLException("Order creation failed, no ID obtained.");
                }

                // Insert all associated OrderDetails (line items)
                try (PreparedStatement detailsStmt = conn.prepareStatement(insertDetailsSql)) {
                    for (OrderDetails item : order.getLineItems()) {
                        detailsStmt.setInt(1, newOrderId);
                        detailsStmt.setInt(2, item.getProductId());
                        detailsStmt.setString(3, item.getProductName());
                        detailsStmt.setDouble(4, item.getUnitPrice());
                        detailsStmt.setInt(5, item.getQuantity());
                        detailsStmt.addBatch();
                    }
                    detailsStmt.executeBatch();
                }
            }

            conn.commit();
            InvoiceGenerator.generateOrderInvoice(order);
            return true;

        } catch (SQLException e) {
            System.err.println("Transaction failed. Executing rollback. Error: " + e.getMessage());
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

    public void updateOrderStatus(int orderId, String newStatus) {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus);
            pstmt.setInt(2, orderId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to update order status: " + e.getMessage());
        }
    }

    public List<Order> getAllOrders() {
        return fetchOrders("SELECT " +
                "o.order_id, " +
                "o.order_number, " +
                "o.customer_id, " +
                "u.first_name, " +
                "u.last_name, " +
                "o.date, " +
                "o.status, " +
                "o.total_order_price " +
                "FROM orders o " +
                "JOIN customers c ON o.customer_id = c.customer_id " +
                "JOIN users u ON c.customer_id = u.user_id;");
    }

    public List<Order> getOrdersByCustomerId(int customerId) {
        return fetchOrders("SELECT o.*, u.first_name, u.last_name " +
                "FROM orders o " +
                "JOIN customers c ON o.customer_id = c.customer_id " +
                "JOIN users u ON c.customer_id = u.user_id " +
                "WHERE o.customer_id = " + customerId);
    }

    private List<Order> fetchOrders(String sql) {
        List<Order> orderList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // Concatenate the first and last name from the joined user table
                String fullName = rs.getString("first_name") + " " + rs.getString("last_name");

                Order order = new Order(
                        rs.getInt("order_id"),
                        rs.getString("order_number"),
                        fullName,
                        rs.getInt("customer_id"),
                        rs.getString("date"),
                        rs.getString("status"),
                        rs.getDouble("total_order_price")
                );
                orderList.add(order);
            }
        } catch (SQLException e) {
            System.err.println("Failed to retrieve orders: " + e.getMessage());
        }
        return orderList;
    }

    /**
     * Deletes a specific line item from the order_details table.
     * * @param orderDetailId The primary key of the record to remove.
     * @return true if the deletion was successful, false otherwise.
     */
    public boolean deleteOrderLineItem(int orderDetailId) {
        String sql = "DELETE FROM order_details WHERE order_detail_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderDetailId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Failed to delete order line item: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all line items associated with a specific order ID from the database.
     * * @param orderId The database primary key of the parent order.
     * @return A list of OrderDetails objects found in the order_details table.
     */
    public List<OrderDetails> getOrderLineItems(int orderId) {
        List<OrderDetails> items = new ArrayList<>();
        String sql = "SELECT * FROM order_details WHERE order_id = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new OrderDetails(
                            rs.getInt("order_detail_id"),
                            rs.getInt("order_id"),
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getDouble("unit_price"),
                            rs.getInt("quantity")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to fetch order line items: " + e.getMessage());
        }
        return items;
    }
}