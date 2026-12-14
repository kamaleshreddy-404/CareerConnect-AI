package com.careerconnect.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/careerconnect_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root";

    private static final String URL = resolveEnv("CAREERCONNECT_DB_URL", "DB_URL", DEFAULT_URL);
    private static final String USER = resolveEnv("CAREERCONNECT_DB_USER", "DB_USER", DEFAULT_USER);
    private static final String PASSWORD = resolveEnv("CAREERCONNECT_DB_PASSWORD", "DB_PASSWORD", DEFAULT_PASSWORD);

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[CareerConnect DBConnection] MySQL JDBC Driver not found in classpath: " + e.getMessage());
        }
    }

    private static String resolveEnv(String primary, String secondary, String fallback) {
        String val = System.getenv(primary);
        if (val != null && !val.trim().isEmpty()) return val.trim();
        val = System.getenv(secondary);
        if (val != null && !val.trim().isEmpty()) return val.trim();
        return fallback;
    }

    public static Connection getConnection() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.err.println("[CareerConnect DBConnection] Database Connection Warning: " + e.getMessage());
            System.err.println("[CareerConnect DBConnection] Returning null (Using Mock Fallback Data if DB unreachable)");
        }
        return conn;
    }

    public static boolean isDatabaseConnected() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
