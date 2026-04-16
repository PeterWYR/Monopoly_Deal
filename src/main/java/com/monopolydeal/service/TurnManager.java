package com.monopolydeal.service;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.state.TurnState;

public class TurnManager {
    public void startGame(Game game) {
        dealInitialHands(game);
        game.setGameState(GameState.IN_PROGRESS);
        game.setTurnState(TurnState.DRAW);
    }

    public void drawForTurn(Game game) {
        Player currentPlayer = game.getCurrentPlayer();
        int drawCount = currentPlayer.getHandSize() == 0 ? 5 : 2;
        drawCards(game, currentPlayer, drawCount);
        game.setTurnState(TurnState.ACTION);
    }

    public void recordAction(Game game) {
        game.incrementActionsPlayedThisTurn();
        if (game.getActionsPlayedThisTurn() >= 3) {
            game.setTurnState(TurnState.DISCARD);
        }
    }

    public void endTurn(Game game) {
        game.moveToNextPlayer();
    }

    private void dealInitialHands(Game game) {
        for (Player player : game.getPlayers()) {
            drawCards(game, player, 5);
        }
    }

    private void drawCards(Game game, Player player, int amount) {
        for (int i = 0; i < amount && !game.getDeck().isEmpty(); i++) {
            Card card = game.getDeck().removeFirst();
            player.draw(card);
        }
    }
}
