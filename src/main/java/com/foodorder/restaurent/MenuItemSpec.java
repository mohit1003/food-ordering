package com.foodorder.restaurent;

import com.foodorder.model.MenuAddOn;
import java.util.Objects;

import java.math.BigDecimal;
import java.util.List;

public record MenuItemSpec (int id,
                            String name,
                            BigDecimal price,
                            List<MenuAddOn> availableAddOns,
                            MenuCategory category) {

    public MenuItemSpec {
        availableAddOns = List.copyOf(availableAddOns);
        Objects.requireNonNull(category, "Menu category is required");
    }
}
