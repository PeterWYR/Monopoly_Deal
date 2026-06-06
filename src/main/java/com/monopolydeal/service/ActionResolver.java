package com.monopolydeal.service;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.RentCard;
import com.monopolydeal.domain.card.WildRentCard;
import com.monopolydeal.domain.card.WildCard;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The rules engine for action cards: it actually carries out each action's effect on the game
 * (Pass Go, Rent, Debt Collector, Birthday, Sly/Forced Deal, Deal Breaker) and discards the
 * card afterwards. Each {@code resolve*} method re-checks the rules defensively and then mutates
 * the domain — moving properties, drawing cards, or delegating to {@link PaymentService} and
 * {@link RentCalculator}. {@link MoveValidator} is the read-only counterpart that decides up
 * front whether a move is legal; this class assumes the move has been chosen and applies it.
 */
public class ActionResolver {
    private static final int PASS_GO_DRAW_COUNT = 2;
    private static final int DEBT_COLLECTOR_AMOUNT = 5;
    private static final int BIRTHDAY_AMOUNT = 2;

    private final PaymentService paymentService;
    private final RentCalculator rentCalculator;

    public ActionResolver() {
        this(new PaymentService(), new RentCalculator());
    }

    public ActionResolver(PaymentService paymentService) {
        this(paymentService, new RentCalculator());
    }

    public ActionResolver(PaymentService paymentService, RentCalculator rentCalculator) {
        this.paymentService = Objects.requireNonNull(paymentService, "paymentService");
        this.rentCalculator = Objects.requireNonNull(rentCalculator, "rentCalculator");
    }

    public void resolve(Game game, ActionCard actionCard) {
        if (actionCard.getActionType() == ActionType.PASS_GO) {
            drawForPassGo(game);
        }
        game.getDiscardPile().addLast(actionCard);
    }

    public void resolveRent(Game game, ActionCard rentCard, PropertyColor color,
                            Player target, List<Card> paymentCards) {
        resolveRent(game, rentCard, color, target, paymentCards, 1);
    }

    public void resolveDoubleRent(Game game, ActionCard rentCard, ActionCard doubleRentCard,
                                  PropertyColor color, Player target, List<Card> paymentCards) {
        Objects.requireNonNull(doubleRentCard, "doubleRentCard");
        if (doubleRentCard.getActionType() != ActionType.DOUBLE_RENT) {
            throw new IllegalArgumentException("Action card must be Double The Rent");
        }
        resolveRent(game, rentCard, color, target, paymentCards, 2);
        game.getDiscardPile().addLast(doubleRentCard);
    }

    private void resolveRent(Game game, ActionCard rentCard, PropertyColor color,
                             Player target, List<Card> paymentCards, int multiplier) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(rentCard, "rentCard");
        Objects.requireNonNull(color, "color");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(paymentCards, "paymentCards");
        if (multiplier <= 0) {
            throw new IllegalArgumentException("Rent multiplier must be positive");
        }
        if (rentCard.getActionType() != ActionType.RENT) {
            throw new IllegalArgumentException("Action card must be a rent card");
        }
        if (target == game.getCurrentPlayer()) {
            throw new IllegalArgumentException("Rent must target another player");
        }
        if (rentCard instanceof RentCard coloredRentCard && !coloredRentCard.canCharge(color)) {
            throw new IllegalArgumentException("Rent card cannot charge " + color);
        }
        if (!(rentCard instanceof RentCard) && !(rentCard instanceof WildRentCard)) {
            throw new IllegalArgumentException("Action card must be a rent card");
        }

