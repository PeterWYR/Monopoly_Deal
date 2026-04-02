package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.CardType;

public interface Card {
    String getName();

    CardType getType();

    int getMonetaryValue();
}
