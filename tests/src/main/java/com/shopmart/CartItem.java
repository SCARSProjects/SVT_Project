package com.shopmart;

public class CartItem {
    private final String id;
    private final String name;
    private final double price;
    private final int stock;

    public CartItem(String id, String name, double price, int stock, String imageUrl) {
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
    }

    public String getId() {
        return id;
    }
}
