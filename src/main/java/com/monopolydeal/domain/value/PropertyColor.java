package com.monopolydeal.domain.value;

/**
 * The ten property colour groups. Each carries its {@code setSize} — how many cards make a
 * complete set (the basis for winning and for rent), and whether it accepts House/Hotel
 * improvements (railroads and utilities do not).
 */
public enum PropertyColor {
    BROWN(2),
    LIGHT_BLUE(3),
    PINK(3),
    ORANGE(3),
    RED(3),
    YELLOW(3),
    GREEN(3),
    DARK_BLUE(2),
    RAILROAD(4),
    UTILITY(2);

    private final int setSize;

    PropertyColor(int setSize) {
        this.setSize = setSize;
    }

    public int getSetSize() {
        return setSize;
    }

    public boolean allowsImprovements() {
        return this != RAILROAD && this != UTILITY;
    }
}
