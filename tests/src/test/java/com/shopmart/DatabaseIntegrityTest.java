package com.shopmart;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Database Integrity Testing (SQLite)")
class DatabaseIntegrityTest {

    private Connection conn;

    @BeforeEach
    void connect() throws SQLException {
        Path dbPath = Path.of("..", "data", "shop.db").toAbsolutePath().normalize();
        assertTrue(Files.exists(dbPath), "Database file not found at: " + dbPath);

        conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
    }

    @AfterEach
    void disconnect() throws SQLException {
        if (conn != null && !conn.isClosed()) {
            conn.close();
        }
    }

    @Test
    @DisplayName("All required tables exist in shop.db")
    void testRequiredTablesExist() throws SQLException {
        Set<String> tables = new HashSet<>();
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table';")) {
            while (rs.next()) {
                tables.add(rs.getString("name"));
            }
        }

        assertTrue(tables.contains("users"));
        assertTrue(tables.contains("categories"));
        assertTrue(tables.contains("products"));
        assertTrue(tables.contains("orders"));
        assertTrue(tables.contains("order_items"));
        assertTrue(tables.contains("product_variants"));
    }

    @Test
    @DisplayName("Seeded admin and demo customer accounts exist with valid BCrypt hashes")
    void testSeedUsersAndPasswordHashes() throws SQLException {
        String sql = "SELECT email, role, password FROM users WHERE email IN ('admin@shopmart.test', 'demo@shopmart.test');";
        int found = 0;
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                found++;
                String email = rs.getString("email");
                String role = rs.getString("role");
                String hash = rs.getString("password");

                if ("admin@shopmart.test".equals(email)) {
                    assertEquals("ADMIN", role);
                    assertTrue(BCrypt.checkpw("admin123", hash));
                } else if ("demo@shopmart.test".equals(email)) {
                    assertEquals("CUSTOMER", role);
                    assertTrue(BCrypt.checkpw("demo1234", hash));
                }
            }
        }
        assertEquals(2, found, "Both admin and demo customer seed users must exist.");
    }

    @Test
    @DisplayName("Unique constraint blocks duplicate user email")
    void testUniqueUserEmailConstraint() {
        String sql = "INSERT INTO users (id, name, email, password, role, createdAt) VALUES (?, ?, ?, ?, ?, datetime('now'));";
        assertThrows(SQLException.class, () -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, UUID.randomUUID().toString());
                ps.setString(2, "Duplicate Admin");
                ps.setString(3, "admin@shopmart.test");
                ps.setString(4, "hash");
                ps.setString(5, "CUSTOMER");
                ps.executeUpdate();
            }
        });
    }

    @Test
    @DisplayName("Foreign key constraint blocks orphaned product")
    void testForeignKeyBlocksOrphanedProduct() {
        String sql = "INSERT INTO products (id, name, slug, description, price, stock, images, categoryId, createdAt) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, datetime('now'));";
        assertThrows(SQLException.class, () -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, UUID.randomUUID().toString());
                ps.setString(2, "Orphan Product");
                ps.setString(3, "orphan-" + UUID.randomUUID());
                ps.setString(4, "Test");
                ps.setDouble(5, 100.0);
                ps.setInt(6, 5);
                ps.setString(7, "[]");
                ps.setString(8, "non-existent-category-id");
                ps.executeUpdate();
            }
        });
    }

    @Test
    @DisplayName("Deleting category cascades to child products (ON DELETE CASCADE)")
    void testCategoryCascadeDelete() throws SQLException {
        String catId = "java-test-cat-" + UUID.randomUUID();
        String prodId = "java-test-prod-" + UUID.randomUUID();

        try (PreparedStatement psCat = conn.prepareStatement(
                "INSERT INTO categories (id, name, slug, icon) VALUES (?, ?, ?, ?);")) {
            psCat.setString(1, catId);
            psCat.setString(2, "Java Temp Category " + catId);
            psCat.setString(3, "java-temp-" + catId);
            psCat.setString(4, "Box");
            psCat.executeUpdate();
        }

        try (PreparedStatement psProd = conn.prepareStatement(
                "INSERT INTO products (id, name, slug, description, price, stock, images, categoryId, createdAt) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, datetime('now'));")) {
            psProd.setString(1, prodId);
            psProd.setString(2, "Java Temp Product");
            psProd.setString(3, "java-temp-prod-" + prodId);
            psProd.setString(4, "Desc");
            psProd.setDouble(5, 500.0);
            psProd.setInt(6, 5);
            psProd.setString(7, "[]");
            psProd.setString(8, catId);
            psProd.executeUpdate();
        }

        try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM categories WHERE id = ?;")) {
            psDel.setString(1, catId);
            psDel.executeUpdate();
        }

        try (PreparedStatement psCheck = conn.prepareStatement("SELECT id FROM products WHERE id = ?;")) {
            psCheck.setString(1, prodId);
            try (ResultSet rs = psCheck.executeQuery()) {
                assertFalse(rs.next(), "Product should be deleted via ON DELETE CASCADE.");
            }
        }
    }
}
