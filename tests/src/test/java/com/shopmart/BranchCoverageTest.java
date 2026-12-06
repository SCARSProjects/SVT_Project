package com.shopmart;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("White-Box: Branch Coverage Testing")
class BranchCoverageTest {

    @Test
    @DisplayName("PriceUtils.formatPrice covers finite, NaN, Infinity, and negative branches")
    void testFormatPriceBranches() {
        assertEquals("৳1,250", PriceUtils.formatPrice(1250));
        assertThrows(IllegalArgumentException.class, () -> PriceUtils.formatPrice(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> PriceUtils.formatPrice(Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> PriceUtils.formatPrice(-1));
    }

    @Test
    @DisplayName("PriceUtils.discountPercent covers null, zero, negative, equal, and valid branches")
    void testDiscountPercentBranches() {
        assertNull(PriceUtils.discountPercent(100, null));
        assertNull(PriceUtils.discountPercent(100, 0.0));
        assertNull(PriceUtils.discountPercent(100, -50.0));
        assertNull(PriceUtils.discountPercent(100, 100.0));
        assertNull(PriceUtils.discountPercent(150, 100.0));
        assertEquals(25, PriceUtils.discountPercent(75, 100.0));
    }

    @Test
    @DisplayName("AuthUtils covers null, empty, and valid branches across all methods")
    void testAuthUtilsBranches() {
        assertThrows(IllegalArgumentException.class, () -> AuthUtils.normalizeEmail(null));
        assertEquals("user@test.com", AuthUtils.normalizeEmail(" USER@Test.Com "));

        assertFalse(AuthUtils.validatePasswordLength(null));
        assertFalse(AuthUtils.validatePasswordLength("123"));
        assertTrue(AuthUtils.validatePasswordLength("123456"));

        assertThrows(IllegalArgumentException.class, () -> AuthUtils.hashPassword(null));
        assertThrows(IllegalArgumentException.class, () -> AuthUtils.hashPassword(""));
        String hash = AuthUtils.hashPassword("secret123");

        assertFalse(AuthUtils.verifyPassword(null, hash));
        assertFalse(AuthUtils.verifyPassword("secret123", null));
        assertFalse(AuthUtils.verifyPassword("secret123", ""));
        assertFalse(AuthUtils.verifyPassword("wrong", hash));
        assertTrue(AuthUtils.verifyPassword("secret123", hash));
    }

    @Test
    @DisplayName("AuthUtils.validateRegistration covers all blank, format, length, and OK branches")
    void testValidateRegistrationBranches() {
        assertEquals("All fields are required.", AuthUtils.validateRegistration(null, "a@b.com", "123456"));
        assertEquals("All fields are required.", AuthUtils.validateRegistration("   ", "a@b.com", "123456"));
        assertEquals("All fields are required.", AuthUtils.validateRegistration("Ali", null, "123456"));
        assertEquals("All fields are required.", AuthUtils.validateRegistration("Ali", "   ", "123456"));
        assertEquals("All fields are required.", AuthUtils.validateRegistration("Ali", "a@b.com", null));
        assertEquals("All fields are required.", AuthUtils.validateRegistration("Ali", "a@b.com", "   "));
        assertEquals("Invalid email format.", AuthUtils.validateRegistration("Ali", "invalid-email", "123456"));
        assertEquals("Password must be at least 6 characters.", AuthUtils.validateRegistration("Ali", "a@b.com", "123"));
        assertEquals("OK", AuthUtils.validateRegistration("Ali", "a@b.com", "123456"));
    }

    @Test
    @DisplayName("CartItem constructor and keyFor cover all validation and variant branches")
    void testCartItemBranches() {
        assertThrows(IllegalArgumentException.class, () -> new CartItem(null, "Name", 10, 5, null));
        assertThrows(IllegalArgumentException.class, () -> new CartItem("  ", "Name", 10, 5, null));
        assertThrows(IllegalArgumentException.class, () -> new CartItem("p1", null, 10, 5, null));
        assertThrows(IllegalArgumentException.class, () -> new CartItem("p1", "  ", 10, 5, null));
        assertThrows(IllegalArgumentException.class, () -> new CartItem("p1", "Name", Double.NaN, 5, null));
        assertThrows(IllegalArgumentException.class, () -> new CartItem("p1", "Name", -1, 5, null));
        assertThrows(IllegalArgumentException.class, () -> new CartItem("p1", "Name", 10, -1, null));

        CartItem noVariants = new CartItem("p1", "Item", 100, 5, Collections.emptyList());
        assertEquals("p1", noVariants.getKey());
        assertEquals("p1", noVariants.getId());
        assertEquals("p1", noVariants.getProductId());
        assertEquals("Item", noVariants.getName());
        assertEquals(5, noVariants.getStock());
        assertTrue(noVariants.getVariantIds().isEmpty());

        CartItem withVariants = new CartItem("p1", "Item", 100, 5, List.of("XL", "Red"));
        assertEquals("p1::Red,XL", withVariants.getKey());
        assertEquals(2, withVariants.getVariantIds().size());
    }

    @Test
    @DisplayName("CartStore covers all state, null, stock, update, remove, and checkout branches")
    void testCartStoreBranches() {
        CartStore cart = new CartStore();

        assertThrows(IllegalStateException.class, cart::checkout);
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(null, 1));

        cart.addItem(new CartItem("zero", "Out of stock", 100, 0, null), 2);
        assertEquals(CartStore.State.EMPTY, cart.getState());

        cart.addItem(new CartItem("p1", "Watch", 100, 5, null), 0);
        assertEquals(CartStore.State.EMPTY, cart.getState());

        cart.addItem(new CartItem("p1", "Watch", 100, 5, null), 2);
        cart.addItem(new CartItem("p2", "Band", 50, 5, null), 1);
        assertEquals(CartStore.State.ACTIVE, cart.getState());

        cart.updateQuantity("non-existent", 3);
        assertEquals(3, cart.totalItems());

        cart.removeItem("p1");
        assertEquals(CartStore.State.ACTIVE, cart.getState());

        cart.checkout();
        assertEquals(CartStore.State.CHECKED_OUT, cart.getState());

        assertThrows(IllegalStateException.class, () -> cart.addItem(new CartItem("p3", "Cap", 20, 5, null), 1));
        assertThrows(IllegalStateException.class, () -> cart.removeItem("p2"));
        assertThrows(IllegalStateException.class, cart::checkout);
    }
}
