package com.foodorder.model;

public class CancelledState extends AbstractOrderState {
    @Override
    public String name() {
        return "CANCELLED";
    }
}
