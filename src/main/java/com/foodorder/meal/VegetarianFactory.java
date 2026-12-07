package com.foodorder.meal;

import com.foodorder.model.MenuItem;

import java.math.BigDecimal;
import java.util.List;

public class VegetarianFactory implements MealFactory{
    @Override
    public MenuItem createMain() {
        return new MenuItem(101, "Veg Burger", new BigDecimal("120.00"), List.of());
    }

    @Override
    public MenuItem createSide() {
         return new MenuItem(
                102,
                "Fries",
                new BigDecimal("80.00"),
                List.of()
        );
    }

    @Override
    public MenuItem createDrink() {
        return new MenuItem(
                103,
                "Lemonade",
                new BigDecimal("50.00"),
                List.of()
        );
    }
}
