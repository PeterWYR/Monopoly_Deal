package com.monopolydeal.facade;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.player.HumanPlayer;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.observer.GameEvent;
import com.monopolydeal.observer.GameEventPublisher;
import com.monopolydeal.service.DeckFactory;
import com.monopolydeal.service.TurnManager;

import java.util.List;

public class GameFacade {
    private final DeckFactory deckFactory;
    private final TurnManager turnManager;
    private final GameEventPublisher eventPublisher;
    private Game game;

    public GameFacade(DeckFactory deckFactory, TurnManager turnManager, GameEventPublisher eventPublisher) {
        this.deckFactory = deckFactory;
        this.turnManager = turnManager;
        this.eventPublisher = eventPublisher;
    }

    public Game startNewGame(List<String> playerNames) {
        List<Player> players = playerNames.stream()
                .map(HumanPlayer::new)
                .map(Player.class::cast)
                .toList();
        game = new Game(players, deckFactory.createPlayableDeck());
        turnManager.startGame(game);
        eventPublisher.publish(new GameEvent("GAME_STARTED", "Game started with " + players.size() + " players"));
        return game;
    }

    public Game getGame() {
        return game;
    }

    public void drawForCurrentPlayer() {
        turnManager.drawForTurn(game);
        eventPublisher.publish(new GameEvent("CARDS_DRAWN", game.getCurrentPlayer().getName() + " drew cards"));
    }

    public void endTurn() {
        turnManager.endTurn(game);
        eventPublisher.publish(new GameEvent("TURN_ENDED", "Next player: " + game.getCurrentPlayer().getName()));
    }
}
