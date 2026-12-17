package com.foodorder.model;

import com.foodorder.config.AppConfig;
import java.util.Optional;

public interface MenuComponent {
    String render(AppConfig config, int depth);

    Optional<MenuItem> findItem(int id);
}
