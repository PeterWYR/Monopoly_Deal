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
import com.monopolydeal.service.WinChecker;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The Facade: a single, simple entry point that hides the collaboration between the services.
 * Each public method represents one player move and follows the same recipe — check the move is
 * legal for the current phase, delegate the actual effect to {@link ActionResolver} /
 * {@link TurnManager}, update the turn's action count, check for a winner, then publish a
 * {@link GameEvent}. Callers (the controllers/UI) never touch {@code Game} or the services
 * directly; they go through this one class, which keeps the rules wiring in one place.
 */
public class GameFacade {
    private final DeckFactory deckFactory;
    private final TurnManager turnManager;
    private final ActionResolver actionResolver;
    private final WinChecker winChecker;
    private final GameEventPublisher eventPublisher;
    private Game game;

    public GameFacade(DeckFactory deckFactory, TurnManager turnManager, GameEventPublisher eventPublisher) {
        this(deckFactory, turnManager, new ActionResolver(), new WinChecker(), eventPublisher);
    }

    public GameFacade(DeckFactory deckFactory, TurnManager turnManager,
                      ActionResolver actionResolver, GameEventPublisher eventPublisher) {
        this(deckFactory, turnManager, actionResolver, new WinChecker(), eventPublisher);
    }

    public GameFacade(DeckFactory deckFactory, TurnManager turnManager,
                      ActionResolver actionResolver, WinChecker winChecker, GameEventPublisher eventPublisher) {
        this.deckFactory = deckFactory;
        this.turnManager = turnManager;
        this.actionResolver = actionResolver;
        this.winChecker = winChecker;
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
        finishAction(currentPlayer, 1);
        eventPublisher.publish(new GameEvent(
                "PROPERTY_PLAYED",
                currentPlayer.getName() + " played " + card.getName() + " to " + color));
    }

    public void playActionCard(ActionCard actionCard) {
        requireActionPhase();
        Objects.requireNonNull(actionCard, "actionCard");
        if (actionCard.getActionType() == ActionType.RENT
                || actionCard.getActionType() == ActionType.DOUBLE_RENT
                || actionCard.getActionType() == ActionType.HOUSE
                || actionCard.getActionType() == ActionType.HOTEL
                || actionCard.getActionType() == ActionType.DEBT_COLLECTOR
                || actionCard.getActionType() == ActionType.SLY_DEAL
                || actionCard.getActionType() == ActionType.FORCED_DEAL
                || actionCard.getActionType() == ActionType.DEAL_BREAKER
                || actionCard.getActionType() == ActionType.JUST_SAY_NO
                || actionCard.getActionType() == ActionType.BIRTHDAY) {
            throw new IllegalArgumentException(actionCard.getName() + " requires additional payment information");
        }

        Player currentPlayer = requireCurrentPlayerHas(actionCard);
        actionResolver.resolve(game, actionCard);
        currentPlayer.removeFromHand(actionCard);
        finishAction(currentPlayer, 1);
        eventPublisher.publish(new GameEvent(
                "ACTION_PLAYED",
                currentPlayer.getName() + " played " + actionCard.getName()));
    }

    public void playHouse(ActionCard houseCard, PropertyColor color) {
        playImprovement(houseCard, color, ActionType.HOUSE, "HOUSE_PLAYED");
    }

    public void playHotel(ActionCard hotelCard, PropertyColor color) {
        playImprovement(hotelCard, color, ActionType.HOTEL, "HOTEL_PLAYED");
    }

    public void playDebtCollector(ActionCard actionCard, Player target, List<Card> paymentCards) {
        requireActionPhase();
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(paymentCards, "paymentCards");
        if (actionCard.getActionType() != ActionType.DEBT_COLLECTOR) {
            throw new IllegalArgumentException("Action card must be Debt Collector");
        }

        Player currentPlayer = requireCurrentPlayerHas(actionCard);
        requirePlayerInGame(target);

        actionResolver.resolveDebtCollector(game, actionCard, target, paymentCards);
        currentPlayer.removeFromHand(actionCard);
        finishAction(currentPlayer, 1);
        eventPublisher.publish(new GameEvent(
                "DEBT_COLLECTED",
                currentPlayer.getName() + " collected debt from " + target.getName()));
    }

