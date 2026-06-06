package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.CardType;

/** Non-playable "Quick Start Rules" card; filtered out of the playable deck. */
public class RuleCard extends AbstractCard {
    public RuleCard(String name) {
        super(name, CardType.RULE, 0);
    }
}
