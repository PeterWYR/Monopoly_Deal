package com.monopolydeal.service;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;

public class ActionResolver {
    public void resolve(Game game, ActionCard actionCard) {
        // Detailed card effects will be added incrementally.
        game.getDiscardPile().addLast(actionCard);
    }
}
