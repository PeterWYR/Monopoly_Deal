package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.WildRentCard;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CardImageResolverTest {

    @Test
    void shouldResolveRepresentativePropertyImagesByColor() {
        assertEquals("WhiteChapelRoad.jpg", propertyImage(PropertyColor.BROWN));
        assertEquals("TheAngel.jpg", propertyImage(PropertyColor.LIGHT_BLUE));
        assertEquals("Northumb'd Avenue.jpg", propertyImage(PropertyColor.PINK));
        assertEquals("MarlboroughStreet.jpg", propertyImage(PropertyColor.ORANGE));
        assertEquals("TraflagarSquare.jpg", propertyImage(PropertyColor.RED));
        assertEquals("Piccadilly.jpg", propertyImage(PropertyColor.YELLOW));
    }

    @Test
    void shouldResolveWildRentImageForLocalAndNetworkCards() {
        assertEquals("Rent.jpg", CardImageResolver.fileNameFor(new WildRentCard("Wild Rent", 3)));
        assertEquals("Rent.jpg", CardImageResolver.fileNameFor(new ActionCard("Wild Rent", 3, ActionType.RENT)));
    }

    private static String propertyImage(PropertyColor color) {
        return CardImageResolver.fileNameFor(new PropertyCard("Fallback", color == PropertyColor.YELLOW ? 3 : 2, color));
    }
}
