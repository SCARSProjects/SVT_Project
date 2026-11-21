package com.shopmart.shahriyar;

import com.shopmart.AuthUtils;
import com.shopmart.CartItem;
import com.shopmart.CartStore;
import com.shopmart.PriceUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Shahriyar: Unit Testing (Business Logic)")
class UnitBusinessLogicTest {

    private CartStore cart;

    @BeforeEach
    void setUp() {
        cart = new CartStore();
    }

    @Test
    @DisplayName("Format standard, zero, and large prices in BDT")
    void testFormatPrice() {
        assertEquals("৳1,500", PriceUtils.formatPrice(1500));
        assertEquals("৳0", PriceUtils.formatPrice(0));
        assertEquals("৳250,000", PriceUtils.formatPrice(250000));
        assertEquals("৳499", PriceUtils.formatPrice(499.99));
    }

    @Test
    @DisplayName("Calculate valid discount percentage and rounding")
    void testDiscountPercent() {
        assertEquals(20, PriceUtils.discountPercent(800, 1000.0));
        assertEquals(33, PriceUtils.discountPercent(200, 300.0));
        assertNull(PriceUtils.discountPercent(1000, 1000.0));
        assertNull(PriceUtils.discountPercent(1200, 1000.0));
        assertNull(PriceUtils.discountPercent(500, null));
        assertNull(PriceUtils.discountPercent(500, 0.0));
    }

    @Test
    @DisplayName("BCrypt password hashing and verification")
    void testBcryptHashAndVerify() {
        String raw = "mySecretPassword123";
        String hashed = AuthUtils.hashPassword(raw);

        assertTrue(hashed.startsWith("$2a$") || hashed.startsWith("$2b$"));
        assertTrue(AuthUtils.verifyPassword(raw, hashed));
        assertFalse(AuthUtils.verifyPassword("wrongPassword", hashed));
    }

    @Test
    @DisplayName("Cart starts empty with zero items and zero total")
    void testEmptyCartInitialState() {
        assertEquals(0, cart.totalItems());
        assertEquals(0.0, cart.totalPrice(), 0.001);
        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    @DisplayName("Add single item and aggregate duplicate items")
    void testAddAndAggregateItems() {
        CartItem item1 = new CartItem("prod-1", "Earbuds", 1490.0, 10, null);
        cart.addItem(item1, 2);

        assertEquals(2, cart.totalItems());
        assertEquals(2980.0, cart.totalPrice(), 0.001);

        CartItem item2 = new CartItem("prod-1", "Earbuds", 1490.0, 10, null);
        cart.addItem(item2, 3);

        assertEquals(5, cart.totalItems());
        assertEquals(7450.0, cart.totalPrice(), 0.001);
        assertEquals(1, cart.getItems().size());
    }

    @Test
    @DisplayName("Remove item and clear cart")
    void testRemoveAndClearCart() {
        cart.addItem(new CartItem("p1", "Item 1", 100.0, 10, null), 1);
        cart.addItem(new CartItem("p2", "Item 2", 200.0, 10, null), 2);

        cart.removeItem("p1");
        assertEquals(1, cart.getItems().size());
        assertEquals(2, cart.totalItems());
        assertEquals(400.0, cart.totalPrice(), 0.001);

        cart.clear();
        assertEquals(0, cart.totalItems());
        assertEquals(0.0, cart.totalPrice(), 0.001);
    }

    @Test
    @DisplayName("Variant keys isolate same product with different options")
    void testVariantKeyIsolation() {
        CartItem redM = new CartItem("shirt-1", "Shirt", 800.0, 10, List.of("red", "M"));
        CartItem blueM = new CartItem("shirt-1", "Shirt", 800.0, 10, List.of("M", "blue"));

        cart.addItem(redM, 1);
        cart.addItem(blueM, 2);

        assertEquals(2, cart.getItems().size());
        assertEquals(3, cart.totalItems());
        assertEquals(2400.0, cart.totalPrice(), 0.001);
    }
}
