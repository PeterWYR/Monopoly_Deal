package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.Objects;

/**
 * A property card belonging to a single fixed colour group (e.g. "Boardwalk" is DARK_BLUE).
 * Collecting a full colour set (see {@link PropertyColor#getSetSize()}) is the path to victory.
 */
public class PropertyCard extends AbstractCard {
    private final PropertyColor propertyColor;

    public PropertyCard(String name, int monetaryValue, PropertyColor propertyColor) {
        super(name, CardType.PROPERTY, monetaryValue);
        this.propertyColor = Objects.requireNonNull(propertyColor, "propertyColor");
    }

    public PropertyColor getPropertyColor() {
        return propertyColor;
    }
}
