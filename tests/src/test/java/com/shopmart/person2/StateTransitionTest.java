package com.shopmart.person2;

import com.shopmart.CartItem;
import com.shopmart.CartStore;
import com.shopmart.OrderStateMachine;
import com.shopmart.OrderStateMachine.Status;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Person 2 - Suite 4: State Transition Testing
 * Verifies valid and invalid state transitions for OrderStateMachine and CartStore.
 */
@DisplayName("Person 2: State Transition Testing")
class StateTransitionTest {

    @Test
    @DisplayName("Order lifecycle: valid happy-path transitions PENDING -> PROCESSING -> SHIPPED -> DELIVERED")
    void testValidOrderLifecycleTransitions() {
        OrderStateMachine order = new OrderStateMachine();
        assertEquals(Status.PENDING, order.getCurrentStatus());

        order.transitionTo(Status.PROCESSING);
        assertEquals(Status.PROCESSING, order.getCurrentStatus());

        order.transitionTo(Status.SHIPPED);
        assertEquals(Status.SHIPPED, order.getCurrentStatus());

        order.transitionTo(Status.DELIVERED);
        assertEquals(Status.DELIVERED, order.getCurrentStatus());
    }

    @Test
    @DisplayName("Order lifecycle: valid cancellation from PENDING and PROCESSING")
    void testValidOrderCancellations() {
        OrderStateMachine pendingOrder = new OrderStateMachine();
        pendingOrder.transitionTo(Status.CANCELLED);
        assertEquals(Status.CANCELLED, pendingOrder.getCurrentStatus());

        OrderStateMachine processingOrder = new OrderStateMachine();
        processingOrder.transitionTo(Status.PROCESSING);
        processingOrder.transitionTo(Status.CANCELLED);
        assertEquals(Status.CANCELLED, processingOrder.getCurrentStatus());
    }

    @Test
    @DisplayName("Order lifecycle: invalid transitions throw IllegalStateException")
    void testInvalidOrderTransitionsBlocked() {
        OrderStateMachine order = new OrderStateMachine();

        // Cannot jump directly from PENDING to SHIPPED or DELIVERED
        assertThrows(IllegalStateException.class, () -> order.transitionTo(Status.SHIPPED));
        assertThrows(IllegalStateException.class, () -> order.transitionTo(Status.DELIVERED));

        // Move to DELIVERED (terminal state)
        order.transitionTo(Status.PROCESSING);
        order.transitionTo(Status.SHIPPED);
        order.transitionTo(Status.DELIVERED);

        // Cannot transition out of DELIVERED
        assertThrows(IllegalStateException.class, () -> order.transitionTo(Status.PENDING));
        assertThrows(IllegalStateException.class, () -> order.transitionTo(Status.CANCELLED));

        // Cannot transition out of CANCELLED
        OrderStateMachine cancelled = new OrderStateMachine();
        cancelled.transitionTo(Status.CANCELLED);
        assertThrows(IllegalStateException.class, () -> cancelled.transitionTo(Status.PROCESSING));
    }

    @Test
    @DisplayName("Cart lifecycle: EMPTY -> ACTIVE -> CHECKED_OUT and invalid empty checkout")
    void testCartStateTransitions() {
        CartStore cart = new CartStore();
        assertEquals(CartStore.State.EMPTY, cart.getState());

        // Cannot checkout an EMPTY cart
        assertThrows(IllegalStateException.class, cart::checkout);

        // Add item -> ACTIVE
        cart.addItem(new CartItem("p1", "Watch", 2500.0, 5, null), 1);
        assertEquals(CartStore.State.ACTIVE, cart.getState());

        // Remove last item -> back to EMPTY
        cart.removeItem("p1");
        assertEquals(CartStore.State.EMPTY, cart.getState());

        // Add item again -> ACTIVE -> CHECKED_OUT
        cart.addItem(new CartItem("p2", "Phone Case", 350.0, 5, null), 2);
        assertEquals(CartStore.State.ACTIVE, cart.getState());
        cart.checkout();
        assertEquals(CartStore.State.CHECKED_OUT, cart.getState());

        // Cannot checkout again right after CHECKED_OUT
        assertThrows(IllegalStateException.class, cart::checkout);
    }
}
