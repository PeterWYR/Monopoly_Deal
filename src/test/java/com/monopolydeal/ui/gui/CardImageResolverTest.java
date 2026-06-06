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
        assertEquals("BalticAvenue.jpg", propertyImage(PropertyColor.BROWN));
        assertEquals("OrientalAvenue.jpg", propertyImage(PropertyColor.LIGHT_BLUE));
        assertEquals("VirginiaAvenue.jpg", propertyImage(PropertyColor.PINK));
        assertEquals("TennesseeAvenue.jpg", propertyImage(PropertyColor.ORANGE));
        assertEquals("IllinoisAvenue.jpg", propertyImage(PropertyColor.RED));
        assertEquals("MarvinGardens.jpg", propertyImage(PropertyColor.YELLOW));
    }

    @Test
    void shouldResolveExactPropertyImagesBeforeColorFallback() {
        assertEquals("MediterraneanAvenue.jpg", CardImageResolver.fileNameFor(
                new PropertyCard("Mediterranean Avenue", 1, PropertyColor.BROWN)));
        assertEquals("VermontAvenue.jpg", CardImageResolver.fileNameFor(
                new PropertyCard("Vermont Avenue", 1, PropertyColor.LIGHT_BLUE)));
        assertEquals("ParkPlace.jpg", CardImageResolver.fileNameFor(
                new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE)));
        assertEquals("ElectricCompany.jpg", CardImageResolver.fileNameFor(
                new PropertyCard("Electric Company", 2, PropertyColor.UTILITY)));
    }

    @Test
    void shouldResolveWildRentImageForLocalAndNetworkCards() {
        assertEquals("WildRent.jpg", CardImageResolver.fileNameFor(new WildRentCard("Wild Rent", 3)));
        assertEquals("WildRent.jpg", CardImageResolver.fileNameFor(new ActionCard("Wild Rent", 3, ActionType.RENT)));
    }

    private static String propertyImage(PropertyColor color) {
        return CardImageResolver.fileNameFor(new PropertyCard("Fallback", color == PropertyColor.YELLOW ? 3 : 2, color));
    }
}
