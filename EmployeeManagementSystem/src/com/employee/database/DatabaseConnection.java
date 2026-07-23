package com.employee.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Use your actual database name here (employee_db is the expected schema)
    private static final String URL = "jdbc string";
    private static final String USER = "root";
    private static final String PASSWORD = "pass123"; // Change this!

    // Store last error message for UI to display
    private static String lastError = null;

    public static Connection getConnection() {
        Connection conn = null;
        lastError = null;
        try {
            // Debug: show the URL being used at runtime
            System.out.println("Connecting to: " + URL);

            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database connected successfully!");
        } catch (ClassNotFoundException e) {
            lastError = "MySQL JDBC Driver not found. Please add Connector/J to the classpath/module-path.";
            System.err.println(lastError);
            // Do not print full stack in normal UI flow
        } catch (SQLException e) {
            lastError = "Connection failed: " + e.getMessage();
            System.err.println(lastError);
            // Optionally print stack trace to console for debugging
            e.printStackTrace();
        }
        return conn;
    }

    /** Returns last error message or null if last connection attempt succeeded. */
    public static String getLastError() {
        return lastError;
    }

    /** Sets last error message (for DAOs to report DB errors to UI). */
    public static void setLastError(String msg) {
        lastError = msg;
    }

    // Test the connection
    public static void main(String[] args) {
        Connection conn = getConnection();
        if (conn != null) {
            System.out.println("Connection test successful!");
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Connection test failed: " + getLastError());
        }
    }
}