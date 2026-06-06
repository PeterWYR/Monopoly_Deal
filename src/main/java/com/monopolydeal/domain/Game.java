package com.monopolydeal.domain;

import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.Deck;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.state.TurnState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * Aggregate root of the domain: the single object that owns all mutable game state — the
 * players, the draw deck, the discard pile, whose turn it is, and the current phase. It only
 * holds and guards state (turn rotation, action counter, finishing the game); the actual rules
 * live in the service layer ({@code TurnManager}, {@code ActionResolver}, ...), which read and
 * mutate this object. Monopoly Deal supports 2–5 players, enforced in the constructor.
 */
public class Game {
    private final List<Player> players;
    private final Deck deck;
    private final Deque<Card> discardPile = new ArrayDeque<>();
    private int currentPlayerIndex;
    /** Counts cards played this turn; a turn allows at most 3 actions. */
    private int actionsPlayedThisTurn;
    private GameState gameState = GameState.NOT_STARTED;
    private TurnState turnState = TurnState.DRAW;
    private Player winner;

    public Game(List<Player> players, Deck deck) {
        if (players == null || players.size() < 2 || players.size() > 5) {
            throw new IllegalArgumentException("Game requires 2 to 5 players");
        }
        this.players = new ArrayList<>(players);
        this.deck = Objects.requireNonNull(deck, "deck");
    }

    public List<Player> getPlayers() {
        return List.copyOf(players);
    }

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public Deck getDeck() {
        return deck;
    }

    public Deque<Card> getDiscardPile() {
        return discardPile;
    }

    public int getActionsPlayedThisTurn() {
        return actionsPlayedThisTurn;
    }

    public void incrementActionsPlayedThisTurn() {
        actionsPlayedThisTurn++;
    }

    public void resetActionsPlayedThisTurn() {
        actionsPlayedThisTurn = 0;
    }

    public GameState getGameState() {
        return gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = Objects.requireNonNull(gameState, "gameState");
    }

    public TurnState getTurnState() {
        return turnState;
    }

    public void setTurnState(TurnState turnState) {
        this.turnState = Objects.requireNonNull(turnState, "turnState");
    }

    public Player getWinner() {
        return winner;
    }

    public void finish(Player winner) {
        if (!players.contains(winner)) {
            throw new IllegalArgumentException("Winner must be a player in this game");
        }
        this.winner = Objects.requireNonNull(winner, "winner");
        this.gameState = GameState.FINISHED;
        this.turnState = TurnState.GAME_OVER;
    }

    /** Advances the turn to the next player (wrapping around) and resets to the DRAW phase. */
    public void moveToNextPlayer() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        resetActionsPlayedThisTurn();
        turnState = TurnState.DRAW;
    }
}
