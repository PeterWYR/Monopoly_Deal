package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.RentCard;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.state.TurnState;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.List;

final class GuiMoveAvailability {
    private GuiMoveAvailability() {
    }

    record Controls(boolean draw, boolean bank, boolean property, boolean action, boolean discard, boolean endTurn) {
    }

    static Controls controlsFor(Game game, Card selectedCard) {
        boolean inProgress = game.getGameState() == GameState.IN_PROGRESS;
        boolean drawPhase = game.getTurnState() == TurnState.DRAW;
        boolean actionPhase = game.getTurnState() == TurnState.ACTION;
        boolean discardPhase = game.getTurnState() == TurnState.DISCARD;
        boolean canSpendOneAction = actionPhase && game.getActionsPlayedThisTurn() < 3;

        return new Controls(
                inProgress && drawPhase,
                inProgress && canSpendOneAction && canBank(selectedCard),
                inProgress && canSpendOneAction && isPropertyLike(selectedCard),
                inProgress && canPlayAction(game, selectedCard),
                inProgress && discardPhase && selectedCard != null,
                inProgress && !drawPhase);
    }

    static boolean isPropertyLike(Card card) {
        return card != null
                && (card.getType() == CardType.PROPERTY || card.getType() == CardType.WILD_PROPERTY);
    }

    static boolean canChargeRent(ActionCard rentCard, PropertyColor color) {
        return !(rentCard instanceof RentCard typedRent) || typedRent.canCharge(color);
    }

    private static boolean canBank(Card selectedCard) {
        return selectedCard != null
                && (selectedCard.getType() == CardType.MONEY || selectedCard.getType() == CardType.ACTION);
    }

    private static boolean canPlayAction(Game game, Card selectedCard) {
        if (!(selectedCard instanceof ActionCard actionCard)
                || game.getTurnState() != TurnState.ACTION
                || game.getActionsPlayedThisTurn() >= 3) {
            return false;
        }
        return switch (actionCard.getActionType()) {
            case PASS_GO -> true;
            case HOUSE -> hasBuildableHouseSet(game.getCurrentPlayer());
            case HOTEL -> hasBuildableHotelSet(game.getCurrentPlayer());
            case DEBT_COLLECTOR, BIRTHDAY -> !opponents(game).isEmpty();
            case RENT -> hasChargeableRentColor(game, actionCard);
            case DOUBLE_RENT -> game.getActionsPlayedThisTurn() <= 1
                    && hasRentCardForDoubleRent(game, actionCard)
                    && hasAnyChargeableRentColor(game);
            case SLY_DEAL -> opponents(game).stream().anyMatch(player -> !stealableProperties(player).isEmpty());
            case FORCED_DEAL -> !tradableProperties(game.getCurrentPlayer()).isEmpty()
                    && opponents(game).stream().anyMatch(player -> !tradableProperties(player).isEmpty());
            case DEAL_BREAKER -> opponents(game).stream().anyMatch(GuiMoveAvailability::hasCompleteSet);
            case JUST_SAY_NO -> false;
        };
    }

    private static boolean hasBuildableHouseSet(Player player) {
        return player.getBoardState().getAllProperties().keySet().stream()
                .anyMatch(color -> color.allowsImprovements()
                        && player.getBoardState().isCompleteSet(color)
                        && player.getBoardState().getImprovements(color).stream()
                        .noneMatch(card -> card.getActionType() == ActionType.HOUSE));
    }

    private static boolean hasBuildableHotelSet(Player player) {
        return player.getBoardState().getAllProperties().keySet().stream()
                .anyMatch(color -> color.allowsImprovements()
                        && player.getBoardState().isCompleteSet(color)
                        && player.getBoardState().getImprovements(color).stream()
                        .anyMatch(card -> card.getActionType() == ActionType.HOUSE)
                        && player.getBoardState().getImprovements(color).stream()
                        .noneMatch(card -> card.getActionType() == ActionType.HOTEL));
    }

    private static boolean hasChargeableRentColor(Game game, ActionCard rentCard) {
        return game.getCurrentPlayer().getBoardState().getAllProperties().keySet().stream()
                .anyMatch(color -> canChargeRent(rentCard, color));
    }

    private static boolean hasAnyChargeableRentColor(Game game) {
        return game.getCurrentPlayer().getHand().stream()
                .filter(ActionCard.class::isInstance)
                .map(ActionCard.class::cast)
                .filter(card -> card.getActionType() == ActionType.RENT)
                .anyMatch(card -> hasChargeableRentColor(game, card));
    }

    private static boolean hasRentCardForDoubleRent(Game game, ActionCard doubleRentCard) {
        return game.getCurrentPlayer().getHand().stream()
                .filter(ActionCard.class::isInstance)
                .map(ActionCard.class::cast)
                .anyMatch(card -> card != doubleRentCard && card.getActionType() == ActionType.RENT);
    }

    private static boolean hasCompleteSet(Player player) {
        return player.getBoardState().getAllProperties().keySet().stream()
                .anyMatch(color -> player.getBoardState().isCompleteSet(color));
    }

    private static List<Card> stealableProperties(Player player) {
        return targetProperties(player).stream()
                .filter(card -> !player.getBoardState().isCompleteSet(player.getBoardState().getPropertyColor(card)))
                .toList();
    }

    private static List<Card> tradableProperties(Player player) {
        return targetProperties(player).stream()
                .filter(card -> !player.getBoardState().isCompleteSet(player.getBoardState().getPropertyColor(card)))
                .toList();
    }

    private static List<Player> opponents(Game game) {
        String currentName = game.getCurrentPlayer().getName();
        return game.getPlayers().stream()
                .filter(player -> !player.getName().equals(currentName))
                .toList();
    }

    private static List<Card> targetProperties(Player player) {
        return player.getBoardState().getAllProperties().values().stream()
                .flatMap(List::stream)
                .toList();
    }
}