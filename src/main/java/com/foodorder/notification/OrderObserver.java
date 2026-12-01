package com.foodorder.notification;

public interface OrderObserver {
    void onStatusChanged(OrderStatusChangedEvent event);
}
