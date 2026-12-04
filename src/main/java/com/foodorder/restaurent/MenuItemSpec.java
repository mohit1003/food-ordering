package com.foodorder.restaurent;

import com.foodorder.model.MenuAddOn;

import java.math.BigDecimal;
import java.util.List;

public record MenuItemSpec (int id,
                            String name,
                            BigDecimal price,
                            List<MenuAddOn> availableAddOns){

    public MenuItemSpec {
        availableAddOns = List.copyOf(availableAddOns);
    }
}
