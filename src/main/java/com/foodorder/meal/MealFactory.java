package com.foodorder.meal;

import com.foodorder.model.MenuItem;

public interface MealFactory {
    MenuItem createMain();
    MenuItem createSide();
    MenuItem createDrink();

    default Meal createMeal(String name) {
        return new Meal(
                name,
                createMain(),
                createSide(),
                createDrink()
        );
    }
}