package com.monopolydeal.service;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.HumanPlayer;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.state.TurnState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TurnManagerTest {

    // --- Existing turn flow tests ---

    @Test
    void shouldDealInitialHandsWhenStartingGame() {
        Game game = new Game(players(), new DeckFactory().createPlayableDeck());

        new TurnManager().startGame(game);

        assertEquals(GameState.IN_PROGRESS, game.getGameState());
        assertEquals(TurnState.DRAW, game.getTurnState());
        assertEquals(5, game.getPlayers().getFirst().getHandSize());
        assertEquals(5, game.getPlayers().get(1).getHandSize());
        assertEquals(96, game.getDeck().size());
    }

    @Test
    void shouldDrawTwoCardsForTurnWhenPlayerHasCards() {
        Game game = startedGame();
        Player currentPlayer = game.getCurrentPlayer();

        new TurnManager().drawForTurn(game);

        assertEquals(7, currentPlayer.getHandSize());
        assertEquals(94, game.getDeck().size());
        assertEquals(TurnState.ACTION, game.getTurnState());
    }

    @Test
    void shouldDrawFiveCardsWhenCurrentPlayerHandIsEmpty() {
        Game game = startedGame();
        Player currentPlayer = game.getCurrentPlayer();
        currentPlayer.getHand().forEach(currentPlayer::bank);

        new TurnManager().drawForTurn(game);

        assertEquals(5, currentPlayer.getHandSize());
        assertEquals(91, game.getDeck().size());
        assertEquals(TurnState.ACTION, game.getTurnState());
    }

    @Test
    void shouldMoveToDiscardPhaseAfterThreeActions() {
        Game game = startedGame();
        TurnManager turnManager = new TurnManager();
        turnManager.drawForTurn(game);

        turnManager.recordAction(game);
        turnManager.recordAction(game);
        turnManager.recordAction(game);

        assertEquals(3, game.getActionsPlayedThisTurn());
        assertEquals(TurnState.DISCARD, game.getTurnState());
    }

    @Test
    void shouldResetTurnWhenEndingTurn() {
        Game game = startedGame();
        TurnManager turnManager = new TurnManager();
        Player firstPlayer = game.getCurrentPlayer();
        turnManager.drawForTurn(game);
        turnManager.recordAction(game);

        turnManager.endTurn(game);

        assertEquals(game.getPlayers().get(1), game.getCurrentPlayer());
        assertEquals(0, game.getActionsPlayedThisTurn());
        assertEquals(TurnState.DRAW, game.getTurnState());
        assertEquals(firstPlayer, game.getPlayers().getFirst());
    }

    @Test
    void shouldRejectDrawingOutsideDrawPhase() {
        Game game = startedGame();
        TurnManager turnManager = new TurnManager();
        turnManager.drawForTurn(game);

        assertThrows(IllegalStateException.class, () -> turnManager.drawForTurn(game));
    }

    @Test
    void shouldRejectEndingTurnBeforeDrawPhaseCompletes() {
        Game game = startedGame();

        assertThrows(IllegalStateException.class, () -> new TurnManager().endTurn(game));
    }

    // --- Discard-to-7 tests ---

    @Test
    void shouldAllowEndTurnWithExactlySevenCards() {
        Game game = startedGame();
        TurnManager turnManager = new TurnManager();
        turnManager.drawForTurn(game);

        assertEquals(7, game.getCurrentPlayer().getHandSize());

        turnManager.endTurn(game);
        assertEquals(game.getPlayers().get(1), game.getCurrentPlayer());
    }

    @Test
    void shouldRejectEndTurnWhenHandExceedsSevenCards() {
        Game game = startedGame();
        TurnManager turnManager = new TurnManager();
        turnManager.drawForTurn(game);

        // Manually add an extra card to push hand to 8
        game.getCurrentPlayer().draw(game.getDeck().draw());
        assertEquals(8, game.getCurrentPlayer().getHandSize());

        assertThrows(IllegalStateException.class, () -> turnManager.endTurn(game));
        assertEquals(TurnState.DISCARD, game.getTurnState());
    }

    @Test
    void shouldTransitionToDiscardPhaseWhenEndTurnRejected() {
        Game game = startedGame();
        TurnManager turnManager = new TurnManager();
        turnManager.drawForTurn(game);
        game.getCurrentPlayer().draw(game.getDeck().draw());

        assertEquals(TurnState.ACTION, game.getTurnState());

        assertThrows(IllegalStateException.class, () -> turnManager.endTurn(game));
        assertEquals(TurnState.DISCARD, game.getTurnState());
    }

    @Test
    void shouldAllowDiscardDuringDiscardPhase() {
        Game game = startedGame();
        TurnManager turnManager = new TurnManager();
        turnManager.drawForTurn(game);
        game.getCurrentPlayer().draw(game.getDeck().draw());

        // Force into discard phase
        assertThrows(IllegalStateException.class, () -> turnManager.endTurn(game));

        Card toDiscard = game.getCurrentPlayer().getHand().getFirst();
        turnManager.discardCard(game, toDiscard);

        assertEquals(7, game.getCurrentPlayer().getHandSize());
        assertTrue(game.getDiscardPile().contains(toDiscard));
    }

    @Test
    void shouldAllowEndTurnAfterDiscardingToSeven() {
        Game game = startedGame();
        TurnManager turnManager = new TurnManager();
        turnManager.drawForTurn(game);
        game.getCurrentPlayer().draw(game.getDeck().draw());

        // Force into discard phase
        assertThrows(IllegalStateException.class, () -> turnManager.endTurn(game));

        // Discard one card to get back to 7
        Card toDiscard = game.getCurrentPlayer().getHand().getFirst();
        turnManager.discardCard(game, toDiscard);

        // Now ending turn should succeed
        turnManager.endTurn(game);
        assertEquals(game.getPlayers().get(1), game.getCurrentPlayer());
    }

    @Test
    void shouldRejectDiscardOutsideDiscardPhase() {
        Game game = startedGame();
        TurnManager turnManager = new TurnManager();
        turnManager.drawForTurn(game);

        Card card = game.getCurrentPlayer().getHand().getFirst();
        assertThrows(IllegalStateException.class, () -> turnManager.discardCard(game, card));
    }

    @Test
    void shouldStillRejectEndTurnIfHandStillTooLargeAfterPartialDiscard() {
        Game game = startedGame();
        TurnManager turnManager = new TurnManager();
        turnManager.drawForTurn(game);

        // Push hand to 9 cards
        game.getCurrentPlayer().draw(game.getDeck().draw());
        game.getCurrentPlayer().draw(game.getDeck().draw());
        assertEquals(9, game.getCurrentPlayer().getHandSize());

        // Enter discard phase
        assertThrows(IllegalStateException.class, () -> turnManager.endTurn(game));

        // Discard once (9 → 8), still above 7
        turnManager.discardCard(game, game.getCurrentPlayer().getHand().getFirst());
        assertEquals(8, game.getCurrentPlayer().getHandSize());

        // Should still reject
        assertThrows(IllegalStateException.class, () -> turnManager.endTurn(game));

        // Discard again (8 → 7), now OK
        turnManager.discardCard(game, game.getCurrentPlayer().getHand().getFirst());
        assertEquals(7, game.getCurrentPlayer().getHandSize());

        turnManager.endTurn(game);
        assertEquals(game.getPlayers().get(1), game.getCurrentPlayer());
    }

    // --- Helpers ---

    private Game startedGame() {
        Game game = new Game(players(), new DeckFactory().createPlayableDeck());
        new TurnManager().startGame(game);
        return game;
    }

    private List<Player> players() {
        return List.of(new HumanPlayer("Alice"), new HumanPlayer("Bob"));
    }
}
