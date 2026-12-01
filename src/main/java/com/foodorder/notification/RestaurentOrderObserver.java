package com.foodorder.notification;

public class RestaurentOrderObserver implements OrderObserver{
    @Override
    public void onStatusChanged(OrderStatusChangedEvent event) {
        System.out.println("Restaurent update: order … changed from"+ event.previousStatus()+" to "+event.currentStatus());
    }
}
