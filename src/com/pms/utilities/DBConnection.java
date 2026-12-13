package com.pms.utilities;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility Class: DBConnection
 * Demonstrates: JDBC Architecture & Connection Management (Course Syllabus Unit 17-18)
 * - Loading MySQL JDBC Driver
 * - Establishing Connection via DriverManager
 * - Centralized connection parameters
 */
public class DBConnection {

    // Database Connection Parameters
    private static final String URL = "jdbc:mysql://localhost:3306/pms_database?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";

    // =========================================================================
    // IMPORTANT: REPLACE THE PLACEHOLDER BELOW WITH YOUR ACTUAL MYSQL PASSWORD!
    // Example: private static final String PASSWORD = "root"; 
    // or: private static final String PASSWORD = "password123";
    // =========================================================================
    private static final String PASSWORD = "your sql password";

    // Static block to load MySQL JDBC Driver when class is loaded
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] MySQL JDBC Driver not found in classpath!");
            System.err.println("Ensure mysql-connector-j jar is present in the lib folder and added to project build path.");
            e.printStackTrace();
        }
    }

    /**
     * Private constructor to prevent instantiation (Utility Class pattern)
     */
    private DBConnection() {
    }

    /**
     * Obtains a new database connection from DriverManager
     * @return Connection object
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Helper method to test database connectivity
     * @return true if connection succeeds, false otherwise
     */
    public static boolean testConnection() {
        try (Connection con = getConnection()) {
            return con != null && !con.isClosed();
        } catch (SQLException e) {
            System.err.println("[Connection Test Failed]: " + e.getMessage());
            return false;
        }
    }
}
