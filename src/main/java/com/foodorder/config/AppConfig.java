package com.foodorder.config;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

public enum AppConfig {
    INSTANCE;

    private final String appName = "Food Ordering Simulator";
    private final String currencyCode = "INR";

    public String appName() {
        return appName;
    }

    public String currencyCode() {
        return currencyCode;
    }

    public String formatMoney(BigDecimal amount) {
        Objects.requireNonNull(amount, "Amount is required");
        return String.format(Locale.ROOT, "%s %.2f", currencyCode, amount);
    }
}