package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.CardType;

public class RuleCard extends AbstractCard {
    public RuleCard(String name) {
        super(name, CardType.RULE, 0);
    }
}
