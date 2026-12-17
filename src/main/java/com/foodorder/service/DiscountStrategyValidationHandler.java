package com.foodorder.service;

public class DiscountStrategyValidationHandler extends CheckoutValidationHandler{
    @Override
    protected void validate(CheckoutValidationRequest request) {
        if (request.discountStrategy() == null) {
            throw new IllegalArgumentException("Discount strategy is required");
        }
    }
}
