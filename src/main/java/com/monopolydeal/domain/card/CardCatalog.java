package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Single source of truth for the deck's composition: how many of each card exist and with
 * what values/colours. Implemented as a Singleton since it is immutable reference data, but
 * every {@code create...} call returns brand-new card instances so games never share cards.
 */
public final class CardCatalog {
    private static final CardCatalog INSTANCE = new CardCatalog();

    private CardCatalog() {
    }

    public static CardCatalog getInstance() {
        return INSTANCE;
    }

    public List<Card> createFullDeck() {
        List<Card> cards = new ArrayList<>();
        addRuleCards(cards);
        addMoneyCards(cards);
        addPropertyCards(cards);
        addWildCards(cards);
        addActionCards(cards);
        addRentCards(cards);
        return List.copyOf(cards);
    }

    public List<Card> createPlayableDeck() {
        return createFullDeck().stream()
                .filter(card -> card.getType() != com.monopolydeal.domain.value.CardType.RULE)
                .toList();
    }

    public List<Card> starterSample() {
        return List.of(
                new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                new WildCard("Light Blue / Brown Wild", 1, EnumSet.of(PropertyColor.LIGHT_BLUE, PropertyColor.BROWN)),
                new MoneyCard("Money 5M", 5),
                new ActionCard("Pass Go", 1, ActionType.PASS_GO),
                new ActionCard("Just Say No", 4, ActionType.JUST_SAY_NO)
        );
    }

    private void addRuleCards(List<Card> cards) {
        repeat(cards, 4, () -> new RuleCard("Quick Start Rules"));
    }

    private void addMoneyCards(List<Card> cards) {
        repeat(cards, 6, () -> new MoneyCard("Money 1M", 1));
        repeat(cards, 5, () -> new MoneyCard("Money 2M", 2));
        repeat(cards, 3, () -> new MoneyCard("Money 3M", 3));
        repeat(cards, 3, () -> new MoneyCard("Money 4M", 4));
        repeat(cards, 2, () -> new MoneyCard("Money 5M", 5));
        repeat(cards, 1, () -> new MoneyCard("Money 10M", 10));
    }

