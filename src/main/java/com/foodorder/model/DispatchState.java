package com.foodorder.model;

public class DispatchState extends AbstractOrderState {
    @Override
    public String name() {
        return "DISPATCHED";
    }

    @Override
    public void deliver(Order order) {
       order.changeState(new DeliveredState());
    }

}
