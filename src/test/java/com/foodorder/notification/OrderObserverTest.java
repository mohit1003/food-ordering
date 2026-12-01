package com.foodorder.notification;

import com.foodorder.model.CartItem;
import com.foodorder.model.MenuItem;
import com.foodorder.model.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderObserverTest {
    @Test
    void notifiesObserversWithOldAndNewStatusForEachValidTransition() {
        var order = newOrder("Asha");
        var firstObserverEvents = new ArrayList<OrderStatusChangedEvent>();
        var secondObserverEvents = new ArrayList<OrderStatusChangedEvent>();
        order.subscribe(firstObserverEvents::add);
        order.subscribe(secondObserverEvents::add);

        order.prepare();
        order.dispatch();
        order.deliver();

        assertEquals(List.of(
                new OrderStatusChangedEvent(order.id(), "Asha", "PLACED", "PREPARING"),
                new OrderStatusChangedEvent(order.id(), "Asha", "PREPARING", "DISPATCHED"),
                new OrderStatusChangedEvent(order.id(), "Asha", "DISPATCHED", "DELIVERED")
        ), firstObserverEvents);
        assertEquals(firstObserverEvents, secondObserverEvents);
    }

    @Test
    void invalidTransitionDoesNotNotifyObservers() {
        var order = newOrder("Asha");
        var events = new ArrayList<OrderStatusChangedEvent>();
        order.subscribe(events::add);

        assertThrows(IllegalStateException.class, order::dispatch);

        assertEquals("PLACED", order.status());
        assertTrue(events.isEmpty());
    }

    @Test
    void unsubscribedObserverReceivesNoFurtherUpdates() {
        var order = newOrder("Asha");
        var events = new ArrayList<OrderStatusChangedEvent>();
        OrderObserver observer = events::add;
        order.subscribe(observer);

        order.prepare();
        order.unsubscribe(observer);
        order.dispatch();

        assertEquals(1, events.size());
        assertEquals("PREPARING", events.get(0).currentStatus());
    }

    private static Order newOrder(String customerName) {
        var item = new MenuItem(1, "Test burger", new BigDecimal("120.00"));
        return Order.builder()
                .id(UUID.randomUUID())
                .items(List.of(new CartItem(item, 1)))
                .createdAt(Instant.parse("2025-01-01T00:00:00Z"))
                .customerName(customerName)
                .build();
    }
}
