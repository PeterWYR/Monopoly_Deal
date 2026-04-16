package com.monopolydeal.service;

import com.monopolydeal.domain.Game;

public class MoveValidator {
    public boolean canPlayAction(Game game) {
        return game.getActionsPlayedThisTurn() < 3;
    }
}
