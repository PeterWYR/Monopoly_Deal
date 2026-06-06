package com.monopolydeal.service;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.RentCard;
import com.monopolydeal.domain.card.WildCard;
import com.monopolydeal.domain.card.WildRentCard;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.state.TurnState;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.List;
import java.util.Objects;

/**
 * The read-only rules checker: every method answers "is this move currently legal?" without
 * changing any state. The UI uses it to enable/disable options, and {@link ActionResolver}
 * relies on the same conditions before applying an action. Keeping all the "can I?" logic here
 * (separate from the "do it" logic in {@code ActionResolver}) avoids duplicating rule checks
 * and keeps the two in sync.
 */
public class MoveValidator {
    private static final int MAX_ACTIONS_PER_TURN = 3;

    public boolean canPlayAction(Game game) {
        return canRecordActions(game, 1);
    }

    public boolean canRecordActions(Game game, int actionCount) {
        return game != null
                && actionCount > 0
                && game.getGameState() == GameState.IN_PROGRESS
                && game.getTurnState() == TurnState.ACTION
                && game.getActionsPlayedThisTurn() + actionCount <= MAX_ACTIONS_PER_TURN;
    }

    public boolean canPlayCardToBank(Game game, Card card) {
        if (!canPlayAction(game) || card == null || !currentPlayerHas(game, card)) {
            return false;
        }
        return card.getType() == CardType.MONEY || card.getType() == CardType.ACTION;
    }

    public boolean canPlayProperty(Game game, Card card, PropertyColor color) {
        return canPlayAction(game)
                && card != null
                && color != null
                && currentPlayerHas(game, card)
                && canPlaceProperty(card, color);
    }

    public boolean canPlayHouse(Game game, ActionCard houseCard, PropertyColor color) {
        return canPlayImprovement(game, houseCard, color, ActionType.HOUSE);
    }

    public boolean canPlayHotel(Game game, ActionCard hotelCard, PropertyColor color) {
        return canPlayImprovement(game, hotelCard, color, ActionType.HOTEL);
    }

    public boolean canPlayRent(Game game, ActionCard rentCard, PropertyColor color, Player target) {
        if (!canPlayAction(game)
                || rentCard == null
                || color == null
                || target == null
                || !currentPlayerHas(game, rentCard)
                || !isOtherPlayerInGame(game, target)
                || rentCard.getActionType() != ActionType.RENT
                || !game.getCurrentPlayer().getBoardState().getAllProperties().containsKey(color)) {
            return false;
        }
        if (rentCard instanceof RentCard coloredRentCard) {
            return coloredRentCard.canCharge(color);
        }
        return rentCard instanceof WildRentCard;
    }

    public boolean canPlayDoubleRent(Game game, ActionCard rentCard, ActionCard doubleRentCard,
                                     PropertyColor color, Player target) {
        return canRecordActions(game, 2)
                && doubleRentCard != null
                && doubleRentCard.getActionType() == ActionType.DOUBLE_RENT
                && currentPlayerHas(game, doubleRentCard)
                && canPlayRent(game, rentCard, color, target);
    }

    public boolean canPlaySlyDeal(Game game, ActionCard actionCard, Player target,
                                  Card stolenProperty, PropertyColor destinationColor) {
        if (!canPlayTargetedAction(game, actionCard, ActionType.SLY_DEAL, target)
                || stolenProperty == null
                || destinationColor == null
                || !target.getBoardState().containsProperty(stolenProperty)
                || !canPlaceProperty(stolenProperty, destinationColor)) {
            return false;
        }
        PropertyColor sourceColor = target.getBoardState().getPropertyColor(stolenProperty);
        return !target.getBoardState().isCompleteSet(sourceColor);
    }

