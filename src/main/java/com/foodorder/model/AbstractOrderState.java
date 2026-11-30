package com.foodorder.model;

public abstract class AbstractOrderState implements OrderState {
    @Override
    public abstract String name();

    @Override
    public void prepare(Order order) {
        throw invalidTransition("prepare");
    }

    @Override
    public void dispatch(Order order) {
        throw invalidTransition("dispatch");
    }

    @Override
    public void deliver(Order order) {
        throw invalidTransition("deliver");
    }

    @Override
    public void cancel(Order order) {
        throw invalidTransition("cancel");
    }

    private IllegalStateException invalidTransition(String action) {
        return new IllegalStateException(
                "Cannot " + action + " an order in " + name() + " state");
    }
}
