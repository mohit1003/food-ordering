package com.foodorder.meal;

import com.foodorder.model.MenuItem;
import com.foodorder.model.PricedItem;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public record Meal( String name,
                    MenuItem main,
                    MenuItem side,
                    MenuItem drink) implements PricedItem {
    public Meal {
        Objects.requireNonNull(name);
        Objects.requireNonNull(main);
        Objects.requireNonNull(side);
        Objects.requireNonNull(drink);

        if (name.isBlank()) {
            throw new IllegalArgumentException("Meal name is required");
        }
    }

    @Override
    public BigDecimal price() {
        return main.price()
                .add(side.price())
                .add(drink.price());
    }

    public List<MenuItem> items() {
        return List.of(main, side, drink);
    }
}
