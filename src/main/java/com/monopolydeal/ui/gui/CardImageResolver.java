package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.RentCard;
import com.monopolydeal.domain.card.WildCard;
import com.monopolydeal.domain.card.WildRentCard;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.PropertyColor;
import javafx.scene.image.Image;

import java.net.URL;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

final class CardImageResolver {
    private static final String CARD_RESOURCE_DIR = "/com/monopolydeal/ui/cards/";
    private static final Map<String, String> CARD_NAME_IMAGES = new HashMap<>();
    private static final Map<ActionType, String> ACTION_IMAGES = new EnumMap<>(ActionType.class);
    private static final Map<PropertyColor, String> PROPERTY_COLOR_IMAGES = new EnumMap<>(PropertyColor.class);
    private static final Map<Integer, String> MONEY_IMAGES = new HashMap<>();
    private static final Map<String, Image> IMAGE_CACHE = new HashMap<>();

    static {
        CARD_NAME_IMAGES.put(normalize("Quick Start Rules"), "Tips&Rules.jpg");
        CARD_NAME_IMAGES.put(normalize("Water Works"), "WaterWorks.jpg");
        CARD_NAME_IMAGES.put(normalize("Whitechapel Road"), "WhiteChapelRoad.jpg");
        CARD_NAME_IMAGES.put(normalize("The Angel Islington"), "TheAngel.jpg");
        CARD_NAME_IMAGES.put(normalize("Northumberland Avenue"), "Northumb'd Avenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Marlborough Street"), "MarlboroughStreet.jpg");
        CARD_NAME_IMAGES.put(normalize("Trafalgar Square"), "TraflagarSquare.jpg");
        CARD_NAME_IMAGES.put(normalize("Piccadilly"), "Piccadilly.jpg");
        CARD_NAME_IMAGES.put(normalize("Bond Street"), "BondStreet.jpg");
        CARD_NAME_IMAGES.put(normalize("Mayfair"), "MayFair.jpg");
        CARD_NAME_IMAGES.put(normalize("Marylebone Station"), "MaryleboneStation.jpg");
        CARD_NAME_IMAGES.put(normalize("Wild Rent"), "Rent.jpg");

        MONEY_IMAGES.put(1, "While1M.jpg");
        MONEY_IMAGES.put(2, "Pink2M.jpg");
        MONEY_IMAGES.put(3, "Blue3M.jpg");
        MONEY_IMAGES.put(4, "Green4M.jpg");
        MONEY_IMAGES.put(5, "Purple5M.jpg");
        MONEY_IMAGES.put(10, "Orange10M.jpg");

        ACTION_IMAGES.put(ActionType.PASS_GO, "PassGo.jpg");
        ACTION_IMAGES.put(ActionType.BIRTHDAY, "Birthday.jpg");
        ACTION_IMAGES.put(ActionType.DEAL_BREAKER, "DealBreaker.jpg");
        ACTION_IMAGES.put(ActionType.FORCED_DEAL, "ForcedDeal.jpg");
        ACTION_IMAGES.put(ActionType.JUST_SAY_NO, "JustSayNo.jpg");
        ACTION_IMAGES.put(ActionType.SLY_DEAL, "SlyDeal.jpg");
        ACTION_IMAGES.put(ActionType.DEBT_COLLECTOR, "DebtCollector.jpg");
        ACTION_IMAGES.put(ActionType.DOUBLE_RENT, "DoubleTheRent.jpg");
        ACTION_IMAGES.put(ActionType.HOUSE, "ActionHouse.jpg");
        ACTION_IMAGES.put(ActionType.HOTEL, "Hotel.jpg");

        PROPERTY_COLOR_IMAGES.put(PropertyColor.BROWN, "WhiteChapelRoad.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.LIGHT_BLUE, "TheAngel.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.PINK, "Northumb'd Avenue.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.ORANGE, "MarlboroughStreet.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.RED, "TraflagarSquare.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.YELLOW, "Piccadilly.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.GREEN, "BondStreet.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.DARK_BLUE, "MayFair.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.RAILROAD, "MaryleboneStation.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.UTILITY, "WaterWorks.jpg");
    }

