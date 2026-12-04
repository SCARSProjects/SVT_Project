package com.shopmart;

public final class PriceUtils {
    private PriceUtils() {
    }

    public static String formatPrice(double value) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException("Price must be finite and non-negative");
        }
        return "\u09f3" + value;
    }
}
