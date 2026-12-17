package com.foodorder.restaurent;

import com.foodorder.model.MenuComponent;
import com.foodorder.model.MenuGroup;
import com.foodorder.model.MenuItem;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

public abstract class Restaurant {
    private final List<MenuItemSpec> menuSpecs;

    protected Restaurant(List<MenuItemSpec> menuSpecs) {
        this.menuSpecs = List.copyOf(menuSpecs);
    }

    public final List<MenuItem> menu() {
        return menuSpecs.stream().map(this::createMenuItem).toList();
    }

    public final MenuComponent menuStructure() {
        var itemsByCategory = new EnumMap<MenuCategory, List<MenuComponent>>(
                MenuCategory.class
        );
        for (MenuCategory category : MenuCategory.values()) {
            itemsByCategory.put(category, new ArrayList<>());
        }

        for (MenuItemSpec spec : menuSpecs) {
            itemsByCategory.get(spec.category()).add(createMenuItem(spec));
        }

        List<MenuComponent> categories = new ArrayList<>();
        for (MenuCategory category : MenuCategory.values()) {
            List<MenuComponent> items = itemsByCategory.get(category);
            if (!items.isEmpty()) {
                categories.add(new MenuGroup(category.label(), items));
            }
        }

        return new MenuGroup("Food Menu", categories);
    }

    protected abstract MenuItem createMenuItem(MenuItemSpec spec);
}

