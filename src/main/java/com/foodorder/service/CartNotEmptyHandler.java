package com.foodorder.service;

import java.util.Objects;

public class CartNotEmptyHandler extends CheckoutValidationHandler {
    @Override
    protected void validate(CheckoutValidationRequest request) {
        Objects.requireNonNull(request, "Checkout request is required");

        if (request.cart() == null || request.cart().isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty");
        }
    }
}
