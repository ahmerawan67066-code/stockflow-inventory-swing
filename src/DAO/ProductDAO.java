package DAO;

import model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Data Access Object for product inventory and user authentication.
 * Automatically falls back to an in-memory demo dataset when MySQL is unavailable.
 */
public class ProductDAO {
    private static final List<Product> DEMO_STORE = new ArrayList<>();
    private static int nextDemoId = 1;
    private static boolean demoMode = false;

    static {
        seedDemoData();
    }

    private static void seedDemoData() {
        DEMO_STORE.clear();
        nextDemoId = 1;
        DEMO_STORE.add(new Product(nextDemoId++, "HP EliteBook 840 G10", "Electronics", 14, 1299.00, "14-inch business laptop, 16GB RAM, 512GB NVMe SSD"));
        DEMO_STORE.add(new Product(nextDemoId++, "USB-C Braided Cable (2m)", "Accessories", 3, 14.99, "100W fast charging & high-speed data transfer"));
        DEMO_STORE.add(new Product(nextDemoId++, "Logitech MX Master 3S", "Peripherals", 22, 99.50, "Wireless ergonomic mouse with quiet clicks"));
        DEMO_STORE.add(new Product(nextDemoId++, "Keychron K2 Mechanical Keyboard", "Peripherals", 7, 89.00, "Compact 75% wireless keyboard, tactile switches"));
        DEMO_STORE.add(new Product(nextDemoId++, "Dell UltraSharp 27\" 4K Monitor", "Electronics", 0, 549.00, "IPS USB-C hub display with 99% sRGB color"));
        DEMO_STORE.add(new Product(nextDemoId++, "Ergonomic Mesh Office Chair", "Furniture", 11, 279.00, "Adjustable lumbar support and breathable headrest"));
        DEMO_STORE.add(new Product(nextDemoId++, "A4 Copy Paper (500 Sheets)", "Office Supplies", 48, 8.50, "80gsm bright white multipurpose printer paper"));
        DEMO_STORE.add(new Product(nextDemoId++, "Anker 7-in-1 USB-C Hub", "Accessories", 4, 34.99, "HDMI 4K, SD card reader, 100W PD pass-through"));
    }

    public static boolean isDemoMode() {
        return demoMode;
    }

    public static List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                demoMode = true;
                return new ArrayList<>(DEMO_STORE);
            }
            demoMode = false;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, name, category, quantity, price, description FROM products ORDER BY id ASC")) {
                while (rs.next()) {
                    products.add(new Product(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getInt("quantity"),
                            rs.getDouble("price"),
                            rs.getString("description")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading products: " + e.getMessage());
        }
        return products;
    }

    public static Product getProductById(int id) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                demoMode = true;
                for (Product p : DEMO_STORE) {
                    if (p.getId() == id) {
                        return p;
                    }
                }
                return null;
            }
            demoMode = false;
            String sql = "SELECT id, name, category, quantity, price, description FROM products WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return new Product(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("category"),
                                rs.getInt("quantity"),
                                rs.getDouble("price"),
                                rs.getString("description")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching product #" + id + ": " + e.getMessage());
        }
        return null;
    }

    public static boolean addProduct(Product product) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                demoMode = true;
                product.setId(nextDemoId++);
                DEMO_STORE.add(product);
                return true;
            }
            demoMode = false;
            String query = "INSERT INTO products (name, description, quantity, price, category) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, product.getName());
                pstmt.setString(2, product.getDescription());
                pstmt.setInt(3, product.getQuantity());
                pstmt.setDouble(4, product.getPrice());
                pstmt.setString(5, product.getCategory());

                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            product.setId(generatedKeys.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding product: " + e.getMessage());
        }
        return false;
    }

    public static boolean updateProduct(Product product) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                demoMode = true;
                for (int i = 0; i < DEMO_STORE.size(); i++) {
                    if (DEMO_STORE.get(i).getId() == product.getId()) {
                        DEMO_STORE.set(i, product);
                        return true;
                    }
                }
                return false;
            }
            demoMode = false;
            String query = "UPDATE products SET name = ?, description = ?, quantity = ?, price = ?, category = ? WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, product.getName());
                pstmt.setString(2, product.getDescription());
                pstmt.setInt(3, product.getQuantity());
                pstmt.setDouble(4, product.getPrice());
                pstmt.setString(5, product.getCategory());
                pstmt.setInt(6, product.getId());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error updating product: " + e.getMessage());
        }
        return false;
    }

    public static boolean deleteProduct(int id) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                demoMode = true;
                return DEMO_STORE.removeIf(p -> p.getId() == id);
            }
            demoMode = false;
            String query = "DELETE FROM products WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, id);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error deleting product: " + e.getMessage());
        }
        return false;
    }

    public static List<String> getAllCategories() {
        Set<String> categorySet = new LinkedHashSet<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                demoMode = true;
                for (Product p : DEMO_STORE) {
                    if (p.getCategory() != null && !p.getCategory().trim().isEmpty()) {
                        categorySet.add(p.getCategory().trim());
                    }
                }
            } else {
                demoMode = false;
                String query = "SELECT DISTINCT category FROM products WHERE category IS NOT NULL AND category <> '' ORDER BY category";
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(query)) {
                    while (rs.next()) {
                        categorySet.add(rs.getString("category"));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading categories: " + e.getMessage());
        }

        if (categorySet.isEmpty()) {
            Collections.addAll(categorySet, "Accessories", "Electronics", "Furniture", "Office Supplies", "Peripherals");
        }

        List<String> categories = new ArrayList<>();
        categories.add("All Categories");
        List<String> sorted = new ArrayList<>(categorySet);
        Collections.sort(sorted);
        categories.addAll(sorted);
        return categories;
    }

    public static double getTotalStockValue() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                demoMode = true;
                return DEMO_STORE.stream().mapToDouble(Product::getTotalValue).sum();
            }
            demoMode = false;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COALESCE(SUM(quantity * price), 0) AS total FROM products")) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error calculating total stock value: " + e.getMessage());
        }
        return 0;
    }

    public static int getTotalProductsCount() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                demoMode = true;
                return DEMO_STORE.stream().mapToInt(Product::getQuantity).sum();
            }
            demoMode = false;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COALESCE(SUM(quantity), 0) AS total FROM products")) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error calculating total units: " + e.getMessage());
        }
        return 0;
    }

    public static boolean authenticateUser(String username, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                demoMode = true;
                return (username.equals("admin") && password.equals("admin123"))
                        || (username.equals("staff") && password.equals("staff123"));
            }
            demoMode = false;
            String sql = "SELECT id FROM users WHERE username = ? AND password = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                try (ResultSet rs = pstmt.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error authenticating user: " + e.getMessage());
            return (username.equals("admin") && password.equals("admin123"))
                    || (username.equals("staff") && password.equals("staff123"));
        }
    }

    public static String getUserRole(String username) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                return username.equals("admin") ? "Administrator" : "Inventory Staff";
            }
            String sql = "SELECT role FROM users WHERE username = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getString("role");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching user role: " + e.getMessage());
        }
        return "User";
    }
}
