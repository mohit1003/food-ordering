package com.foodorder.service;

import com.foodorder.model.*;
import com.foodorder.notification.OrderObserver;
import com.foodorder.pricing.DiscountStrategy;
import com.foodorder.pricing.NoDiscountStrategy;
import com.foodorder.restaurent.DefaultRestaurant;
import com.foodorder.restaurent.Restaurant;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

public class OrderService {
    private Restaurant restaurant = null;
    private final Map<UUID, Order> orders = new LinkedHashMap<>();
    private final List<OrderObserver> orderObservers = new ArrayList<>();

    public OrderService() {
       this(new DefaultRestaurant());
    }
    public OrderService(Restaurant restaurant) {
        this.restaurant = Objects.requireNonNull(restaurant, "Restaurant is required");
    }

    public List<MenuItem> menu() {
        return restaurant.menu();
    }

    public MenuComponent menuStructure() {
        return restaurant.menuStructure();
    }

    public MenuItem findMenuItem(int id) {
        return menu().stream().filter(item -> item.id() == id).findFirst()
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