    public boolean canPlayForcedDeal(Game game, ActionCard actionCard, Player target,
                                     Card currentPlayerProperty, PropertyColor targetDestinationColor,
                                     Card targetProperty, PropertyColor currentPlayerDestinationColor) {
        if (!canPlayTargetedAction(game, actionCard, ActionType.FORCED_DEAL, target)
                || currentPlayerProperty == null
                || targetDestinationColor == null
                || targetProperty == null
                || currentPlayerDestinationColor == null
                || !game.getCurrentPlayer().getBoardState().containsProperty(currentPlayerProperty)
                || !target.getBoardState().containsProperty(targetProperty)
                || !canPlaceProperty(currentPlayerProperty, targetDestinationColor)
                || !canPlaceProperty(targetProperty, currentPlayerDestinationColor)) {
            return false;
        }

        PropertyColor currentSourceColor = game.getCurrentPlayer().getBoardState()
                .getPropertyColor(currentPlayerProperty);
        PropertyColor targetSourceColor = target.getBoardState().getPropertyColor(targetProperty);
        return !game.getCurrentPlayer().getBoardState().isCompleteSet(currentSourceColor)
                && !target.getBoardState().isCompleteSet(targetSourceColor);
    }

    public boolean canPlayDealBreaker(Game game, ActionCard actionCard, Player target, PropertyColor color) {
        return canPlayTargetedAction(game, actionCard, ActionType.DEAL_BREAKER, target)
                && color != null
                && target.getBoardState().isCompleteSet(color);
    }

    public boolean canPlayJustSayNo(Game game, ActionCard canceledActionCard,
                                    Player responder, ActionCard justSayNoCard) {
        return canRecordActions(game, 1)
                && canceledActionCard != null
                && responder != null
                && justSayNoCard != null
                && isOtherPlayerInGame(game, responder)
                && currentPlayerHas(game, canceledActionCard)
                && responder.getHand().contains(justSayNoCard)
                && justSayNoCard.getActionType() == ActionType.JUST_SAY_NO
                && isCancelableAction(canceledActionCard.getActionType());
    }

    private boolean canPlayImprovement(Game game, ActionCard improvementCard,
                                       PropertyColor color, ActionType expectedType) {
        if (!canPlayAction(game)
                || improvementCard == null
                || color == null
                || !color.allowsImprovements()
                || improvementCard.getActionType() != expectedType
                || !currentPlayerHas(game, improvementCard)) {
            return false;
        }

        List<ActionCard> improvements = game.getCurrentPlayer().getBoardState().getImprovements(color);
        boolean hasHouse = improvements.stream().anyMatch(card -> card.getActionType() == ActionType.HOUSE);
        boolean hasHotel = improvements.stream().anyMatch(card -> card.getActionType() == ActionType.HOTEL);
        if (!game.getCurrentPlayer().getBoardState().isCompleteSet(color)) {
            return false;
        }
        if (expectedType == ActionType.HOUSE) {
            return !hasHouse;
        }
        return hasHouse && !hasHotel;
    }

    private boolean canPlayTargetedAction(Game game, ActionCard actionCard, ActionType expectedType, Player target) {
        return canPlayAction(game)
                && actionCard != null
                && target != null
                && actionCard.getActionType() == expectedType
                && currentPlayerHas(game, actionCard)
                && isOtherPlayerInGame(game, target);
    }

    private boolean currentPlayerHas(Game game, Card card) {
        return game != null && game.getCurrentPlayer().getHand().contains(Objects.requireNonNull(card, "card"));
    }

    private boolean isOtherPlayerInGame(Game game, Player player) {
        return game != null && game.getPlayers().contains(player) && player != game.getCurrentPlayer();
    }

    private boolean canPlaceProperty(Card card, PropertyColor color) {
        if (card instanceof PropertyCard propertyCard) {
            return propertyCard.getPropertyColor() == color;
        }
        if (card instanceof WildCard wildCard) {
            return wildCard.supports(color);
        }
        return false;
    }

    // "Just Say No" can only cancel actions that target another player, not self-played ones
    // like Pass Go or playing a property/improvement.
    private boolean isCancelableAction(ActionType actionType) {
        return actionType == ActionType.RENT
                || actionType == ActionType.BIRTHDAY
                || actionType == ActionType.DEBT_COLLECTOR
                || actionType == ActionType.SLY_DEAL
                || actionType == ActionType.FORCED_DEAL
                || actionType == ActionType.DEAL_BREAKER;
    }
}