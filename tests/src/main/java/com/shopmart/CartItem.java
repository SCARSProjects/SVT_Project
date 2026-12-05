package com.shopmart;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CartItem {
    private final String key;
    private final String productId;
    private final String name;
    private final double price;
    private int quantity;
    private final int stock;
    private final List<String> variantIds;

    public CartItem(String productId, String name, double price, int stock, List<String> variantIds) {
        if (productId == null || productId.isBlank()) {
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
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.variantIds = variantIds != null ? new ArrayList<>(variantIds) : new ArrayList<>();
        this.key = keyFor(productId, this.variantIds);
        this.quantity = 1;
    }

    public static String keyFor(String productId, List<String> variantIds) {
        if (variantIds == null || variantIds.isEmpty()) {
            return productId;
        }
        List<String> sorted = new ArrayList<>(variantIds);
        Collections.sort(sorted);
        return productId + "::" + String.join(",", sorted);
    }

    public String getKey() { return key; }
    public String getId() { return productId; }
    public String getProductId() { return productId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public int getStock() { return stock; }
    public List<String> getVariantIds() { return Collections.unmodifiableList(variantIds); }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
