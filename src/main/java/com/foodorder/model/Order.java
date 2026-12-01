package com.foodorder.model;

import com.foodorder.notification.OrderObserver;
import com.foodorder.notification.OrderStatusChangedEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class Order {
    private final UUID id;
    private final List<CartItem> items;
    private final Instant createdAt;
    private final BigDecimal discount;
    private final String customerName;
    private final String contactPerson;
    private final String deliveryInstructions;
    private OrderState state;
    private final List<OrderObserver> observers = new ArrayList<>();
    public Order(UUID id, List<CartItem> items, Instant createdAt) {
        this(id, items, createdAt, BigDecimal.ZERO, null, null, null);
    }

    public Order(UUID id, List<CartItem> items, Instant createdAt, BigDecimal discount) {
        this(id, items, createdAt, discount, null, null, null);
    }

    public Order(UUID id, List<CartItem> items, Instant createdAt, BigDecimal discount,
                 String customerName, String contactPerson, String deliveryInstructions) {
        if (id == null) {
            throw new IllegalArgumentException("Order ID is required");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("Order creation time is required");
        }
        if (discount == null || discount.signum() < 0) {
            throw new IllegalArgumentException("Discount cannot be null or negative");
        }
        if (discount.compareTo(calculateSubtotal(items)) > 0) {
            throw new IllegalArgumentException("Discount cannot exceed the order subtotal");
        }
        if (customerName != null && customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be blank");
        }
        if (contactPerson != null && contactPerson.isBlank()) {
            throw new IllegalArgumentException("Contact person cannot be blank");
        }
        if (deliveryInstructions != null && deliveryInstructions.isBlank()) {
            throw new IllegalArgumentException("Delivery instructions cannot be blank");
        }

        this.id = id;
        this.items = List.copyOf(items);
        this.createdAt = createdAt;
        this.discount = discount;
        this.customerName = customerName;
        this.contactPerson = contactPerson;
        this.deliveryInstructions = deliveryInstructions;
        this.state = new PlacedState();
    }

    public UUID id() { return id; }
    public List<CartItem> items() { return items; }
    public Instant createdAt() { return createdAt; }
    public BigDecimal discount() { return discount; }
    public String customerName() { return customerName; }
    public String contactPerson() { return contactPerson; }
    public String deliveryInstructions() { return deliveryInstructions; }

    public String status() {
        return state.name();
    }

    public void prepare() {
        state.prepare(this);
    }

    public void dispatch() {
        state.dispatch(this);
    }

    public void deliver() {
        state.deliver(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    void changeState(OrderState newState) {

        Objects.requireNonNull(newState, "New order state is required");
        String  previousState = state.name();
        state = newState;

        var event = new OrderStatusChangedEvent(id, customerName,previousState,state.name());

        for(OrderObserver observer : List.copyOf(observers)) {
            observer.onStatusChanged(event);
        }
    }



    public BigDecimal total() {
        return subtotal().subtract(discount);
    }

    public BigDecimal subtotal() {
        return calculateSubtotal(items);
    }

    private static BigDecimal calculateSubtotal(List<CartItem> items) {
        return items.stream().map(CartItem::subtotal)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Order order)) return false;
        return id.equals(order.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Order[id=" + id + ", status=" + status() + ", total=" + total() + "]";
    }

    public static Builder builder() {
        return new Builder();
    }

    public void subscribe(OrderObserver observer) {
        Objects.requireNonNull(observer,"Observer is required");
        if(!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(OrderObserver observer) {
        observers.remove(observer);
    }

    public static final class Builder {
        private UUID id;
        private List<CartItem> items;
        private Instant createdAt;
        private BigDecimal discount = BigDecimal.ZERO;
        private String customerName;
        private String contactPerson;
        private String deliveryInstructions;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder items(List<CartItem> items) {
            this.items = items;
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder discount(BigDecimal discount) {
            this.discount = discount;
            return this;
        }

        public Builder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }

        public Builder contactPerson(String contactPerson) {
            this.contactPerson = contactPerson;
            return this;
        }

        public Builder deliveryInstructions(String deliveryInstructions) {
            this.deliveryInstructions = deliveryInstructions;
            return this;
        }

        public Order build() {
            return new Order(id, items, createdAt, discount,
                    customerName, contactPerson, deliveryInstructions);
        }
    }
}
