package com.foodorder.model;

public final class PlacedState extends AbstractOrderState {
    @Override
    public String name() {
        return "PLACED";
    }

    @Override
    public void prepare(Order order) {
        order.changeState(new PreparingState());
    }

    @Override
    public void cancel(Order order) {
        order.changeState(new CancelledState());
    }

}
