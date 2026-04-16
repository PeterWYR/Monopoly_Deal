package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.CardType;

public class MoneyCard extends AbstractCard {
    public MoneyCard(String name, int monetaryValue) {
        super(name, CardType.MONEY, monetaryValue);
    }
}
