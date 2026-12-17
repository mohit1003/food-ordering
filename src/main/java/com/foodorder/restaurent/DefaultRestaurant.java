package com.foodorder.restaurent;

import com.foodorder.model.MenuItem;
import com.foodorder.model.MenuAddOn;

import java.math.BigDecimal;
import java.util.List;

public class DefaultRestaurant extends Restaurant{

    public DefaultRestaurant() {
        super(List.of(
                new MenuItemSpec(
                        1, "Burger", new BigDecimal("120.00"),
                        List.of(MenuAddOn.CHEESE, MenuAddOn.EXTRA_PATTY),
                        MenuCategory.MAIN),
                new MenuItemSpec(
                        2, "Pizza", new BigDecimal("250.00"),
                        List.of(MenuAddOn.CHEESE), MenuCategory.MAIN),
                new MenuItemSpec(
                        3, "Fries", new BigDecimal("80.00"),
                        List.of(MenuAddOn.PERIPERI), MenuCategory.SIDE),
                new MenuItemSpec(
                        4, "Sandwich", new BigDecimal("100.00"),
                        List.of(MenuAddOn.CHEESE), MenuCategory.MAIN),
                new MenuItemSpec(
                        5, "Lemonade", new BigDecimal("50.00"),
                        List.of(), MenuCategory.DRINK)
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
