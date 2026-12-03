package com.foodorder.refund;

import com.foodorder.model.Order;

import java.math.BigDecimal;

public interface RefundService {
    RefundResult refund(Order order, BigDecimal amount, UserRole requesterRole);
}
