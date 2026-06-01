package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.WildCard;
import com.monopolydeal.domain.value.PropertyColor;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GuiDialogsTest {

    @Test
    void shouldShowSinglePropertyColorInCardLabel() {
        PropertyCard property = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);

        assertEquals("Park Place (PROPERTY, DARK BLUE, 4M)", GuiDialogs.cardLabel(property));
    }

    @Test
    void shouldShowWildPropertyColorsInCardLabel() {
        WildCard wild = new WildCard("Wild Property", 2, Set.of(PropertyColor.GREEN, PropertyColor.DARK_BLUE));

        assertEquals("Wild Property (WILD PROPERTY, DARK BLUE/GREEN, 2M)", GuiDialogs.cardLabel(wild));
    }
}
