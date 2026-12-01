package com.foodorder.notification;

public class CustomerOrderObserver implements OrderObserver{
    @Override
    public void onStatusChanged(OrderStatusChangedEvent event) {
        System.out.println("Customer update: order … changed from"+ event.previousStatus()+" to "+event.currentStatus());
    }
}
