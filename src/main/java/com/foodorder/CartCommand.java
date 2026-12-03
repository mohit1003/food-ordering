package com.foodorder;

public interface CartCommand {
    void execute();
    void undo();
}
