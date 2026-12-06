package com.shopmart;

import com.shopmart.CartItem;
import com.shopmart.CartStore;
import com.shopmart.OrderStateMachine;
import com.shopmart.OrderStateMachine.Status;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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

        assertThrows(IllegalStateException.class, () -> order.transitionTo(Status.SHIPPED));
        assertThrows(IllegalStateException.class, () -> order.transitionTo(Status.DELIVERED));

        order.transitionTo(Status.PROCESSING);
        order.transitionTo(Status.SHIPPED);
        order.transitionTo(Status.DELIVERED);

        assertThrows(IllegalStateException.class, () -> order.transitionTo(Status.PENDING));
        assertThrows(IllegalStateException.class, () -> order.transitionTo(Status.CANCELLED));

        OrderStateMachine cancelled = new OrderStateMachine();
        cancelled.transitionTo(Status.CANCELLED);
        assertThrows(IllegalStateException.class, () -> cancelled.transitionTo(Status.PROCESSING));
    }

    @Test
    @DisplayName("Cart lifecycle: EMPTY -> ACTIVE -> CHECKED_OUT and invalid empty checkout")
    void testCartStateTransitions() {
        CartStore cart = new CartStore();
        assertEquals(CartStore.State.EMPTY, cart.getState());

        assertThrows(IllegalStateException.class, cart::checkout);

        cart.addItem(new CartItem("p1", "Watch", 2500.0, 5, null), 1);
        assertEquals(CartStore.State.ACTIVE, cart.getState());

        cart.removeItem("p1");
        assertEquals(CartStore.State.EMPTY, cart.getState());

        cart.addItem(new CartItem("p2", "Phone Case", 350.0, 5, null), 2);
        assertEquals(CartStore.State.ACTIVE, cart.getState());
        cart.checkout();
        assertEquals(CartStore.State.CHECKED_OUT, cart.getState());

        assertThrows(IllegalStateException.class, cart::checkout);
    }
}
