package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.ColorGroup;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public class WildPropertyCard extends AbstractCard {
    private final Set<ColorGroup> supportedGroups;

    public WildPropertyCard(String name, int monetaryValue, Set<ColorGroup> supportedGroups) {
        super(name, CardType.WILD_PROPERTY, monetaryValue);
        Objects.requireNonNull(supportedGroups, "supportedGroups");
        if (supportedGroups.isEmpty()) {
            throw new IllegalArgumentException("supportedGroups must not be empty");
        }
        this.supportedGroups = Collections.unmodifiableSet(EnumSet.copyOf(supportedGroups));
    }

    public Set<ColorGroup> getSupportedGroups() {
        return supportedGroups;
    }

    public boolean supports(ColorGroup colorGroup) {
        return supportedGroups.contains(colorGroup);
    }
}
