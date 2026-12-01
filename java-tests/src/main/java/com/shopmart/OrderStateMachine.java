package com.shopmart;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Order lifecycle state machine for State Transition Testing.
 */
public class OrderStateMachine {

    public enum Status {
        PENDING,
        PROCESSING,
        SHIPPED,
        DELIVERED,
        CANCELLED
    }

    private static final Map<Status, Set<Status>> ALLOWED_TRANSITIONS = new EnumMap<>(Status.class);

    static {
        ALLOWED_TRANSITIONS.put(Status.PENDING, EnumSet.of(Status.PROCESSING, Status.CANCELLED));
        ALLOWED_TRANSITIONS.put(Status.PROCESSING, EnumSet.of(Status.SHIPPED, Status.CANCELLED));
        ALLOWED_TRANSITIONS.put(Status.SHIPPED, EnumSet.of(Status.DELIVERED));
        ALLOWED_TRANSITIONS.put(Status.DELIVERED, EnumSet.noneOf(Status.class));
        ALLOWED_TRANSITIONS.put(Status.CANCELLED, EnumSet.noneOf(Status.class));
    }

    private Status currentStatus;

    public OrderStateMachine() {
        this.currentStatus = Status.PENDING;
    }

    public Status getCurrentStatus() {
        return currentStatus;
    }

    public boolean canTransitionTo(Status nextStatus) {
        return ALLOWED_TRANSITIONS.getOrDefault(currentStatus, EnumSet.noneOf(Status.class)).contains(nextStatus);
    }

    public void transitionTo(Status nextStatus) {
        if (!canTransitionTo(nextStatus)) {
            throw new IllegalStateException(
                "Invalid order status transition: " + currentStatus + " -> " + nextStatus
            );
        }
        this.currentStatus = nextStatus;
    }
}
