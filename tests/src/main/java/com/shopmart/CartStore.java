package com.shopmart;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CartStore {
    public enum State {
        EMPTY,
        ACTIVE,
        CHECKED_OUT
    }

    private final List<CartItem> items = new ArrayList<>();
    private State state = State.EMPTY;

    public State getState() {
        return state;
    }

    public void addItem(CartItem item, int qty) {
        if (state == State.CHECKED_OUT) {
            throw new IllegalStateException("Cannot add items after checkout");
        }
        if (item == null) {
            throw new IllegalArgumentException("Item must not be null");
        }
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
        if (state == State.CHECKED_OUT) {
            throw new IllegalStateException("Cannot modify a checked-out cart");
        }
        items.removeIf(i -> i.getKey().equals(key));
        this.state = items.isEmpty() ? State.EMPTY : State.ACTIVE;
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
        if (state != State.ACTIVE || items.isEmpty()) {
            throw new IllegalStateException("Cannot checkout an empty cart");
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
}
