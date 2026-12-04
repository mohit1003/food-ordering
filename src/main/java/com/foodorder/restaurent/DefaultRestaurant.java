package com.foodorder.restaurent;

import com.foodorder.model.MenuItem;

import java.math.BigDecimal;
import java.util.List;

public class DefaultRestaurant extends Restaurant{

    public DefaultRestaurant() {
        super(List.of(
                new MenuItemSpec(
                        1, "Burger", new BigDecimal("120.00"),
                        List.of(com.foodorder.model.MenuAddOn.CHEESE,
                                com.foodorder.model.MenuAddOn.EXTRA_PATTY)),
                new MenuItemSpec(
                        2, "Pizza", new BigDecimal("250.00"),
                        List.of(com.foodorder.model.MenuAddOn.CHEESE)),
                new MenuItemSpec(
                        3, "Fries", new BigDecimal("80.00"),
                        List.of(com.foodorder.model.MenuAddOn.PERIPERI)),
                new MenuItemSpec(
                        4, "Sandwich", new BigDecimal("100.00"),
                        List.of(com.foodorder.model.MenuAddOn.CHEESE)),
                new MenuItemSpec(
                        5, "Lemonade", new BigDecimal("50.00"),
                        List.of())
        ));
    }

    @Override
    protected MenuItem createMenuItem(MenuItemSpec spec) {
        return new MenuItem(
                spec.id(),
                spec.name(),
                spec.price(),
                spec.availableAddOns()
        );
    }
}
