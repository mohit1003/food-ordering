package com.foodorder.model;

public interface OrderState {
    String name();
    void prepare(Order order);
    void dispatch(Order order);
    void deliver(Order order);
    void cancel(Order order);

}