    public void playSlyDeal(ActionCard actionCard, Player target, Card stolenProperty, PropertyColor destinationColor) {
        requireActionPhase();
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(stolenProperty, "stolenProperty");
        Objects.requireNonNull(destinationColor, "destinationColor");
        if (actionCard.getActionType() != ActionType.SLY_DEAL) {
            throw new IllegalArgumentException("Action card must be Sly Deal");
        }

        Player currentPlayer = requireCurrentPlayerHas(actionCard);
        requirePlayerInGame(target);

        actionResolver.resolveSlyDeal(game, actionCard, target, stolenProperty, destinationColor);
        currentPlayer.removeFromHand(actionCard);
        finishAction(currentPlayer, 1);
        eventPublisher.publish(new GameEvent(
                "SLY_DEAL_PLAYED",
                currentPlayer.getName() + " stole property from " + target.getName()));
    }

    public void playForcedDeal(ActionCard actionCard, Player target,
                               Card currentPlayerProperty, PropertyColor targetDestinationColor,
                               Card targetProperty, PropertyColor currentPlayerDestinationColor) {
        requireActionPhase();
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(currentPlayerProperty, "currentPlayerProperty");
        Objects.requireNonNull(targetDestinationColor, "targetDestinationColor");
        Objects.requireNonNull(targetProperty, "targetProperty");
        Objects.requireNonNull(currentPlayerDestinationColor, "currentPlayerDestinationColor");
        if (actionCard.getActionType() != ActionType.FORCED_DEAL) {
            throw new IllegalArgumentException("Action card must be Forced Deal");
        }

        Player currentPlayer = requireCurrentPlayerHas(actionCard);
        requirePlayerInGame(target);

        actionResolver.resolveForcedDeal(game, actionCard, target,
                currentPlayerProperty, targetDestinationColor,
                targetProperty, currentPlayerDestinationColor);
        currentPlayer.removeFromHand(actionCard);
        finishAction(currentPlayer, 1);
        eventPublisher.publish(new GameEvent(
                "FORCED_DEAL_PLAYED",
                currentPlayer.getName() + " exchanged property with " + target.getName()));
    }

    public void playDealBreaker(ActionCard actionCard, Player target, PropertyColor color) {
        requireActionPhase();
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(color, "color");
        if (actionCard.getActionType() != ActionType.DEAL_BREAKER) {
            throw new IllegalArgumentException("Action card must be Deal Breaker");
        }

        Player currentPlayer = requireCurrentPlayerHas(actionCard);
        requirePlayerInGame(target);

        actionResolver.resolveDealBreaker(game, actionCard, target, color);
        currentPlayer.removeFromHand(actionCard);
        finishAction(currentPlayer, 1);
        eventPublisher.publish(new GameEvent(
                "DEAL_BREAKER_PLAYED",
                currentPlayer.getName() + " took a complete property set from " + target.getName()));
    }

    public void playJustSayNo(ActionCard canceledActionCard, Player responder, ActionCard justSayNoCard) {
        requireActionPhase();
        Objects.requireNonNull(canceledActionCard, "canceledActionCard");
        Objects.requireNonNull(responder, "responder");
        Objects.requireNonNull(justSayNoCard, "justSayNoCard");
        if (!isCancelableAction(canceledActionCard.getActionType())) {
            throw new IllegalArgumentException("Action card cannot be cancelled by Just Say No");
        }

        cancelWithJustSayNo(List.of(canceledActionCard), responder, justSayNoCard, 1);
    }

