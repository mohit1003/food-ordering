package com.foodorder.model;

import com.foodorder.config.AppConfig;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record MenuItem(int id, String name, BigDecimal price, List<MenuAddOn> availableAddOns)
        implements PricedItem, MenuComponent {
    public MenuItem(int id, String name, BigDecimal price) {
        this(id, name, price, List.of());
    }

    public MenuItem {
        Objects.requireNonNull(name);
        Objects.requireNonNull(price);
        availableAddOns = List.copyOf(availableAddOns);
        if (id < 1 || name.isBlank() || price.signum() < 0) {
            throw new IllegalArgumentException("Invalid menu item");
        }
    }

    @Override
    public String render(AppConfig config, int depth) {
        Objects.requireNonNull(config, "App config is required");
        if (depth < 0) {
            throw new IllegalArgumentException("Depth cannot be negative");
        }
        return "  ".repeat(depth)
                + id + ". " + name
                + " — " + config.formatMoney(price);
    }

    @Override
    public Optional<MenuItem> findItem(int requestedId) {
        return id == requestedId ? Optional.of(this) : Optional.empty();
    }
}
