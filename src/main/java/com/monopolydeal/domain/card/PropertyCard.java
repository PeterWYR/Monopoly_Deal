package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.ColorGroup;

import java.util.Objects;

public class PropertyCard extends AbstractCard {
    private final ColorGroup colorGroup;

    public PropertyCard(String name, int monetaryValue, ColorGroup colorGroup) {
        super(name, CardType.PROPERTY, monetaryValue);
        this.colorGroup = Objects.requireNonNull(colorGroup, "colorGroup");
    }

    public ColorGroup getColorGroup() {
        return colorGroup;
    }
}
