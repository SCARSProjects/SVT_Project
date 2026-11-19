package com.shopmart;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * In-memory shopping cart state store mirroring src/lib/cart-store.ts.
 */
public class CartStore {

    public enum State {
        EMPTY,
        ACTIVE,
        CHECKED_OUT
    }

    private final List<CartItem> items = new ArrayList<>();
    private State state = State.EMPTY;

    public void addItem(CartItem item, int qty) {
        if (item.getStock() == 0 || qty <= 0) {
            return;
        }
        for (CartItem existing : items) {
            if (existing.getKey().equals(item.getKey())) {
                existing.setQuantity(Math.min(existing.getQuantity() + qty, existing.getStock()));
                this.state = State.ACTIVE;
                return;
            }
        }
        item.setQuantity(Math.min(qty, item.getStock()));
        items.add(item);
        this.state = State.ACTIVE;
    }

    public void removeItem(String key) {
        items.removeIf(i -> i.getKey().equals(key));
        if (items.isEmpty()) {
            this.state = State.EMPTY;
        }
    }

    public void updateQuantity(String key, int qty) {
        for (CartItem item : items) {
            if (item.getKey().equals(key)) {
                int clamped = Math.max(1, Math.min(qty, item.getStock()));
                item.setQuantity(clamped);
                return;
            }
        }
    }

    public void clear() {
        items.clear();
        this.state = State.EMPTY;
    }

    public void checkout() {
        if (this.state != State.ACTIVE || items.isEmpty()) {
            throw new IllegalStateException("Cannot checkout an empty cart.");
        }
        items.clear();
        this.state = State.CHECKED_OUT;
    }

    public int totalItems() {
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }

    public double totalPrice() {
        return items.stream().mapToDouble(i -> i.getQuantity() * i.getPrice()).sum();
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public State getState() {
        return state;
    }
}
