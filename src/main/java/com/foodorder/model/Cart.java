package com.foodorder.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Cart {
    private final List<CartItem> items = new ArrayList<>();

    public List<CartItem> items() { return List.copyOf(items); }
    public boolean isEmpty() { return items.isEmpty(); }
    public void clear() { items.clear(); }

    public BigDecimal total() {
        return items.stream().map(CartItem::subtotal)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    public CartItem add(PricedItem item, int quantity) {
        CartItem line = new CartItem(item, quantity);
        items.add(line);
        return line;
    }

    public CartItem removeAt(int index) {
        if (index < 0 || index >= items.size()) {
            throw new IllegalArgumentException("Cart line not found");
        }
        return items.remove(index);
    }

    public void insertAt(int index, CartItem item) {
        if (index < 0 || index > items.size()) {
            throw new IllegalArgumentException("Invalid cart line position");
        }
        items.add(index, item);
    }
}
