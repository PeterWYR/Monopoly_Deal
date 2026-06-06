package com.monopolydeal.service;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.state.TurnState;

/**
 * Drives the turn lifecycle and advances the game through its phases (DRAW → ACTION → DISCARD).
 * It deals the opening hands, draws cards at the start of a turn, counts the (max 3) actions
 * played, and handles discarding down to the 7-card hand limit before passing to the next player.
 * It owns the "when" of a turn; {@link ActionResolver} owns the "what" of each action.
 */
public class TurnManager {

    private static final int MAX_HAND_SIZE = 7;
    private static final int MAX_ACTIONS_PER_TURN = 3;
    private static final int INITIAL_DEAL_SIZE = 5;
    private static final int NORMAL_DRAW_COUNT = 2;
    // Drawing on an empty hand replenishes 5 cards instead of the usual 2 (official rule).
    private static final int EMPTY_HAND_DRAW_COUNT = 5;

    public void startGame(Game game) {
        if (game.getGameState() != GameState.NOT_STARTED) {
            throw new IllegalStateException("Game has already started");
        }
        dealInitialHands(game);
        game.setGameState(GameState.IN_PROGRESS);
        game.setTurnState(TurnState.DRAW);
    }

    public void drawForTurn(Game game) {
        requireInProgress(game);
        if (game.getTurnState() != TurnState.DRAW) {
            throw new IllegalStateException(
                    "Cards can only be drawn during the draw phase"
            );
        }
        Player currentPlayer = game.getCurrentPlayer();
        int drawCount =
                currentPlayer.getHandSize() == 0
                        ? EMPTY_HAND_DRAW_COUNT
                        : NORMAL_DRAW_COUNT;
        drawCards(game, currentPlayer, drawCount);
        game.setTurnState(TurnState.ACTION);
    }

    public void recordAction(Game game) {
        recordActions(game, 1);
    }

    public void recordActions(Game game, int actionCount) {
        requireCanRecordActions(game, actionCount);
        for (int i = 0; i < actionCount; i++) {
            game.incrementActionsPlayedThisTurn();
        }
        if (game.getActionsPlayedThisTurn() >= MAX_ACTIONS_PER_TURN) {
            game.setTurnState(TurnState.DISCARD);
        }
    }

    public void requireCanRecordActions(Game game, int actionCount) {
        requireInProgress(game);
        if (actionCount <= 0) {
            throw new IllegalArgumentException("Action count must be positive");
        }
        if (game.getTurnState() != TurnState.ACTION) {
            throw new IllegalStateException(
                    "Actions can only be recorded during the action phase"
            );
        }
        if (
                game.getActionsPlayedThisTurn() + actionCount > MAX_ACTIONS_PER_TURN
        ) {
            throw new IllegalStateException(
                    "Not enough actions remaining this turn"
            );
        }
    }

    public void discardCard(Game game, Card card) {
        requireInProgress(game);
        if (game.getTurnState() != TurnState.DISCARD) {
            throw new IllegalStateException(
                    "Cards can only be discarded during the discard phase"
            );
        }
        Player current = game.getCurrentPlayer();
        current.removeFromHand(card);
        game.getDiscardPile().addLast(card);
        // Stay in the DISCARD phase until the hand is back within the 7-card limit; only then
        // does the turn pass on.
        if (current.getHandSize() <= MAX_HAND_SIZE) {
            game.moveToNextPlayer();
        }
    }

    public void endTurn(Game game) {
        requireInProgress(game);
        if (game.getTurnState() == TurnState.DRAW) {
            throw new IllegalStateException("Cannot end turn before drawing");
        }
        if (game.getCurrentPlayer().getHandSize() > MAX_HAND_SIZE) {
            game.setTurnState(TurnState.DISCARD);
            return;
        }
        game.moveToNextPlayer();
    }

    private void dealInitialHands(Game game) {
        for (Player player : game.getPlayers()) {
            drawCards(game, player, INITIAL_DEAL_SIZE);
        }
    }

    private void drawCards(Game game, Player player, int amount) {
        for (int i = 0; i < amount && !game.getDeck().isEmpty(); i++) {
            Card card = game.getDeck().draw();
            player.draw(card);
        }
    }

    private void requireInProgress(Game game) {
        if (game.getGameState() != GameState.IN_PROGRESS) {
            throw new IllegalStateException("Game is not in progress");
        }
    }
}