    private CardImageResolver() {
    }

    static Optional<Image> imageFor(Card card) {
        String fileName = fileNameFor(card);
        if (fileName == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(load(fileName));
    }

    static String fileNameFor(Card card) {
        String nameMatch = CARD_NAME_IMAGES.get(normalize(card.getName()));
        if (nameMatch != null) {
            return nameMatch;
        }
        if (card.getType() == CardType.MONEY) {
            return MONEY_IMAGES.get(card.getMonetaryValue());
        }
        if (card instanceof WildRentCard) {
            return "Rent.jpg";
        }
        if (card instanceof RentCard rentCard) {
            return rentImage(rentCard.getApplicableColors());
        }
        if (card instanceof WildCard wildCard) {
            return wildPropertyImage(wildCard.getSupportedColors());
        }
        if (card instanceof PropertyCard propertyCard) {
            return PROPERTY_COLOR_IMAGES.get(propertyCard.getPropertyColor());
        }
        if (card instanceof ActionCard actionCard) {
            return ACTION_IMAGES.get(actionCard.getActionType());
        }
        if (card.getType() == CardType.RULE) {
            return "Tips&Rules.jpg";
        }
        return null;
    }

    private static String rentImage(Set<PropertyColor> colors) {
        if (colors.contains(PropertyColor.DARK_BLUE) && colors.contains(PropertyColor.GREEN)) {
            return "RentBlueGreen.jpg";
        }
        if (colors.contains(PropertyColor.RED) && colors.contains(PropertyColor.YELLOW)) {
            return "RentRedYellow.jpg";
        }
        if (colors.contains(PropertyColor.PINK) && colors.contains(PropertyColor.ORANGE)) {
            return "RentPinkOrange.jpg";
        }
        if (colors.contains(PropertyColor.LIGHT_BLUE) && colors.contains(PropertyColor.BROWN)) {
            return "RentBrownLightblue.jpg";
        }
        if (colors.contains(PropertyColor.RAILROAD) && colors.contains(PropertyColor.UTILITY)) {
            return "RentLightgreenBlack.jpg";
        }
        return null;
    }

    private static String wildPropertyImage(Set<PropertyColor> colors) {
        if (colors.size() == PropertyColor.values().length) {
            return "WildPropertySet.jpg";
        }
        if (colors.contains(PropertyColor.DARK_BLUE) && colors.contains(PropertyColor.GREEN)) {
            return "BlueGreen.jpg";
        }
        if (colors.contains(PropertyColor.GREEN) && colors.contains(PropertyColor.RAILROAD)) {
            return "GreenBlack.jpg";
        }
        if (colors.contains(PropertyColor.UTILITY) && colors.contains(PropertyColor.RAILROAD)) {
            return "LightgreenBlack.jpg";
        }
        if (colors.contains(PropertyColor.LIGHT_BLUE) && colors.contains(PropertyColor.RAILROAD)) {
            return "LightblueBlack.jpg";
        }
        if (colors.contains(PropertyColor.LIGHT_BLUE) && colors.contains(PropertyColor.BROWN)) {
            return "LightblueBrown.jpg";
        }
        if (colors.contains(PropertyColor.PINK) && colors.contains(PropertyColor.ORANGE)) {
            return "PinkOrange.jpg";
        }
        if (colors.contains(PropertyColor.RED) && colors.contains(PropertyColor.YELLOW)) {
            return "RedYellow.jpg";
        }
        return null;
    }

    private static Image load(String fileName) {
        return IMAGE_CACHE.computeIfAbsent(fileName, CardImageResolver::loadUncached);
    }

    private static Image loadUncached(String fileName) {
        URL resource = CardImageResolver.class.getResource(CARD_RESOURCE_DIR + fileName);
        if (resource == null) {
            return null;
        }
        return new Image(resource.toExternalForm(), true);
    }

    private static String normalize(String value) {
        return value.toLowerCase().replaceAll("[^a-z0-9]", "");
    }
}