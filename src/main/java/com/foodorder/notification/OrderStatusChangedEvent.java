package com.foodorder.notification;

import java.util.UUID;

public record OrderStatusChangedEvent(
    UUID orderId,
    String customerName,
    String previousStatus,
    String currentStatus
) {}
