package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.Objects;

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
