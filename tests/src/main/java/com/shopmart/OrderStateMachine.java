package com.shopmart;

public class OrderStateMachine {
    public enum Status {
        PENDING,
        PROCESSING,
        SHIPPED,
        DELIVERED,
        CANCELLED
    }

    private Status currentStatus = Status.PENDING;

    public Status getCurrentStatus() {
        return currentStatus;
    }

    public void transitionTo(Status nextStatus) {
        if (nextStatus == null) {
            throw new IllegalArgumentException("Status must not be null");
        }

        switch (currentStatus) {
            case PENDING:
                if (nextStatus != Status.PROCESSING && nextStatus != Status.CANCELLED) {
                    throw new IllegalStateException("Invalid transition from PENDING");
                }
                break;
            case PROCESSING:
                if (nextStatus != Status.SHIPPED && nextStatus != Status.CANCELLED) {
                    throw new IllegalStateException("Invalid transition from PROCESSING");
                }
                break;
            case SHIPPED:
                if (nextStatus != Status.DELIVERED) {
                    throw new IllegalStateException("Invalid transition from SHIPPED");
                }
                break;
            case DELIVERED:
            case CANCELLED:
                throw new IllegalStateException("Terminal status cannot transition");
            default:
                throw new IllegalStateException("Unknown order status");
        }

        currentStatus = nextStatus;
    }
}