        int rentAmount = rentCalculator.calculateRent(game.getCurrentPlayer(), color) * multiplier;
        paymentService.pay(target, game.getCurrentPlayer(), rentAmount, paymentCards);
        game.getDiscardPile().addLast(rentCard);
    }

    public void resolveDebtCollector(Game game, ActionCard actionCard, Player target, List<Card> paymentCards) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(paymentCards, "paymentCards");
        if (actionCard.getActionType() != ActionType.DEBT_COLLECTOR) {
            throw new IllegalArgumentException("Action card must be Debt Collector");
        }
        if (target == game.getCurrentPlayer()) {
            throw new IllegalArgumentException("Debt Collector must target another player");
        }

        paymentService.pay(target, game.getCurrentPlayer(), DEBT_COLLECTOR_AMOUNT, paymentCards);
        game.getDiscardPile().addLast(actionCard);
    }

    public void resolveSlyDeal(Game game, ActionCard actionCard, Player target,
                               Card stolenProperty, PropertyColor destinationColor) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(stolenProperty, "stolenProperty");
        Objects.requireNonNull(destinationColor, "destinationColor");
        if (actionCard.getActionType() != ActionType.SLY_DEAL) {
            throw new IllegalArgumentException("Action card must be Sly Deal");
        }
        if (target == game.getCurrentPlayer()) {
            throw new IllegalArgumentException("Sly Deal must target another player");
        }
        validatePropertyDestination(stolenProperty, destinationColor);

        // Rule: a property in a *complete* set is protected and cannot be taken by Sly Deal.
        PropertyColor sourceColor = target.getBoardState().getPropertyColor(stolenProperty);
        if (target.getBoardState().isCompleteSet(sourceColor)) {
            throw new IllegalArgumentException("Cannot steal from a complete property set");
        }

        target.removeFromProperties(stolenProperty);
        game.getCurrentPlayer().receivePropertyPayment(stolenProperty, destinationColor);
        game.getDiscardPile().addLast(actionCard);
    }
    public void resolveForcedDeal(Game game, ActionCard actionCard, Player target,
                                  Card currentPlayerProperty, PropertyColor targetDestinationColor,
                                  Card targetProperty, PropertyColor currentPlayerDestinationColor) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(currentPlayerProperty, "currentPlayerProperty");
        Objects.requireNonNull(targetDestinationColor, "targetDestinationColor");
        Objects.requireNonNull(targetProperty, "targetProperty");
        Objects.requireNonNull(currentPlayerDestinationColor, "currentPlayerDestinationColor");
        if (actionCard.getActionType() != ActionType.FORCED_DEAL) {
            throw new IllegalArgumentException("Action card must be Forced Deal");
        }
        Player currentPlayer = game.getCurrentPlayer();
        if (target == currentPlayer) {
            throw new IllegalArgumentException("Forced Deal must target another player");
        }
        validatePropertyDestination(currentPlayerProperty, targetDestinationColor);
        validatePropertyDestination(targetProperty, currentPlayerDestinationColor);

        PropertyColor currentPlayerSourceColor = currentPlayer.getBoardState().getPropertyColor(currentPlayerProperty);
        PropertyColor targetSourceColor = target.getBoardState().getPropertyColor(targetProperty);
        if (currentPlayer.getBoardState().isCompleteSet(currentPlayerSourceColor)
                || target.getBoardState().isCompleteSet(targetSourceColor)) {
            throw new IllegalArgumentException("Cannot exchange property from a complete property set");
        }

        currentPlayer.removeFromProperties(currentPlayerProperty);
        target.removeFromProperties(targetProperty);
        target.receivePropertyPayment(currentPlayerProperty, targetDestinationColor);
        currentPlayer.receivePropertyPayment(targetProperty, currentPlayerDestinationColor);
        game.getDiscardPile().addLast(actionCard);
    }

    // Deal Breaker is the strongest action: it takes an opponent's *entire* complete set,
    // including any houses/hotels built on it.
    public void resolveDealBreaker(Game game, ActionCard actionCard, Player target, PropertyColor color) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(color, "color");
        if (actionCard.getActionType() != ActionType.DEAL_BREAKER) {
            throw new IllegalArgumentException("Action card must be Deal Breaker");
        }
        Player currentPlayer = game.getCurrentPlayer();
        if (target == currentPlayer) {
            throw new IllegalArgumentException("Deal Breaker must target another player");
        }
        if (!target.getBoardState().isCompleteSet(color)) {
            throw new IllegalArgumentException("Deal Breaker can only take a complete property set");
        }

        List<Card> properties = target.getBoardState().removePropertySet(color);
        List<ActionCard> improvements = target.getBoardState().removeImprovements(color);
        properties.forEach(card -> currentPlayer.receivePropertyPayment(card, color));
        improvements.forEach(improvement -> currentPlayer.getBoardState().addImprovement(color, improvement));
        game.getDiscardPile().addLast(actionCard);
    }


    public void resolveBirthday(Game game, ActionCard actionCard, Map<Player, List<Card>> paymentsByPlayer) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(paymentsByPlayer, "paymentsByPlayer");
        if (actionCard.getActionType() != ActionType.BIRTHDAY) {
            throw new IllegalArgumentException("Action card must be Birthday");
        }

        // Birthday charges every other player. Validate all payments first, then apply them,
        // so the action is all-or-nothing rather than half-collected if one payment is invalid.
        Player currentPlayer = game.getCurrentPlayer();
        List<Player> payers = game.getPlayers().stream()
                .filter(player -> player != currentPlayer)
                .toList();
        for (Player payer : payers) {
            if (!paymentsByPlayer.containsKey(payer)) {
                throw new IllegalArgumentException("Missing birthday payment for " + payer.getName());
            }
            paymentService.validatePayment(payer, currentPlayer, BIRTHDAY_AMOUNT, paymentsByPlayer.get(payer));
        }

        for (Player payer : payers) {
            paymentService.pay(payer, currentPlayer, BIRTHDAY_AMOUNT, paymentsByPlayer.get(payer));
        }
        game.getDiscardPile().addLast(actionCard);
    }

    private void drawForPassGo(Game game) {
        Player currentPlayer = game.getCurrentPlayer();
        for (int i = 0; i < PASS_GO_DRAW_COUNT && !game.getDeck().isEmpty(); i++) {
            currentPlayer.draw(game.getDeck().draw());
        }
    }

    private void validatePropertyDestination(Card card, PropertyColor destinationColor) {
        if (card instanceof PropertyCard propertyCard) {
            if (propertyCard.getPropertyColor() != destinationColor) {
                throw new IllegalArgumentException("Property card cannot be moved to " + destinationColor);
            }
            return;
        }
        if (card instanceof WildCard wildCard) {
            if (!wildCard.supports(destinationColor)) {
                throw new IllegalArgumentException("Wild card does not support " + destinationColor);
            }
            return;
        }
        throw new IllegalArgumentException("Sly Deal can only steal property cards");
    }
}
