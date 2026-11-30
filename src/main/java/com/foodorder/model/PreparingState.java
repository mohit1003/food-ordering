package com.foodorder.model;

public class PreparingState extends AbstractOrderState {
    @Override
    public String name() {
        return "PREPARING";
    }

    @Override
    public void dispatch(Order order) {
        order.changeState(new DispatchState());
    }

    @Override
    public void cancel(Order order) {
        order.changeState(new CancelledState());
    }
}
