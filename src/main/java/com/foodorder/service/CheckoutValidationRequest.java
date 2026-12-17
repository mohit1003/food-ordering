package com.foodorder.service;

import com.foodorder.model.Cart;
import com.foodorder.pricing.DiscountStrategy;

public record CheckoutValidationRequest (
    Cart cart,
    DiscountStrategy discountStrategy
){}
