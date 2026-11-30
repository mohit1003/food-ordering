package com.foodorder.model;

public class DeliveredState extends AbstractOrderState {
    @Override
    public String name() {
        return "DELIVERED";
    }
}
