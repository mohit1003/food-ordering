package com.foodorder.command;

import com.foodorder.CartCommand;
import com.foodorder.model.Cart;
import com.foodorder.model.PricedItem;

import java.util.Objects;

public final class AddItemCommand implements CartCommand {
    private final Cart cart;
    private final PricedItem item;
    private final int quantity;
    private int addedLineIndex = -1;

    public AddItemCommand(Cart cart, PricedItem item, int quantity) {
        this.cart = Objects.requireNonNull(cart, "Cart is required");
        this.item = Objects.requireNonNull(item, "Item is required");
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.quantity = quantity;
    }

    @Override
    public void execute() {
        if (addedLineIndex != -1) {
            throw new IllegalStateException("Add command is already executed");
        }
        addedLineIndex = cart.items().size();
        cart.add(item, quantity);
    }

    @Override
    public void undo() {
        if (addedLineIndex == -1) {
            throw new IllegalStateException("Add command has not been executed");
        }
        cart.removeAt(addedLineIndex);
        addedLineIndex = -1;
    }
}