    private void addPropertyCards(List<Card> cards) {
        cards.add(new PropertyCard("Mediterranean Avenue", 1, PropertyColor.BROWN));
        cards.add(new PropertyCard("Baltic Avenue", 1, PropertyColor.BROWN));

        cards.add(new PropertyCard("Oriental Avenue", 1, PropertyColor.LIGHT_BLUE));
        cards.add(new PropertyCard("Vermont Avenue", 1, PropertyColor.LIGHT_BLUE));
        cards.add(new PropertyCard("Connecticut Avenue", 1, PropertyColor.LIGHT_BLUE));

        cards.add(new PropertyCard("St. Charles Place", 2, PropertyColor.PINK));
        cards.add(new PropertyCard("States Avenue", 2, PropertyColor.PINK));
        cards.add(new PropertyCard("Virginia Avenue", 2, PropertyColor.PINK));

        cards.add(new PropertyCard("St. James Place", 2, PropertyColor.ORANGE));
        cards.add(new PropertyCard("Tennessee Avenue", 2, PropertyColor.ORANGE));
        cards.add(new PropertyCard("New York Avenue", 2, PropertyColor.ORANGE));

        cards.add(new PropertyCard("Kentucky Avenue", 3, PropertyColor.RED));
        cards.add(new PropertyCard("Indiana Avenue", 3, PropertyColor.RED));
        cards.add(new PropertyCard("Illinois Avenue", 3, PropertyColor.RED));

        cards.add(new PropertyCard("Atlantic Avenue", 3, PropertyColor.YELLOW));
        cards.add(new PropertyCard("Ventnor Avenue", 3, PropertyColor.YELLOW));
        cards.add(new PropertyCard("Marvin Gardens", 3, PropertyColor.YELLOW));

        cards.add(new PropertyCard("Pacific Avenue", 4, PropertyColor.GREEN));
        cards.add(new PropertyCard("North Carolina Avenue", 4, PropertyColor.GREEN));
        cards.add(new PropertyCard("Pennsylvania Avenue", 4, PropertyColor.GREEN));

        cards.add(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE));
        cards.add(new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE));

        cards.add(new PropertyCard("Reading Railroad", 2, PropertyColor.RAILROAD));
        cards.add(new PropertyCard("Pennsylvania Railroad", 2, PropertyColor.RAILROAD));
        cards.add(new PropertyCard("B&O Railroad", 2, PropertyColor.RAILROAD));
        cards.add(new PropertyCard("Short Line", 2, PropertyColor.RAILROAD));

        cards.add(new PropertyCard("Electric Company", 2, PropertyColor.UTILITY));
        cards.add(new PropertyCard("Water Works", 2, PropertyColor.UTILITY));
    }

    private void addWildCards(List<Card> cards) {
        cards.add(new WildCard("Dark Blue / Green Wild", 4, EnumSet.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN)));
        cards.add(new WildCard("Green / Railroad Wild", 4, EnumSet.of(PropertyColor.GREEN, PropertyColor.RAILROAD)));
        cards.add(new WildCard("Utility / Railroad Wild", 2, EnumSet.of(PropertyColor.UTILITY, PropertyColor.RAILROAD)));
        cards.add(new WildCard("Light Blue / Railroad Wild", 4, EnumSet.of(PropertyColor.LIGHT_BLUE, PropertyColor.RAILROAD)));
        cards.add(new WildCard("Light Blue / Brown Wild", 1, EnumSet.of(PropertyColor.LIGHT_BLUE, PropertyColor.BROWN)));
        repeat(cards, 2, () -> new WildCard("Pink / Orange Wild", 2, EnumSet.of(PropertyColor.PINK, PropertyColor.ORANGE)));
        repeat(cards, 2, () -> new WildCard("Red / Yellow Wild", 3, EnumSet.of(PropertyColor.RED, PropertyColor.YELLOW)));
        repeat(cards, 2, () -> new WildCard("Multi-Color Property Wild", 0, EnumSet.allOf(PropertyColor.class)));
    }

    private void addActionCards(List<Card> cards) {
        repeat(cards, 10, () -> new ActionCard("Pass Go", 1, ActionType.PASS_GO));
        repeat(cards, 2, () -> new ActionCard("Deal Breaker", 5, ActionType.DEAL_BREAKER));
        repeat(cards, 3, () -> new ActionCard("Just Say No", 4, ActionType.JUST_SAY_NO));
        repeat(cards, 3, () -> new ActionCard("Sly Deal", 3, ActionType.SLY_DEAL));
        repeat(cards, 3, () -> new ActionCard("Forced Deal", 3, ActionType.FORCED_DEAL));
        repeat(cards, 3, () -> new ActionCard("Debt Collector", 3, ActionType.DEBT_COLLECTOR));
        repeat(cards, 3, () -> new ActionCard("It's My Birthday", 2, ActionType.BIRTHDAY));
        repeat(cards, 2, () -> new ActionCard("Double The Rent", 1, ActionType.DOUBLE_RENT));
        repeat(cards, 3, () -> new ActionCard("House", 3, ActionType.HOUSE));
        repeat(cards, 2, () -> new ActionCard("Hotel", 4, ActionType.HOTEL));
    }

    private void addRentCards(List<Card> cards) {
        repeat(cards, 2, () -> new RentCard("Dark Blue / Green Rent", 1, EnumSet.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN)));
        repeat(cards, 2, () -> new RentCard("Red / Yellow Rent", 1, EnumSet.of(PropertyColor.RED, PropertyColor.YELLOW)));
        repeat(cards, 2, () -> new RentCard("Pink / Orange Rent", 1, EnumSet.of(PropertyColor.PINK, PropertyColor.ORANGE)));
        repeat(cards, 2, () -> new RentCard("Light Blue / Brown Rent", 1, EnumSet.of(PropertyColor.LIGHT_BLUE, PropertyColor.BROWN)));
        repeat(cards, 2, () -> new RentCard("Railroad / Utility Rent", 1, EnumSet.of(PropertyColor.RAILROAD, PropertyColor.UTILITY)));
        repeat(cards, 3, () -> new WildRentCard("Wild Rent", 3));
    }

    private void repeat(List<Card> cards, int count, CardSupplier supplier) {
        for (int i = 0; i < count; i++) {
            cards.add(supplier.create());
        }
    }

    @FunctionalInterface
    private interface CardSupplier {
        Card create();
    }
}
