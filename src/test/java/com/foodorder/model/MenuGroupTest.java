package com.foodorder.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.foodorder.config.AppConfig;
import com.foodorder.service.OrderService;
import org.junit.jupiter.api.Test;

class MenuGroupTest {

    @Test
    void restaurantMenuRendersNestedCategories() {
        String rendered = new OrderService()
                .menuStructure()
                .render(AppConfig.INSTANCE, 0);

        assertTrue(rendered.contains("Food Menu"));
        assertTrue(rendered.contains("  Mains"));
        assertTrue(rendered.contains("    1. Burger — INR 120.00"));
        assertTrue(rendered.contains("  Sides"));
        assertTrue(rendered.contains("  Drinks"));
    }

    @Test
    void findsMenuItemsInsideNestedGroups() {
        MenuComponent menu = new OrderService().menuStructure();

        assertEquals("Burger", menu.findItem(1).orElseThrow().name());
        assertTrue(menu.findItem(999).isEmpty());
    }
}
