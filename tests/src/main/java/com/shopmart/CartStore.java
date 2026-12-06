package com.shopmart;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CartStore {
    public enum State {
        EMPTY,
        ACTIVE,
        CHECKED_OUT
    }

    private final Map<String, Integer> quantities = new LinkedHashMap<>();
    private final Map<String, CartItem> itemsByVariant = new LinkedHashMap<>();
    private State state = State.EMPTY;

    public State getState() {
        return state;
    }

    public void addItem(CartItem item, int quantity) {
        if (state == State.CHECKED_OUT) {
            throw new IllegalStateException("Cannot add items after checkout");
        }
        if (item == null) {
            throw new IllegalArgumentException("Item must not be null");
        }
        if (quantity < 0) {
            quantity = 0;
        }
        if (quantity == 0) {
            if (quantities.isEmpty()) {
                state = State.EMPTY;
            }
            return;
        }
        int storedQuantity = Math.min(quantity, item.getStock());
        String key = item.variantKey();
        int mergedQuantity = quantities.getOrDefault(key, 0) + storedQuantity;
        quantities.put(key, Math.min(mergedQuantity, item.getStock()));
        itemsByVariant.put(key, item);
        state = State.ACTIVE;
    }

    public void removeItem(String itemId) {
        if (state == State.CHECKED_OUT) {
            throw new IllegalStateException("Cannot modify a checked-out cart");
        }
        quantities.keySet().removeIf(key -> key.startsWith(itemId + "|") || key.equals(itemId));
        itemsByVariant.keySet().removeIf(key -> key.startsWith(itemId + "|") || key.equals(itemId));
        state = quantities.isEmpty() ? State.EMPTY : State.ACTIVE;
    }

    public void checkout() {
        if (state == State.EMPTY) {
            throw new IllegalStateException("Cannot checkout an empty cart");
        }
        if (state == State.CHECKED_OUT) {
            throw new IllegalStateException("Cart is already checked out");
        }
        state = State.CHECKED_OUT;
    }

    public void updateQuantity(String itemId, int requestedQuantity) {
        if (state == State.CHECKED_OUT) {
            throw new IllegalStateException("Cannot modify a checked-out cart");
        }
        String key = itemsByVariant.keySet().stream()
                .filter(candidate -> candidate.startsWith(itemId + "|") || candidate.equals(itemId))
                .findFirst()
                .orElse(null);
        if (key == null) {
            throw new IllegalArgumentException("Cart item not found");
        }
        CartItem item = itemsByVariant.get(key);
        int quantity = Math.max(1, Math.min(requestedQuantity, item.getStock()));
        quantities.put(key, quantity);
    }

    public int totalItems() {
        return quantities.values().stream().mapToInt(Integer::intValue).sum();
    }

    public double totalPrice() {
        return quantities.entrySet().stream()
                .mapToDouble(entry -> itemsByVariant.get(entry.getKey()).getPrice() * entry.getValue())
                .sum();
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(itemsByVariant.values());
    }

    public void clear() {
        if (state == State.CHECKED_OUT) {
            throw new IllegalStateException("Cannot modify a checked-out cart");
        }
        quantities.clear();
        itemsByVariant.clear();
        state = State.EMPTY;
    }
}
