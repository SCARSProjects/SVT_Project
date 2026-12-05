package com.shopmart;

import java.text.NumberFormat;
import java.util.Locale;

public final class PriceUtils {
    private PriceUtils() {
    }

    public static String formatPrice(double value) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException("Price must be finite and non-negative");
        }
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMaximumFractionDigits(0);
        return "\u09f3" + nf.format((long) value);
    }

    public static Integer discountPercent(double price, Double compareAt) {
        if (compareAt == null || compareAt <= 0 || compareAt <= price) {
            return null;
        }
        return (int) Math.round(((compareAt - price) / compareAt) * 100.0);
    }
}
