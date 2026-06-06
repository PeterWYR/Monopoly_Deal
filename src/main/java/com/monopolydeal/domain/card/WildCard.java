package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * A wild property card that can stand in for any one of several colours. The owner chooses
 * which supported colour it currently counts as when placing it on their board. A
 * "Multi-Color" wild supports every colour (see {@link CardCatalog}). Because it has no
 * single fixed colour, it carries its own {@link CardType#WILD_PROPERTY} type.
 */
public class WildCard extends AbstractCard {
    private final Set<PropertyColor> supportedColors;

    public WildCard(String name, int monetaryValue, Set<PropertyColor> supportedColors) {
        super(name, CardType.WILD_PROPERTY, monetaryValue);
        Objects.requireNonNull(supportedColors, "supportedColors");
        if (supportedColors.isEmpty()) {
            throw new IllegalArgumentException("supportedColors must not be empty");
        }
        this.supportedColors = Collections.unmodifiableSet(EnumSet.copyOf(supportedColors));
    }

    public Set<PropertyColor> getSupportedColors() {
        return supportedColors;
    }

    public boolean supports(PropertyColor propertyColor) {
        return supportedColors.contains(propertyColor);
    }
}
