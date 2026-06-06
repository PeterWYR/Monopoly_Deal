package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.ActionType;

/** Rent card with no colour restriction: can charge rent on any colour the owner holds. */
public class WildRentCard extends ActionCard {
    public WildRentCard(String name, int monetaryValue) {
        super(name, monetaryValue, ActionType.RENT);
    }
}
