package com.foodorder.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class AppConfigTest {

    @Test
    void exposesTheSameSingletonInstance() {
        assertSame(AppConfig.INSTANCE, AppConfig.INSTANCE);
    }

    @Test
    void providesTheApplicationNameAndCurrencyCode() {
        assertEquals("Food Ordering Simulator", AppConfig.INSTANCE.appName());
        assertEquals("INR", AppConfig.INSTANCE.currencyCode());
    }

    @Test
    void formatsMoneyWithTwoDecimalPlaces() {
        assertEquals(
                "INR 125.50",
                AppConfig.INSTANCE.formatMoney(new BigDecimal("125.5"))
        );
    }
}
