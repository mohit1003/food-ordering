package com.foodorder.command;

import com.foodorder.CartCommand;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

public final class CartCommandHistory {
    private final Deque<CartCommand> undoStack = new ArrayDeque<>();

    public void execute(CartCommand command) {
        Objects.requireNonNull(command, "Command is required");
        command.execute();
        undoStack.push(command);
    }

    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        CartCommand command = undoStack.peek();
        command.undo();
        undoStack.pop();
        return true;
    }

    public void clear() {
        undoStack.clear();
    }
}
