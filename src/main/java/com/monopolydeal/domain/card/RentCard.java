package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * A rent action card that can charge rent on a restricted pair of colours. The player picks
 * one of the {@code applicableColors} they own and charges every opponent based on the
 * properties they hold in that colour (see {@code RentCalculator}).
 */
public class RentCard extends ActionCard {
    private final Set<PropertyColor> applicableColors;

    public RentCard(String name, int monetaryValue, Set<PropertyColor> applicableColors) {
        super(name, monetaryValue, ActionType.RENT);
        Objects.requireNonNull(applicableColors, "applicableColors");
        this.applicableColors = Collections.unmodifiableSet(EnumSet.copyOf(applicableColors));
    }

    public Set<PropertyColor> getApplicableColors() {
        return applicableColors;
    }

    public boolean canCharge(PropertyColor propertyColor) {
        return applicableColors.contains(propertyColor);
    }
}
