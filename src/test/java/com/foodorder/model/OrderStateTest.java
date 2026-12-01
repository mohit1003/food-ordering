package com.foodorder.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderStateTest {
    @Test
    void orderCanMoveThroughTheFullLifecycle() {
        var order = newOrder();
        assertEquals("PLACED", order.status());

        order.prepare();
        assertEquals("PREPARING", order.status());

        order.dispatch();
        assertEquals("DISPATCHED", order.status());

        order.deliver();
        assertEquals("DELIVERED", order.status());
    }

    @Test
    void orderCanBeCancelledWhilePlacedOrPreparing() {
        var placedOrder = newOrder();
        placedOrder.cancel();
        assertEquals("CANCELLED", placedOrder.status());

        var preparingOrder = newOrder();
        preparingOrder.prepare();
        preparingOrder.cancel();
        assertEquals("CANCELLED", preparingOrder.status());
    }

    @Test
    void invalidTransitionsThrowAndKeepTheCurrentState() {
        var placedOrder = newOrder();
        assertThrows(IllegalStateException.class, placedOrder::dispatch);
        assertEquals("PLACED", placedOrder.status());

        var preparingOrder = newOrder();
        preparingOrder.prepare();
        assertThrows(IllegalStateException.class, preparingOrder::deliver);
        assertEquals("PREPARING", preparingOrder.status());

        var dispatchedOrder = newOrder();
        dispatchedOrder.prepare();
        dispatchedOrder.dispatch();
        assertThrows(IllegalStateException.class, dispatchedOrder::cancel);
        assertEquals("DISPATCHED", dispatchedOrder.status());
    }

    @Test
    void deliveredAndCancelledOrdersAreTerminal() {
        var deliveredOrder = newOrder();
        deliveredOrder.prepare();
        deliveredOrder.dispatch();
        deliveredOrder.deliver();

        assertThrows(IllegalStateException.class, deliveredOrder::prepare);
        assertThrows(IllegalStateException.class, deliveredOrder::dispatch);
        assertThrows(IllegalStateException.class, deliveredOrder::deliver);
        assertThrows(IllegalStateException.class, deliveredOrder::cancel);
        assertEquals("DELIVERED", deliveredOrder.status());

        var cancelledOrder = newOrder();
        cancelledOrder.cancel();

        assertThrows(IllegalStateException.class, cancelledOrder::prepare);
        assertThrows(IllegalStateException.class, cancelledOrder::dispatch);
        assertThrows(IllegalStateException.class, cancelledOrder::deliver);
        assertThrows(IllegalStateException.class, cancelledOrder::cancel);
        assertEquals("CANCELLED", cancelledOrder.status());
    }

    private static Order newOrder() {
        var item = new MenuItem(1, "Test burger", new BigDecimal("120.00"));
        return new Order(UUID.randomUUID(), List.of(new CartItem(item, 1)),
                Instant.parse("2025-01-01T00:00:00Z"), BigDecimal.ZERO);
    }
}