    public void playDoubleRentWithJustSayNo(ActionCard rentCard, ActionCard doubleRentCard,
                                            Player responder, ActionCard justSayNoCard) {
        requireActionPhase();
        Objects.requireNonNull(rentCard, "rentCard");
        Objects.requireNonNull(doubleRentCard, "doubleRentCard");
        Objects.requireNonNull(responder, "responder");
        Objects.requireNonNull(justSayNoCard, "justSayNoCard");
        if (rentCard.getActionType() != ActionType.RENT) {
            throw new IllegalArgumentException("Action card must be a rent card");
        }
        if (doubleRentCard.getActionType() != ActionType.DOUBLE_RENT) {
            throw new IllegalArgumentException("Action card must be Double The Rent");
        }

        cancelWithJustSayNo(List.of(rentCard, doubleRentCard), responder, justSayNoCard, 2);
    }

    public void playRent(ActionCard rentCard, PropertyColor color, Player target, List<Card> paymentCards) {
        requireActionPhase();
        Objects.requireNonNull(rentCard, "rentCard");
        Objects.requireNonNull(color, "color");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(paymentCards, "paymentCards");
        if (rentCard.getActionType() != ActionType.RENT) {
            throw new IllegalArgumentException("Action card must be a rent card");
        }

        Player currentPlayer = requireCurrentPlayerHas(rentCard);
        requirePlayerInGame(target);

        actionResolver.resolveRent(game, rentCard, color, target, paymentCards);
        currentPlayer.removeFromHand(rentCard);
        finishAction(currentPlayer, 1);
        eventPublisher.publish(new GameEvent(
                "RENT_COLLECTED",
                currentPlayer.getName() + " collected rent from " + target.getName()));
    }

    public void playDoubleRent(ActionCard rentCard, ActionCard doubleRentCard,
                               PropertyColor color, Player target, List<Card> paymentCards) {
        requireActionPhase();
        Objects.requireNonNull(rentCard, "rentCard");
        Objects.requireNonNull(doubleRentCard, "doubleRentCard");
        Objects.requireNonNull(color, "color");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(paymentCards, "paymentCards");
        if (rentCard.getActionType() != ActionType.RENT) {
            throw new IllegalArgumentException("Action card must be a rent card");
        }
        if (doubleRentCard.getActionType() != ActionType.DOUBLE_RENT) {
            throw new IllegalArgumentException("Action card must be Double The Rent");
        }

        Player currentPlayer = requireCurrentPlayerHas(rentCard);
        requireCurrentPlayerHas(doubleRentCard);
        requirePlayerInGame(target);
        turnManager.requireCanRecordActions(game, 2);

        actionResolver.resolveDoubleRent(game, rentCard, doubleRentCard, color, target, paymentCards);
        currentPlayer.removeFromHand(rentCard);
        currentPlayer.removeFromHand(doubleRentCard);
        finishAction(currentPlayer, 2);
        eventPublisher.publish(new GameEvent(
                "DOUBLE_RENT_COLLECTED",
                currentPlayer.getName() + " collected double rent from " + target.getName()));
    }

    public void playBirthday(ActionCard actionCard, Map<Player, List<Card>> paymentsByPlayer) {
        requireActionPhase();
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(paymentsByPlayer, "paymentsByPlayer");
        if (actionCard.getActionType() != ActionType.BIRTHDAY) {
            throw new IllegalArgumentException("Action card must be Birthday");
        }

        Player currentPlayer = requireCurrentPlayerHas(actionCard);
        for (Player payer : paymentsByPlayer.keySet()) {
            requirePlayerInGame(payer);
        }

        actionResolver.resolveBirthday(game, actionCard, paymentsByPlayer);
        currentPlayer.removeFromHand(actionCard);
        finishAction(currentPlayer, 1);
        eventPublisher.publish(new GameEvent(
                "BIRTHDAY_COLLECTED",
                currentPlayer.getName() + " collected birthday payments"));
    }

    public void endTurn() {
        turnManager.endTurn(game);
        if (game.getTurnState() == TurnState.DRAW) {
            eventPublisher.publish(new GameEvent("TURN_ENDED", "Next player: " + game.getCurrentPlayer().getName()));
        }
    }

