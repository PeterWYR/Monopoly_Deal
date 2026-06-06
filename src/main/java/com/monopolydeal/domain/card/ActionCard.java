package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.CardType;

import java.util.Objects;

/**
 * An action card that triggers a special effect when played (Rent, Sly Deal, Deal Breaker,
 * House/Hotel, Just Say No, ...). The concrete effect is identified by {@link ActionType} and
 * carried out by {@code ActionResolver} in the service layer. Action cards are dual-purpose:
 * they may instead be banked for their {@link #getMonetaryValue()} as money.
 */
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
