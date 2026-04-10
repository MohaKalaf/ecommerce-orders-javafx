package com.mohammadkalaf.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    // Utilizes the Singleton design pattern to ensure only one database instance exists.
    // This prevents resource leaks and provides a global, synchronized point of access.
    private static DatabaseConnection instance;
    private Connection connection;

    // Specifies the SQLite database file path. It will be created in the project root.
    private static final String URL = "jdbc:sqlite:orders_system.db";

    // Private constructor prevents direct instantiation from other classes, enforcing the Singleton pattern.
    private DatabaseConnection() throws SQLException {
        this.connection = DriverManager.getConnection(URL);

        // SQLite requires foreign key constraints to be explicitly enabled on each connection.
        // Without this execution, the ON DELETE CASCADE constraints defined in the schema will silently fail.
        try (Statement stmt = this.connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
    }

    // Public accessor method for the Singleton instance.
    // Initializes the connection if it does not exist or has been closed.
    public static DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.getConnection().isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    // Exposes the active SQL Connection for DAOs to execute queries.
    public Connection getConnection() {
        return connection;
    }
}