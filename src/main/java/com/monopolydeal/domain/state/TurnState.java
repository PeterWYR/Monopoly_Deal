package com.monopolydeal.domain.state;

/** Phases within a single turn: draw 2 cards, play up to 3 actions, then discard down to 7. */
public enum TurnState {
    DRAW,
    ACTION,
    DISCARD,
    GAME_OVER
}
