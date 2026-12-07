package com.foodorder.meal;

import com.foodorder.model.MenuItem;
import java.math.BigDecimal;
import java.util.List;

public class NonVegetarianMealFactory implements MealFactory {

    @Override
    public MenuItem createMain() {
        return new MenuItem(
                201,
                "Chicken Burger",
                new BigDecimal("180.00"),
                List.of()
        );
    }

    @Override
    public MenuItem createSide() {
        return new MenuItem(
                202,
                "Fries",
                new BigDecimal("80.00"),
                List.of()
        );
    }

    @Override
    public MenuItem createDrink() {
        return new MenuItem(
                203,
                "Lemonade",
                new BigDecimal("50.00"),
                List.of()
        );
    }
}