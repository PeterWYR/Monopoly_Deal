package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.ActionType;

public class WildRentCard extends ActionCard {
    public WildRentCard(String name, int monetaryValue) {
        super(name, monetaryValue, ActionType.RENT);
    }
}
