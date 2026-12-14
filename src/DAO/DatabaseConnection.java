package DAO;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * Manages JDBC connections to the MySQL inventory database.
 * Connection parameters can be overridden with DB_URL, DB_USER, and DB_PASSWORD environment variables.
 */
public class DatabaseConnection {
    private static final String URL = getEnvOrDefault(
            "DB_URL",
            "jdbc:mysql://localhost:3306/inventory_db?connectTimeout=1500&socketTimeout=3000"
    );
    private static final String USER = getEnvOrDefault("DB_USER", "root");
    private static final String PASSWORD = getEnvOrDefault("DB_PASSWORD", "");

    private static String getEnvOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        return (value != null && !value.trim().isEmpty()) ? value.trim() : fallback;
    }

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            DriverManager.setLoginTimeout(2);
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null;
        } catch (Exception e) {
            return false;
        }
    }
}
