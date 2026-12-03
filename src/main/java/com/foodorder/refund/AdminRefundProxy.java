package com.foodorder.refund;

import com.foodorder.model.Order;

import java.math.BigDecimal;
import java.util.Objects;

public final class AdminRefundProxy implements RefundService {
    private final RefundService refundService;

    public AdminRefundProxy(RefundService refundService) {
        this.refundService = Objects.requireNonNull(refundService, "Refund service is required");
    }

    @Override
    public RefundResult refund(Order order, BigDecimal amount, UserRole requesterRole) {
        if (requesterRole != UserRole.ADMIN) {
            throw new SecurityException("Only an admin can issue refunds");
        }
        return refundService.refund(order, amount, requesterRole);
    }
}