    public void discardCard(Card card) {
        Objects.requireNonNull(card, "card");
        Player discardingPlayer = requireCurrentPlayerHas(card);
        turnManager.discardCard(game, card);
        eventPublisher.publish(new GameEvent(
                "CARD_DISCARDED",
                discardingPlayer.getName() + " discarded " + card.getName()));
        if (game.getTurnState() == TurnState.DRAW) {
            eventPublisher.publish(new GameEvent("TURN_ENDED", "Next player: " + game.getCurrentPlayer().getName()));
        }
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

    private Player requireCurrentPlayerHas(Card card) {
        Player currentPlayer = game.getCurrentPlayer();
        if (!currentPlayer.getHand().contains(card)) {
            throw new IllegalArgumentException("Card is not in current player's hand");
        }
        return currentPlayer;
    }

    private void playImprovement(ActionCard improvementCard, PropertyColor color,
                                 ActionType expectedType, String eventType) {
        requireActionPhase();
        Objects.requireNonNull(improvementCard, "improvementCard");
        Objects.requireNonNull(color, "color");
        if (improvementCard.getActionType() != expectedType) {
            throw new IllegalArgumentException("Action card must be " + expectedType);
        }

        Player currentPlayer = requireCurrentPlayerHas(improvementCard);
        currentPlayer.playImprovement(improvementCard, color);
        finishAction(currentPlayer, 1);
        eventPublisher.publish(new GameEvent(
                eventType,
                currentPlayer.getName() + " played " + improvementCard.getName() + " on " + color));
    }

    // A targeted action can be cancelled by the victim playing "Just Say No": both the original
    // action card(s) and the Just Say No are discarded, and the action is treated as spent.
    private void cancelWithJustSayNo(List<ActionCard> canceledActionCards,
                                     Player responder, ActionCard justSayNoCard, int actionCount) {
        Player currentPlayer = game.getCurrentPlayer();
        if (responder == currentPlayer) {
            throw new IllegalArgumentException("Current player cannot cancel their own action");
        }
        requirePlayerInGame(responder);
        if (justSayNoCard.getActionType() != ActionType.JUST_SAY_NO) {
            throw new IllegalArgumentException("Reaction card must be Just Say No");
        }
        for (ActionCard actionCard : canceledActionCards) {
            requireCurrentPlayerHas(actionCard);
        }
        if (!responder.getHand().contains(justSayNoCard)) {
            throw new IllegalArgumentException("Just Say No card is not in responder's hand");
        }
        turnManager.requireCanRecordActions(game, actionCount);

        for (ActionCard actionCard : canceledActionCards) {
            currentPlayer.removeFromHand(actionCard);
            game.getDiscardPile().addLast(actionCard);
        }
        responder.removeFromHand(justSayNoCard);
        game.getDiscardPile().addLast(justSayNoCard);
        finishAction(currentPlayer, actionCount);
        eventPublisher.publish(new GameEvent(
                "JUST_SAY_NO_PLAYED",
                responder.getName() + " cancelled " + currentPlayer.getName() + "'s action"));
    }

    private boolean isCancelableAction(ActionType actionType) {
        return actionType == ActionType.RENT
                || actionType == ActionType.BIRTHDAY
                || actionType == ActionType.DEBT_COLLECTOR
                || actionType == ActionType.SLY_DEAL
                || actionType == ActionType.FORCED_DEAL
                || actionType == ActionType.DEAL_BREAKER;
    }

    // Shared post-step for every action: count it against the turn's action limit and then
    // check whether the player who just acted has met the win condition.
    private void finishAction(Player player, int actionCount) {
        turnManager.recordActions(game, actionCount);
        checkWinner(player);
    }

    private void checkWinner(Player player) {
        if (winChecker.hasWon(player)) {
            game.finish(player);
            eventPublisher.publish(new GameEvent("GAME_FINISHED", player.getName() + " won the game"));
        }
    }
}