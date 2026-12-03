package com.foodorder.refund;

import com.foodorder.model.Order;

import java.math.BigDecimal;

public class RefundServiceImpl implements RefundService{
    @Override
    public RefundResult refund(Order order, BigDecimal amount, UserRole requesterRole) {
        RefundResult refund;
        if (order == null) {
            throw new IllegalArgumentException("Order is required");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Refund amount must be positive");
        }
        if (amount.compareTo(order.total()) > 0) {
            throw new IllegalArgumentException("Refund cannot exceed the order total");
        }

        return new RefundResult(true, "Refund is approved");
    }
}
