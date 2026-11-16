package com.shopmart;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Price formatting and discount calculation utilities mirroring src/lib/utils.ts.
 */
public final class PriceUtils {

    private PriceUtils() {}

    /**
     * Formats a numeric price with the Bangladeshi Taka currency symbol (৳)
     * and Indian/Bangladeshi comma grouping.
     */
    public static String formatPrice(double value) {
        if (value < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.of("en", "IN"));
        nf.setMaximumFractionDigits(0);
        return "৳" + nf.format((long) value);
    }

    /**
     * Calculates rounded discount percentage when compareAt > price.
     * Returns null if compareAt is null, <= 0, or <= price.
     */
    public static Integer discountPercent(double price, Double compareAt) {
        if (compareAt == null || compareAt <= 0 || compareAt <= price) {
            return null;
        }
        return (int) Math.round(((compareAt - price) / compareAt) * 100.0);
    }
}
