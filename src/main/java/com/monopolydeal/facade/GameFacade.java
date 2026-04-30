package com.monopolydeal.facade;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.WildCard;
import com.monopolydeal.domain.player.HumanPlayer;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.TurnState;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.observer.GameEvent;
import com.monopolydeal.observer.GameEventPublisher;
import com.monopolydeal.service.ActionResolver;
import com.monopolydeal.service.DeckFactory;
import com.monopolydeal.service.TurnManager;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class GameFacade {
    private final DeckFactory deckFactory;
    private final TurnManager turnManager;
    private final ActionResolver actionResolver;
    private final GameEventPublisher eventPublisher;
    private Game game;

    public GameFacade(DeckFactory deckFactory, TurnManager turnManager, GameEventPublisher eventPublisher) {
        this(deckFactory, turnManager, new ActionResolver(), eventPublisher);
    }

    public GameFacade(DeckFactory deckFactory, TurnManager turnManager,
                      ActionResolver actionResolver, GameEventPublisher eventPublisher) {
        this.deckFactory = deckFactory;
        this.turnManager = turnManager;
        this.actionResolver = actionResolver;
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

    public void playCardToBank(Card card) {
        requireActionPhase();
        Objects.requireNonNull(card, "card");
        if (card.getType() != CardType.MONEY && card.getType() != CardType.ACTION) {
            throw new IllegalArgumentException("Only money and action cards can be played to the bank");
        }

        Player currentPlayer = game.getCurrentPlayer();
        currentPlayer.bank(card);
        turnManager.recordAction(game);
        eventPublisher.publish(new GameEvent(
                "CARD_BANKED",
                currentPlayer.getName() + " banked " + card.getName()));
    }

    public void playProperty(Card card, PropertyColor color) {
        requireActionPhase();
        Objects.requireNonNull(card, "card");
        Objects.requireNonNull(color, "color");
        requirePlayablePropertyColor(card, color);

        Player currentPlayer = game.getCurrentPlayer();
        currentPlayer.playProperty(card, color);
        turnManager.recordAction(game);
        eventPublisher.publish(new GameEvent(
                "PROPERTY_PLAYED",
                currentPlayer.getName() + " played " + card.getName() + " to " + color));
    }

    public void playActionCard(ActionCard actionCard) {
        requireActionPhase();
        Objects.requireNonNull(actionCard, "actionCard");
        if (actionCard.getActionType() == ActionType.DEBT_COLLECTOR
                || actionCard.getActionType() == ActionType.BIRTHDAY) {
            throw new IllegalArgumentException(actionCard.getName() + " requires additional payment information");
        }

        Player currentPlayer = game.getCurrentPlayer();
        currentPlayer.removeFromHand(actionCard);
        actionResolver.resolve(game, actionCard);
        turnManager.recordAction(game);
        eventPublisher.publish(new GameEvent(
                "ACTION_PLAYED",
                currentPlayer.getName() + " played " + actionCard.getName()));
    }

    public void playDebtCollector(ActionCard actionCard, Player target, List<Card> paymentCards) {
        requireActionPhase();
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(paymentCards, "paymentCards");
        if (actionCard.getActionType() != ActionType.DEBT_COLLECTOR) {
            throw new IllegalArgumentException("Action card must be Debt Collector");
        }

        Player currentPlayer = game.getCurrentPlayer();
        if (!currentPlayer.getHand().contains(actionCard)) {
            throw new IllegalArgumentException("Card is not in current player's hand");
        }
        requirePlayerInGame(target);

        actionResolver.resolveDebtCollector(game, actionCard, target, paymentCards);
        currentPlayer.removeFromHand(actionCard);
        turnManager.recordAction(game);
        eventPublisher.publish(new GameEvent(
                "DEBT_COLLECTED",
                currentPlayer.getName() + " collected debt from " + target.getName()));
    }

    public void playBirthday(ActionCard actionCard, Map<Player, List<Card>> paymentsByPlayer) {
        requireActionPhase();
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(paymentsByPlayer, "paymentsByPlayer");
        if (actionCard.getActionType() != ActionType.BIRTHDAY) {
            throw new IllegalArgumentException("Action card must be Birthday");
        }

        Player currentPlayer = game.getCurrentPlayer();
        if (!currentPlayer.getHand().contains(actionCard)) {
            throw new IllegalArgumentException("Card is not in current player's hand");
        }
        for (Player payer : paymentsByPlayer.keySet()) {
            requirePlayerInGame(payer);
        }

        actionResolver.resolveBirthday(game, actionCard, paymentsByPlayer);
        currentPlayer.removeFromHand(actionCard);
        turnManager.recordAction(game);
        eventPublisher.publish(new GameEvent(
                "BIRTHDAY_COLLECTED",
                currentPlayer.getName() + " collected birthday payments"));
    }

    public void endTurn() {
        turnManager.endTurn(game);
        eventPublisher.publish(new GameEvent("TURN_ENDED", "Next player: " + game.getCurrentPlayer().getName()));
    }

    private void requireActionPhase() {
        if (game == null) {
            throw new IllegalStateException("Game has not started");
        }
        if (game.getTurnState() != TurnState.ACTION) {
            throw new IllegalStateException("Cards can only be played during the action phase");
        }
    }

    private void requirePlayablePropertyColor(Card card, PropertyColor color) {
        if (card instanceof PropertyCard propertyCard) {
            if (propertyCard.getPropertyColor() != color) {
                throw new IllegalArgumentException("Property card cannot be played to " + color);
            }
            return;
        }
        if (card instanceof WildCard wildCard) {
            if (!wildCard.supports(color)) {
                throw new IllegalArgumentException("Wild card does not support " + color);
            }
            return;
        }
        throw new IllegalArgumentException("Only property and wild property cards can be played as properties");
    }

    private void requirePlayerInGame(Player player) {
        if (!game.getPlayers().contains(player)) {
            throw new IllegalArgumentException("Target player is not in this game");
        }
    }
}
