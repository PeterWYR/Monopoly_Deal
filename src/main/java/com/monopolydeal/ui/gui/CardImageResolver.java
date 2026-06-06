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

/**
 * Maps a domain {@link Card} to its artwork file under the card-images resource folder, and caches
 * the loaded {@link Image}s. Lookup falls back from specific to generic (exact card name → action
 * type → property colour → money value) so every card resolves to some image.
 */
final class CardImageResolver {
    private static final String CARD_RESOURCE_DIR = "/com/monopolydeal/ui/cards/";
    private static final Map<String, String> CARD_NAME_IMAGES = new HashMap<>();
    private static final Map<ActionType, String> ACTION_IMAGES = new EnumMap<>(ActionType.class);
    private static final Map<PropertyColor, String> PROPERTY_COLOR_IMAGES = new EnumMap<>(PropertyColor.class);
    private static final Map<Integer, String> MONEY_IMAGES = new HashMap<>();
    private static final Map<String, Image> IMAGE_CACHE = new HashMap<>();

    static {
        CARD_NAME_IMAGES.put(normalize("Quick Start Rules"), "Tips&Rules.jpg");
        CARD_NAME_IMAGES.put(normalize("Mediterranean Avenue"), "MediterraneanAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Baltic Avenue"), "BalticAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Oriental Avenue"), "OrientalAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Vermont Avenue"), "VermontAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Connecticut Avenue"), "ConnecticutAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("St. Charles Place"), "StCharlesPlace.jpg");
        CARD_NAME_IMAGES.put(normalize("States Avenue"), "StatesAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Virginia Avenue"), "VirginiaAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("St. James Place"), "StJamesPlace.jpg");
        CARD_NAME_IMAGES.put(normalize("Tennessee Avenue"), "TennesseeAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("New York Avenue"), "NewYorkAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Kentucky Avenue"), "KentuckyAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Indiana Avenue"), "IndianaAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Illinois Avenue"), "IllinoisAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Atlantic Avenue"), "AtlanticAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Ventnor Avenue"), "VentnorAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Marvin Gardens"), "MarvinGardens.jpg");
        CARD_NAME_IMAGES.put(normalize("Pacific Avenue"), "PacificAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("North Carolina Avenue"), "NorthCarolinaAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Pennsylvania Avenue"), "PennsylvaniaAvenue.jpg");
        CARD_NAME_IMAGES.put(normalize("Park Place"), "ParkPlace.jpg");
        CARD_NAME_IMAGES.put(normalize("Boardwalk"), "Boardwalk.jpg");
        CARD_NAME_IMAGES.put(normalize("Reading Railroad"), "ReadingRailroad.jpg");
        CARD_NAME_IMAGES.put(normalize("Pennsylvania Railroad"), "PennsylvaniaRailroad.jpg");
        CARD_NAME_IMAGES.put(normalize("B&O Railroad"), "BandORailroad.jpg");
        CARD_NAME_IMAGES.put(normalize("Short Line"), "ShortLine.jpg");
        CARD_NAME_IMAGES.put(normalize("Water Works"), "WaterWorks.jpg");
        CARD_NAME_IMAGES.put(normalize("Electric Company"), "ElectricCompany.jpg");
        CARD_NAME_IMAGES.put(normalize("Wild Rent"), "WildRent.jpg");

        MONEY_IMAGES.put(1, "Money1M.jpg");
        MONEY_IMAGES.put(2, "Money2M.jpg");
        MONEY_IMAGES.put(3, "Money3M.jpg");
        MONEY_IMAGES.put(4, "Money4M.jpg");
        MONEY_IMAGES.put(5, "Money5M.jpg");
        MONEY_IMAGES.put(10, "Money10M.jpg");

        ACTION_IMAGES.put(ActionType.PASS_GO, "PassGo.jpg");
        ACTION_IMAGES.put(ActionType.RENT, "WildRent.jpg");
        ACTION_IMAGES.put(ActionType.BIRTHDAY, "ItsMyBirthday.jpg");
        ACTION_IMAGES.put(ActionType.DEAL_BREAKER, "DealBreaker.jpg");
        ACTION_IMAGES.put(ActionType.FORCED_DEAL, "ForcedDeal.jpg");
        ACTION_IMAGES.put(ActionType.JUST_SAY_NO, "JustSayNo.jpg");
        ACTION_IMAGES.put(ActionType.SLY_DEAL, "SlyDeal.jpg");
        ACTION_IMAGES.put(ActionType.DEBT_COLLECTOR, "DebtCollector.jpg");
        ACTION_IMAGES.put(ActionType.DOUBLE_RENT, "DoubleTheRent.jpg");
        ACTION_IMAGES.put(ActionType.HOUSE, "House.jpg");
        ACTION_IMAGES.put(ActionType.HOTEL, "Hotel.jpg");

        PROPERTY_COLOR_IMAGES.put(PropertyColor.BROWN, "BalticAvenue.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.LIGHT_BLUE, "OrientalAvenue.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.PINK, "VirginiaAvenue.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.ORANGE, "TennesseeAvenue.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.RED, "IllinoisAvenue.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.YELLOW, "MarvinGardens.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.GREEN, "PennsylvaniaAvenue.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.DARK_BLUE, "Boardwalk.jpg");
        PROPERTY_COLOR_IMAGES.put(PropertyColor.RAILROAD, "PennsylvaniaRailroad.jpg");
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
            return "WildRent.jpg";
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
            return "RentLightBlueBrown.jpg";
        }
        if (colors.contains(PropertyColor.RAILROAD) && colors.contains(PropertyColor.UTILITY)) {
            return "RentRailroadUtility.jpg";
        }
        return null;
    }

    private static String wildPropertyImage(Set<PropertyColor> colors) {
        if (colors.size() == PropertyColor.values().length) {
            return "MultiColorPropertyWild.jpg";
        }
        if (colors.contains(PropertyColor.DARK_BLUE) && colors.contains(PropertyColor.GREEN)) {
            return "WildBlueGreen.jpg";
        }
        if (colors.contains(PropertyColor.GREEN) && colors.contains(PropertyColor.RAILROAD)) {
            return "WildGreenRailroad.jpg";
        }
        if (colors.contains(PropertyColor.UTILITY) && colors.contains(PropertyColor.RAILROAD)) {
            return "WildUtilityRailroad.jpg";
        }
        if (colors.contains(PropertyColor.LIGHT_BLUE) && colors.contains(PropertyColor.RAILROAD)) {
            return "WildLightBlueRailroad.jpg";
        }
        if (colors.contains(PropertyColor.LIGHT_BLUE) && colors.contains(PropertyColor.BROWN)) {
            return "WildLightBlueBrown.jpg";
        }
        if (colors.contains(PropertyColor.PINK) && colors.contains(PropertyColor.ORANGE)) {
            return "WildOrangePink.jpg";
        }
        if (colors.contains(PropertyColor.RED) && colors.contains(PropertyColor.YELLOW)) {
            return "WildRedYellow.jpg";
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