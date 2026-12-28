package com.employee.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** JDBC configuration is supplied through environment variables, not source code. */
public class DatabaseConnection {
    private static String lastError;

    public static Connection getConnection() throws SQLException {
        lastError = null;
        String url = System.getenv().getOrDefault("EMPLOYEE_DB_URL", "jdbc:mysql://localhost:3306/employee_db");
        String user = System.getenv().getOrDefault("EMPLOYEE_DB_USER", "employee_app");
        String password = System.getenv("EMPLOYEE_DB_PASSWORD");
        if (password == null || password.isBlank()) {
            lastError = "Set EMPLOYEE_DB_PASSWORD before starting the application.";
            throw new SQLException(lastError);
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException e) {
            lastError = "MySQL Connector/J is missing. Run the application using Maven.";
            throw new SQLException(lastError, e);
        } catch (SQLException e) {
            lastError = "Could not connect to MySQL. Check the server, database and credentials.";
            throw new SQLException(lastError, e);
        }
    }

    public static String getLastError() {
        return lastError;
    }

    public static void setLastError(String msg) {
        lastError = msg;
    }

    public static void main(String[] args) {
        try (Connection connection = getConnection()) {
            System.out.println("Database connection successful.");
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + getLastError());
            System.exit(1);
        }
    }
}
