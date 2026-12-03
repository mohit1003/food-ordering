package com.foodorder.refund;

import com.foodorder.model.CartItem;
import com.foodorder.model.MenuItem;
import com.foodorder.model.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class AdminRefundProxyTest {
    @Test
    void adminRequestIsForwardedToTheRefundService() {
        var calls = new AtomicInteger();
        RefundService target = (order, amount, role) -> {
            calls.incrementAndGet();
            assertEquals(UserRole.ADMIN, role);
            assertEquals(new BigDecimal("50.00"), amount);
            return new RefundResult(true, "Refund approved");
        };
        var proxy = new AdminRefundProxy(target);

        var result = proxy.refund(newOrder(), new BigDecimal("50.00"), UserRole.ADMIN);

        assertEquals(1, calls.get());
        assertTrue(result.approved());
        assertEquals("Refund approved", result.message());
    }

    @Test
    void customerRequestIsRejectedBeforeCallingTheRefundService() {
        var calls = new AtomicInteger();
        RefundService target = (order, amount, role) -> {
            calls.incrementAndGet();
            return new RefundResult(true, "Should not be called");
        };
        var proxy = new AdminRefundProxy(target);

        assertThrows(SecurityException.class,
                () -> proxy.refund(newOrder(), new BigDecimal("50.00"), UserRole.CUSTOMER));
        assertEquals(0, calls.get());
    }

    @Test
    void refundServiceAcceptsAnAmountUpToTheOrderTotal() {
        var service = new RefundServiceImpl();

        var result = service.refund(newOrder(), new BigDecimal("120.00"), UserRole.ADMIN);

        assertTrue(result.approved());
    }

    @Test
    void refundServiceRejectsMissingOrderAndInvalidAmounts() {
        var service = new RefundServiceImpl();
        var order = newOrder();

        assertThrows(IllegalArgumentException.class,
                () -> service.refund(null, BigDecimal.ONE, UserRole.ADMIN));
        assertThrows(IllegalArgumentException.class,
                () -> service.refund(order, null, UserRole.ADMIN));
        assertThrows(IllegalArgumentException.class,
                () -> service.refund(order, BigDecimal.ZERO, UserRole.ADMIN));
        assertThrows(IllegalArgumentException.class,
                () -> service.refund(order, new BigDecimal("-1.00"), UserRole.ADMIN));
        assertThrows(IllegalArgumentException.class,
                () -> service.refund(order, new BigDecimal("120.01"), UserRole.ADMIN));
    }

    private static Order newOrder() {
        var burger = new MenuItem(1, "Burger", new BigDecimal("120.00"));
        return new Order(UUID.randomUUID(), List.of(new CartItem(burger, 1)),
                Instant.parse("2025-01-01T00:00:00Z"));
    }
}
