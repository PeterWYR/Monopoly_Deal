package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.ColorGroup;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WildPropertyCardTest {

    @Test
    void shouldSupportConfiguredColorGroupsOnly() {
        WildPropertyCard card = new WildPropertyCard(
                "Railroad / Utility Wild",
                4,
                EnumSet.of(ColorGroup.RAILROAD, ColorGroup.UTILITY)
        );

        assertTrue(card.supports(ColorGroup.RAILROAD));
        assertTrue(card.supports(ColorGroup.UTILITY));
        assertFalse(card.supports(ColorGroup.GREEN));
    }
}
