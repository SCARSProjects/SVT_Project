package com.shopmart;

import java.util.LinkedHashMap;
import java.util.Map;

public class CartStore {
    public enum State {
        EMPTY,
        ACTIVE,
        CHECKED_OUT
    }

    private final Map<String, Integer> quantities = new LinkedHashMap<>();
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
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        quantities.merge(item.getId(), quantity, Integer::sum);
        state = State.ACTIVE;
    }

    public void removeItem(String itemId) {
        if (state == State.CHECKED_OUT) {
            throw new IllegalStateException("Cannot modify a checked-out cart");
        }
        quantities.remove(itemId);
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
}
