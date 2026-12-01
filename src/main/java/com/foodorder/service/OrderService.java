package com.foodorder.service;

import com.foodorder.model.*;
import com.foodorder.notification.OrderObserver;
import com.foodorder.pricing.DiscountStrategy;
import com.foodorder.pricing.NoDiscountStrategy;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

public class OrderService {
    private final List<MenuItem> menu = List.of(
            new MenuItem(1, "Burger", new BigDecimal("120.00"),
                    List.of(MenuAddOn.CHEESE, MenuAddOn.EXTRA_PATTY)),
            new MenuItem(2, "Pizza", new BigDecimal("250.00"),
                    List.of(MenuAddOn.CHEESE)),
            new MenuItem(3, "Fries", new BigDecimal("80.00"), List.of(MenuAddOn.PERIPERI)),
            new MenuItem(4, "Sandwich", new BigDecimal("100.00"),
                    List.of(MenuAddOn.CHEESE)),
            new MenuItem(5, "Lemonade", new BigDecimal("50.00")));
    private final Map<UUID, Order> orders = new LinkedHashMap<>();
    private final List<OrderObserver> orderObservers = new ArrayList<>();

    public List<MenuItem> menu() { return menu; }

    public MenuItem findMenuItem(int id) {
        return menu.stream().filter(item -> item.id() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Menu item not found"));
    }

    public void subscribeToOrderUpdates(OrderObserver observer) {
        Objects.requireNonNull(observer, "Observer is required");
        if (orderObservers.contains(observer)) {
            return;
        }
        orderObservers.add(observer);
        orders.values().forEach(order -> order.subscribe(observer));
    }

    public void unsubscribeFromOrderUpdates(OrderObserver observer) {
        orderObservers.remove(observer);
        orders.values().forEach(order -> order.unsubscribe(observer));
    }

    public Order placeOrder(Cart cart) {
        return placeOrder(cart, new NoDiscountStrategy(), null, null, null);
    }

    public Order placeOrder(Cart cart, DiscountStrategy discountStrategy) {
        return placeOrder(cart, discountStrategy, null, null, null);
    }

    public Order placeOrder(Cart cart, DiscountStrategy discountStrategy,
                            String customerName, String contactPerson,
                            String deliveryInstructions) {
        if (cart.isEmpty()) throw new IllegalArgumentException("Your cart is empty");
        Objects.requireNonNull(discountStrategy, "Discount strategy is required");
        BigDecimal subtotal = cart.total();
        BigDecimal discount = discountStrategy.calculateDiscount(subtotal);
        if (discount == null || discount.signum() < 0 || discount.compareTo(subtotal) > 0) {
            throw new IllegalArgumentException("Discount strategy returned an invalid discount");
        }
        Order order = Order.builder()
                .id(UUID.randomUUID())
                .items(cart.items())
                .createdAt(Instant.now())
                .discount(discount)
                .customerName(customerName)
                .contactPerson(contactPerson)
                .deliveryInstructions(deliveryInstructions)
                .build();

        List.copyOf(orderObservers).forEach(order::subscribe);
        orders.put(order.id(), order);
        cart.clear();
        return order;
    }

    public Optional<Order> findOrder(UUID id) {
        return Optional.ofNullable(orders.get(id));
    }
}
