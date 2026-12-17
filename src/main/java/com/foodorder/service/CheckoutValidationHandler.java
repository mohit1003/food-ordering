package com.foodorder.service;

public abstract class CheckoutValidationHandler {
    private CheckoutValidationHandler next;

    public CheckoutValidationHandler linkWith(CheckoutValidationHandler next) {
        this.next = next;
        return next;
    }

    public final void handle(CheckoutValidationRequest request) {
        validate(request);

        if (next != null) {
            next.handle(request);
        }
    }

    protected abstract void validate(CheckoutValidationRequest request);
}
