package com.mohammadkalaf.dao;

import com.mohammadkalaf.models.Product;
import com.mohammadkalaf.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public void addProduct(Product product) {
        String sql = "INSERT INTO products(name, price, colour, available_quantity) VALUES(?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, product.getName());
            pstmt.setDouble(2, product.getPrice());
            pstmt.setString(3, product.getColour());
            pstmt.setInt(4, product.getAvailableQuantity());

            pstmt.executeUpdate();
            System.out.println("Product inserted successfully.");

        } catch (SQLException e) {
            System.err.println("Database insertion failed for Product: " + e.getMessage());
        }
    }

    // Retrieves the complete product catalog.
    // Primarily utilized to populate the JavaFX TableView components.
    public List<Product> getAllProducts() {
        List<Product> productList = new ArrayList<>();
        String sql = "SELECT * FROM products";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Product product = new Product(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getString("colour"),
                        rs.getInt("available_quantity"),
                        rs.getString("category")
                );
                productList.add(product);
            }
        } catch (SQLException e) {
            System.err.println("Failed to retrieve products from the database: " + e.getMessage());
        }
        return productList;
    }

    /**
     * Decreases the available_quantity of a product after a successful order.
     */
    public void updateInventoryAfterSale(int productId, int quantityPurchased) {
        // SQL query to safely decrement the stock
        String sql = "UPDATE products SET available_quantity = available_quantity - ? WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, quantityPurchased);
            pstmt.setInt(2, productId);

            pstmt.executeUpdate();
            System.out.println("Inventory successfully updated for Product ID: " + productId);

        } catch (SQLException e) {
            System.err.println("Inventory update failed for product ID " + productId + ": " + e.getMessage());
        }
    }

    // Deducts stock following a successful transaction.
    // Input validation must be handled prior to invoking this method to ensure sufficient stock exists.
    public void updateInventory(int productId, int quantityPurchased) {
        String sql = "UPDATE products SET available_quantity = available_quantity - ? WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, quantityPurchased);
            pstmt.setInt(2, productId);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Inventory update failed for product ID " + productId + ": " + e.getMessage());
        }
    }

    // Retrieves a single product by its ID.
    // Essential for verifying available_quantity before processing a checkout transaction.
    public Product getProductById(int productId) {
        String sql = "SELECT * FROM products WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, productId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Product(
                            rs.getInt("product_id"),
                            rs.getString("name"),
                            rs.getDouble("price"),
                            rs.getString("colour"),
                            rs.getInt("available_quantity"),
                            rs.getString("category")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to fetch product ID " + productId + ": " + e.getMessage());
        }
        return null; // Return null if the product does not exist
    }
}