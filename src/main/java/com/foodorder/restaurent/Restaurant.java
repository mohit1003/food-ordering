package com.foodorder.restaurent;

import com.foodorder.model.MenuItem;

import java.util.List;

public abstract class Restaurant {
    private final List<MenuItemSpec> menuSpecs;

    protected Restaurant(List<MenuItemSpec> menuSpecs) {
        this.menuSpecs = List.copyOf(menuSpecs);
    }

    public final List<MenuItem> menu() {
        return menuSpecs.stream().map(this::createMenuItem).toList();
    }

    protected abstract MenuItem createMenuItem(MenuItemSpec spec);
}

