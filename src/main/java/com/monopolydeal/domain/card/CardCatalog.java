package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.EnumSet;
import java.util.List;

public final class CardCatalog {
    private static final CardCatalog INSTANCE = new CardCatalog();

    private CardCatalog() {
    }

    public static CardCatalog getInstance() {
        return INSTANCE;
    }

    public List<Card> starterSample() {
        return List.of(
                new PropertyCard("Park Lane", 4, PropertyColor.DARK_BLUE),
                new PropertyCard("Mayfair", 4, PropertyColor.DARK_BLUE),
                new WildCard("Light Blue / Brown Wild", 1, EnumSet.of(PropertyColor.LIGHT_BLUE, PropertyColor.BROWN)),
                new MoneyCard("Money 5M", 5),
                new ActionCard("Pass Go", 1, ActionType.PASS_GO),
                new ActionCard("Just Say No", 4, ActionType.JUST_SAY_NO)
        );
    }
}
