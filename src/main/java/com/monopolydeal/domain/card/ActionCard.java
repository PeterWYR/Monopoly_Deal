package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.CardType;

import java.util.Objects;

public class ActionCard extends AbstractCard {
    private final ActionType actionType;

    public ActionCard(String name, int monetaryValue, ActionType actionType) {
        super(name, CardType.ACTION, monetaryValue);
        this.actionType = Objects.requireNonNull(actionType, "actionType");
    }

    public ActionType getActionType() {
        return actionType;
    }
}
