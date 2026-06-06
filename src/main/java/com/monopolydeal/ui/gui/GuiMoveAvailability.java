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
import com.monopolydeal.service.MoveValidator;

import java.util.Comparator;
import java.util.List;

/**
 * Decides which toolbar buttons should be enabled for the current game state and selected card —
 * the UI-side mirror of {@link MoveValidator}. It returns a {@link Controls} flag set the view uses
 * to enable/disable the Draw/Bank/Property/Action/Discard/End-Turn buttons, so players can only
 * click legal moves.
 */
final class GuiMoveAvailability {
    private GuiMoveAvailability() {
    }

    /** Enabled/disabled state for each toolbar button. */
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

    static List<PropertyColor> chargeableRentColors(Player player, ActionCard rentCard) {
        return player.getBoardState().getAllProperties().keySet().stream()
                .filter(color -> canChargeRent(rentCard, color))
                .sorted(Comparator.comparing(Enum::name))
                .toList();
    }

    static List<ActionCard> chargeableRentCards(Game game, ActionCard excludedCard) {
        return game.getCurrentPlayer().getHand().stream()
                .filter(ActionCard.class::isInstance)
                .map(ActionCard.class::cast)
                .filter(card -> card != excludedCard && card.getActionType() == ActionType.RENT)
                .filter(card -> !chargeableRentColors(game.getCurrentPlayer(), card).isEmpty())
                .toList();
    }

    static List<PropertyColor> buildableImprovementColors(Game game, ActionCard actionCard, ActionType actionType) {
        MoveValidator moveValidator = new MoveValidator();
        return game.getCurrentPlayer().getBoardState().getAllProperties().keySet().stream()
                .filter(color -> actionType == ActionType.HOUSE
                        ? moveValidator.canPlayHouse(game, actionCard, color)
                        : moveValidator.canPlayHotel(game, actionCard, color))
                .sorted(Comparator.comparing(Enum::name))
                .toList();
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
             case RENT -> !chargeableRentColors(game.getCurrentPlayer(), actionCard).isEmpty();
            case DOUBLE_RENT -> game.getActionsPlayedThisTurn() <= 1
                  && !chargeableRentCards(game, actionCard).isEmpty();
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
