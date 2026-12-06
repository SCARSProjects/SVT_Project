package com.shopmart;

import java.text.DecimalFormat;

public final class PriceUtils {
    private PriceUtils() {
    }

    public static String formatPrice(double value) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException("Price must be finite and non-negative");
        }
        double displayValue = value == Math.floor(value) ? value : Math.floor(value);
        DecimalFormat format = new DecimalFormat("#,##0");
        return "\u09f3" + format.format(displayValue);
    }

    public static Integer discountPercent(double price, Double compareAtPrice) {
        if (compareAtPrice == null || compareAtPrice <= 0 || price <= 0) {
            return null;
        }
        if (price >= compareAtPrice) {
            return null;
        }
        return (int) Math.round((compareAtPrice - price) / compareAtPrice * 100);
    }

    public static Integer discountPercent(int price, Double compareAtPrice) {
        return discountPercent((double) price, compareAtPrice);
    }
}
