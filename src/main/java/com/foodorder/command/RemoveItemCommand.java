package com.foodorder.command;

import com.foodorder.CartCommand;
import com.foodorder.model.Cart;
import com.foodorder.model.CartItem;

import java.util.Objects;

public final class RemoveItemCommand implements CartCommand {
    private final Cart cart;
    private final int lineIndex;
    private CartItem removedItem;

    public RemoveItemCommand(Cart cart, int lineIndex) {
        this.cart = Objects.requireNonNull(cart, "Cart is required");
        if (lineIndex < 0) {
            throw new IllegalArgumentException("Cart line index cannot be negative");
        }
        this.lineIndex = lineIndex;
    }

    @Override
    public void execute() {
        if (removedItem != null) {
            throw new IllegalStateException("Remove command is already executed");
        }
        removedItem = cart.removeAt(lineIndex);
    }

    @Override
    public void undo() {
        if (removedItem == null) {
            throw new IllegalStateException("Remove command has not been executed");
        }
        cart.insertAt(lineIndex, removedItem);
        removedItem = null;
    }
}
