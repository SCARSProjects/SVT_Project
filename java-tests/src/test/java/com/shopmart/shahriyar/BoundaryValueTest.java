package com.shopmart.shahriyar;

import com.shopmart.AuthUtils;
import com.shopmart.CartItem;
import com.shopmart.CartStore;
import com.shopmart.PriceUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Shahriyar: Boundary Value Analysis (BVA)")
class BoundaryValueTest {

    @ParameterizedTest(name = "Password \"{0}\" (len={0}) -> valid={1}")
    @CsvSource({
        "1234, false",
        "12345, false",
        "123456, true",
        "1234567, true"
    })
    @DisplayName("BVA: Minimum password length (boundary = 6)")
    void testPasswordLengthBoundaries(String password, boolean expectedValid) {
        assertEquals(expectedValid, AuthUtils.validatePasswordLength(password));
    }

    @ParameterizedTest(name = "Stock=5, Update qty={0} -> clamped qty={1}")
    @CsvSource({
        "-10, 1",
        "0, 1",
        "1, 1",
        "2, 2",
        "4, 4",
        "5, 5",
        "6, 5",
        "999, 5"
    })
    @DisplayName("BVA: Cart quantity update boundaries (min=1, max=stock=5)")
    void testCartQuantityUpdateBoundaries(int requestedQty, int expectedQty) {
        CartStore cart = new CartStore();
        cart.addItem(new CartItem("prod-1", "Speaker", 1000.0, 5, null), 1);

        cart.updateQuantity("prod-1", requestedQty);
        assertEquals(expectedQty, cart.totalItems());
    }

    @ParameterizedTest(name = "Add qty={0} with stock=3 -> stored qty={1}")
    @CsvSource({
        "0, 0",
        "1, 1",
        "3, 3",
        "4, 3",
        "50, 3"
    })
    @DisplayName("BVA: Cart addItem stock ceiling boundaries")
    void testCartAddStockBoundaries(int requestedQty, int expectedStoredQty) {
        CartStore cart = new CartStore();
        cart.addItem(new CartItem("limited-1", "Limited Item", 500.0, 3, null), requestedQty);
        assertEquals(expectedStoredQty, cart.totalItems());
    }

    @ParameterizedTest(name = "price={0}, compareAt={1} -> hasDiscount={2}")
    @CsvSource({
        "999.0, 1000.0, true",
        "1000.0, 1000.0, false",
        "1001.0, 1000.0, false"
    })
    @DisplayName("BVA: Discount price vs compareAtPrice boundary")
    void testDiscountPriceBoundaries(double price, double compareAt, boolean expectedHasDiscount) {
        Integer discount = PriceUtils.discountPercent(price, compareAt);
        assertEquals(expectedHasDiscount, discount != null);
    }
}
