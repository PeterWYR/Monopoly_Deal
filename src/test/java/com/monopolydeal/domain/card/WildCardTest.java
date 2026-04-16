package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.PropertyColor;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WildCardTest {

    @Test
    void shouldSupportConfiguredPropertyColorsOnly() {
        WildCard card = new WildCard(
                "Railroad / Utility Wild",
                4,
                EnumSet.of(PropertyColor.RAILROAD, PropertyColor.UTILITY)
        );

        assertTrue(card.supports(PropertyColor.RAILROAD));
        assertTrue(card.supports(PropertyColor.UTILITY));
        assertFalse(card.supports(PropertyColor.GREEN));
    }
}
