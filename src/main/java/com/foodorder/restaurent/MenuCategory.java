package com.foodorder.restaurent;

public enum MenuCategory {
    MAIN("Mains"),
    SIDE("Sides"),
    DRINK("Drinks");

    private final String label;

    MenuCategory(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
