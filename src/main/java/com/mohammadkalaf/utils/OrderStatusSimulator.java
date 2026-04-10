package com.mohammadkalaf.utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class OrderStatusSimulator {

    // Utilizes a daemon thread pool to run background tasks without preventing the application from closing.
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1, r -> {
        Thread t = new Thread(r);
        t.setDaemon(true);
        return t;
    });

    // Starts the background simulation.
    // This should be called exactly once when your JavaFX application launches (in App.java or your Main class).
    public void startSimulation() {
        Runnable statusUpdaterTask = () -> {
            // Transactional update: Moves 'Processing' to 'Shipped', and 'Shipped' to 'Delivered'
            String shipOrdersSql = "UPDATE orders SET status = 'Shipped' WHERE status = 'Processing'";
            String deliverOrdersSql = "UPDATE orders SET status = 'Delivered' WHERE status = 'Shipped'";

            try (Connection conn = DatabaseConnection.getInstance().getConnection()) {

                try (PreparedStatement shipStmt = conn.prepareStatement(shipOrdersSql)) {
                    int shippedCount = shipStmt.executeUpdate();
                    if (shippedCount > 0) System.out.println("[System Timer] " + shippedCount + " orders updated to 'Shipped'.");
                }

                try (PreparedStatement deliverStmt = conn.prepareStatement(deliverOrdersSql)) {
                    int deliveredCount = deliverStmt.executeUpdate();
                    if (deliveredCount > 0) System.out.println("[System Timer] " + deliveredCount + " orders updated to 'Delivered'.");
                }

            } catch (SQLException e) {
                System.err.println("[System Timer Error] Failed to update order statuses: " + e.getMessage());
            }
        };

        // Executes the updater task every 60 seconds automatically.
        scheduler.scheduleAtFixedRate(statusUpdaterTask, 60, 60, TimeUnit.SECONDS);
        System.out.println("Multithreaded Order Status Simulator initialized.");
    }

    // Gracefully shuts down the background thread when the application closes.
    public void stopSimulation() {
        scheduler.shutdown();
    }
}