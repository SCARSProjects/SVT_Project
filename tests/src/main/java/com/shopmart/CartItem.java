package com.shopmart;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CartItem {
    private final String id;
    private final String name;
    private final double price;
    private final int stock;
    private final List<String> options;

    public CartItem(String id, String name, double price, int stock, Object imageOrOptions) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Item id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name must not be blank");
        }
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Price must be non-negative");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock must be non-negative");
        }
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        if (imageOrOptions instanceof List<?> optionValues) {
            List<String> normalizedOptions = new ArrayList<>();
            for (Object optionValue : optionValues) {
                normalizedOptions.add(String.valueOf(optionValue));
            }
            this.options = Collections.unmodifiableList(normalizedOptions);
        } else {
            this.options = Collections.emptyList();
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public List<String> getOptions() {
        return options;
    }

    public String variantKey() {
        return id + "|" + String.join(",", options);
    }
}
