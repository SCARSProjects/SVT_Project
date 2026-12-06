package com.shopmart;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("White-Box: Loop and Basis Path Testing")
class LoopAndBasisPathTest {

    @Test
    @DisplayName("Loop 0 iterations: empty cart and empty variants")
    void testZeroIterations() {
        CartStore cart = new CartStore();

        assertEquals(0, cart.totalItems());
        assertEquals(0.0, cart.totalPrice(), 0.001);

        cart.removeItem("missing");
        cart.updateQuantity("missing", 3);
        assertEquals(CartStore.State.EMPTY, cart.getState());

        assertEquals("p1", CartItem.keyFor("p1", Collections.emptyList()));
    }

    @Test
    @DisplayName("Loop 1 iteration: single item and single variant")
    void testOneIteration() {
        CartStore cart = new CartStore();
        cart.addItem(new CartItem("p1", "Mouse", 500.0, 10, List.of("Black")), 2);

        assertEquals(2, cart.totalItems());
        assertEquals(1000.0, cart.totalPrice(), 0.001);

        cart.updateQuantity("p1::Black", 4);
        assertEquals(4, cart.totalItems());
        assertEquals(2000.0, cart.totalPrice(), 0.001);
    }

    @Test
    @DisplayName("Loop multiple iterations: add, update, and remove across first, middle, and last items")
    void testMultipleIterationsAndLoopExitPaths() {
        CartStore cart = new CartStore();
        cart.addItem(new CartItem("p1", "Keyboard", 1000.0, 10, null), 1);
        cart.addItem(new CartItem("p2", "Monitor", 5000.0, 10, null), 2);
        cart.addItem(new CartItem("p3", "Cable", 200.0, 10, null), 3);

        assertEquals(6, cart.totalItems());
        assertEquals(11600.0, cart.totalPrice(), 0.001);

        cart.addItem(new CartItem("p3", "Cable", 200.0, 10, null), 2);
        assertEquals(8, cart.totalItems());
        assertEquals(12000.0, cart.totalPrice(), 0.001);

        cart.updateQuantity("p2", 4);
        assertEquals(10, cart.totalItems());
        assertEquals(22000.0, cart.totalPrice(), 0.001);

        cart.removeItem("p2");
        assertEquals(2, cart.getItems().size());
        assertEquals(6, cart.totalItems());
        assertEquals(2000.0, cart.totalPrice(), 0.001);
    }

    @Test
    @DisplayName("Basis path: unsorted multi-variant lists resolve to the same canonical key")
    void testUnsortedVariantSortingPath() {
        String keyA = CartItem.keyFor("shirt-1", List.of("XL", "Blue", "Cotton"));
        String keyB = CartItem.keyFor("shirt-1", List.of("Cotton", "XL", "Blue"));

        assertEquals("shirt-1::Blue,Cotton,XL", keyA);
        assertEquals(keyA, keyB);

        CartStore cart = new CartStore();
        cart.addItem(new CartItem("shirt-1", "Shirt", 800.0, 10, List.of("XL", "Blue")), 1);
        cart.addItem(new CartItem("shirt-1", "Shirt", 800.0, 10, List.of("Blue", "XL")), 2);

        assertEquals(1, cart.getItems().size());
        assertEquals(3, cart.totalItems());
    }
}
