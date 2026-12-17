package com.foodorder.model;

import com.foodorder.config.AppConfig;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class MenuGroup implements MenuComponent {
    private final String name;
    private final List<MenuComponent> children;

    public MenuGroup(String name, List<MenuComponent> children) {
        Objects.requireNonNull(name, "Group name is required");
        Objects.requireNonNull(children, "Group items are required");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Group name cannot be blank");
        }

        this.name = name;
        this.children = List.copyOf(children);
    }

    @Override
    public String render(AppConfig config, int depth) {
        Objects.requireNonNull(config, "App config is required");
        if (depth < 0) {
            throw new IllegalArgumentException("Depth cannot be negative");
        }

        StringBuilder result = new StringBuilder("  ".repeat(depth)).append(name);
        for (MenuComponent child : children) {
            result.append(System.lineSeparator())
                    .append(child.render(config, depth + 1));
        }
        return result.toString();
    }

    @Override
    public Optional<MenuItem> findItem(int id) {
        return children.stream()
                .map(child -> child.findItem(id))
                .flatMap(Optional::stream)
                .findFirst();
    }
}
