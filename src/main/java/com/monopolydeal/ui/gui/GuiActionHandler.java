package com.monopolydeal.ui.gui;

import com.monopolydeal.controller.GameController;
import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.service.MoveValidator;
import com.monopolydeal.service.RentCalculator;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class GuiActionHandler {
    private static final int DEBT_COLLECTOR_AMOUNT = 5;
    private static final int BIRTHDAY_AMOUNT = 2;

    private volatile GameController gameController;
    private final RentCalculator rentCalculator = new RentCalculator();
    private final MoveValidator moveValidator = new MoveValidator();
    private final Supplier<Card> selectedCard;
    private final Consumer<Card> selectCard;
    private final Runnable refresh;
    private final Consumer<String> log;

    GuiActionHandler(
            GameController gameController,
            Supplier<Card> selectedCard,
            Consumer<Card> selectCard,
            Runnable refresh,
            Consumer<String> log) {
        this.gameController = gameController;
        this.selectedCard = selectedCard;
        this.selectCard = selectCard;
        this.refresh = refresh;
        this.log = log;
    }

    void setGameController(GameController gameController) {
        this.gameController = gameController;
    }

    void drawForCurrentPlayer() {
        gameController.drawForCurrentPlayer();
        log.accept(game().getCurrentPlayer().getName() + " drew for turn.");
        clearSelection();
        refresh.run();
    }

    void bankSelectedCard() {
        Card card = requireSelectedCard();
        gameController.playCardToBank(card);
        log.accept(game().getCurrentPlayer().getName() + " banked " + card.getName() + ".");
        clearSelection();
        refresh.run();
    }

    void playSelectedProperty() {
        Card card = requireSelectedCard();
        if (!GuiMoveAvailability.isPropertyLike(card)) {
            throw new IllegalArgumentException("Selected card is not a property.");
        }
        PropertyColor color = GuiDialogs.choosePropertyColor(card);
        gameController.playProperty(card, color);
        log.accept(game().getCurrentPlayer().getName() + " played " + card.getName() + " to " + color + ".");
        clearSelection();
        refresh.run();
    }

    void playSelectedSimpleAction() {
        Card card = requireSelectedCard();
        if (!(card instanceof ActionCard actionCard)) {
            throw new IllegalArgumentException("Selected card is not an action card.");
        }
        switch (actionCard.getActionType()) {
            case PASS_GO -> playPassGo(actionCard);
            case HOUSE -> playHouse(actionCard);
            case HOTEL -> playHotel(actionCard);
            case DEBT_COLLECTOR -> playDebtCollector(actionCard);
            case BIRTHDAY -> playBirthday(actionCard);
            case RENT -> playRent(actionCard);
            case DOUBLE_RENT -> playDoubleRent(actionCard);
            case SLY_DEAL -> playSlyDeal(actionCard);
            case FORCED_DEAL -> playForcedDeal(actionCard);
            case DEAL_BREAKER -> playDealBreaker(actionCard);
            case JUST_SAY_NO -> GuiDialogs.showInfo("Just Say No is used as a reaction when another player targets you.");
        }
        clearSelection();
        refresh.run();
    }

    void discardSelectedCard() {
        Card card = requireSelectedCard();
        gameController.discardCard(card);
        log.accept(game().getCurrentPlayer().getName() + " discarded " + card.getName() + ".");
        clearSelection();
        refresh.run();
    }

    void endTurn() {
        gameController.endTurn();
        clearSelection();
        log.accept("Turn passed to " + game().getCurrentPlayer().getName() + ".");
        refresh.run();
    }

    private void playPassGo(ActionCard actionCard) {
        gameController.playActionCard(actionCard);
        log.accept(game().getCurrentPlayer().getName() + " played " + actionCard.getName() + ".");
    }

    private void playHouse(ActionCard actionCard) {
        PropertyColor color = chooseImprovementColor("Build House", actionCard, ActionType.HOUSE);
        gameController.playHouse(actionCard, color);
        log.accept(game().getCurrentPlayer().getName() + " built a house on " + GuiDialogs.readableColor(color) + ".");
    }

    private void playHotel(ActionCard actionCard) {
        PropertyColor color = chooseImprovementColor("Build Hotel", actionCard, ActionType.HOTEL);
        gameController.playHotel(actionCard, color);
        log.accept(game().getCurrentPlayer().getName() + " built a hotel on " + GuiDialogs.readableColor(color) + ".");
    }

    private void playDebtCollector(ActionCard actionCard) {
        Player target = chooseOpponent("Debt Collector");
        if (tryCancelWithJustSayNo(actionCard, target)) {
            return;
        }
        List<Card> payments;
        if (gameController instanceof com.monopolydeal.network.client.NetworkGameController) {
            payments = List.of();
        } else {
            payments = choosePaymentCards(target,
                    "Collect debt from " + target.getName(), DEBT_COLLECTOR_AMOUNT);
        }
        gameController.playDebtCollector(actionCard, target, payments);
        log.accept(game().getCurrentPlayer().getName() + " collected debt from " + target.getName() + ".");
    }

    private void playBirthday(ActionCard actionCard) {
        for (Player player : opponents()) {
            if (tryCancelWithJustSayNo(actionCard, player)) {
                return;
            }
        }
            Map<Player, List<Card>> payments;
            if (gameController instanceof com.monopolydeal.network.client.NetworkGameController) {
                payments = Map.of();
            } else {
                payments = new java.util.LinkedHashMap<>();
                for (Player player : opponents()) {
                    payments.put(player, choosePaymentCards(player,
                            "Birthday payment from " + player.getName(), BIRTHDAY_AMOUNT));
                }
            }
            gameController.playBirthday(actionCard, payments);
            log.accept(game().getCurrentPlayer().getName() + " charged every player for birthday.");
        }

        private void playRent(ActionCard rentCard) {
            Player target = chooseOpponent("Rent");
            if (tryCancelWithJustSayNo(rentCard, target)) {
                return;
            }
            PropertyColor color = chooseRentColor(rentCard);
            List<Card> payments;
            if (gameController instanceof com.monopolydeal.network.client.NetworkGameController) {
                payments = List.of();
            } else {
                int rentAmount = rentCalculator.calculateRent(game().getCurrentPlayer(), color);
                payments = choosePaymentCards(target,
                        "Rent payment from " + target.getName() + " on " + GuiDialogs.readableColor(color), rentAmount);
            }
            gameController.playRent(rentCard, color, target, payments);
            log.accept(game().getCurrentPlayer().getName() + " charged " + target.getName()
                    + " rent on " + GuiDialogs.readableColor(color) + ".");
        }

        private void playDoubleRent(ActionCard doubleRentCard) {
            ActionCard rentCard = chooseRentCard();
            Player target = chooseOpponent("Double Rent");
            if (tryCancelDoubleRentWithJustSayNo(rentCard, doubleRentCard, target)) {
                return;
            }
            PropertyColor color = chooseRentColor(rentCard);
            List<Card> payments;
            if (gameController instanceof com.monopolydeal.network.client.NetworkGameController) {
                payments = List.of();
            } else {
                int rentAmount = rentCalculator.calculateRent(game().getCurrentPlayer(), color) * 2;
                payments = choosePaymentCards(target,
                        "Double rent payment from " + target.getName() + " on " + GuiDialogs.readableColor(color), rentAmount);
            }
            gameController.playDoubleRent(rentCard, doubleRentCard, color, target, payments);
            log.accept(game().getCurrentPlayer().getName() + " doubled rent against " + target.getName() + ".");
        }

        private void playSlyDeal(ActionCard actionCard) {
            Player target = chooseOpponent("Sly Deal");
            if (tryCancelWithJustSayNo(actionCard, target)) {
                return;
            }
            Card stolenProperty = GuiDialogs.chooseCard("Steal Property", targetProperties(target));
            PropertyColor destination = GuiDialogs.chooseDestinationColor(stolenProperty);
            gameController.playSlyDeal(actionCard, target, stolenProperty, destination);
            log.accept(game().getCurrentPlayer().getName() + " stole " + stolenProperty.getName()
                    + " from " + target.getName() + ".");
        }

        private void playForcedDeal(ActionCard actionCard) {
            Player target = chooseOpponent("Forced Deal");
            if (tryCancelWithJustSayNo(actionCard, target)) {
                return;
            }
            Card ownProperty = GuiDialogs.chooseCard("Give Property", targetProperties(game().getCurrentPlayer()));
            Card targetProperty = GuiDialogs.chooseCard("Take Property", targetProperties(target));
            PropertyColor targetDestination = GuiDialogs.chooseDestinationColor(ownProperty);
            PropertyColor currentDestination = GuiDialogs.chooseDestinationColor(targetProperty);
            gameController.playForcedDeal(actionCard, target,
                    ownProperty, targetDestination,
                    targetProperty, currentDestination);
            log.accept(game().getCurrentPlayer().getName() + " swapped properties with " + target.getName() + ".");
        }

        private void playDealBreaker(ActionCard actionCard) {
            Player target = chooseOpponent("Deal Breaker");
            if (tryCancelWithJustSayNo(actionCard, target)) {
                return;
            }
            PropertyColor color = chooseOwnedColor("Take Complete Set", target, true);
            gameController.playDealBreaker(actionCard, target, color);
            log.accept(game().getCurrentPlayer().getName() + " took " + target.getName()
                    + "'s " + GuiDialogs.readableColor(color) + " set.");
        }

        private Card requireSelectedCard() {
            Card card = selectedCard.get();
            if (card == null) {
                throw new IllegalArgumentException("Select a hand card first.");
            }
            return card;
        }

        private void clearSelection() {
            selectCard.accept(null);
        }

        private PropertyColor chooseRentColor(ActionCard rentCard) {
            List<PropertyColor> colors = game().getCurrentPlayer().getBoardState().getAllProperties().keySet().stream()
                    .filter(color -> GuiMoveAvailability.canChargeRent(rentCard, color))
                    .sorted(Comparator.comparing(Enum::name))
                    .toList();
            return GuiDialogs.chooseRentColor(rentCard, colors);
        }

        private ActionCard chooseRentCard() {
            List<ActionCard> rentCards = game().getCurrentPlayer().getHand().stream()
                    .filter(ActionCard.class::isInstance)
                    .map(ActionCard.class::cast)
                    .filter(card -> card.getActionType() == ActionType.RENT)
                    .toList();
            if (rentCards.isEmpty()) {
                throw new IllegalArgumentException("Double Rent requires a rent card in hand.");
            }
            return GuiDialogs.chooseCard("Choose Rent Card", rentCards);
        }

        private Player chooseOpponent(String title) {
            return GuiDialogs.chooseOpponent(title, opponents());
        }

        private PropertyColor chooseOwnedColor(String title, Player player, boolean completeOnly) {
            return GuiDialogs.chooseOwnedColor(title, player, completeOnly);
        }

    private PropertyColor chooseImprovementColor(String title, ActionCard actionCard, ActionType actionType) {
        List<PropertyColor> colors = game().getCurrentPlayer().getBoardState().getAllProperties().keySet().stream()
                .filter(color -> actionType == ActionType.HOUSE
                        ? moveValidator.canPlayHouse(game(), actionCard, color)
                        : moveValidator.canPlayHotel(game(), actionCard, color))
                .sorted(Comparator.comparing(Enum::name))
                .toList();
        return GuiDialogs.chooseColor(title, game().getCurrentPlayer().getName() + " eligible complete sets", colors);
    }

    private List<Card> choosePaymentCards(Player payer, String title, int amountDue) {
            return GuiDialogs.choosePayerPaymentCards(payer, title, amountDue);
        }

        private boolean tryCancelWithJustSayNo(ActionCard actionCard, Player responder) {
            Optional<ActionCard> justSayNoCard = GuiDialogs.chooseJustSayNoCard(responder, actionCard.getName());
            if (justSayNoCard.isEmpty()) {
                return false;
            }
            gameController.playJustSayNo(actionCard, responder, justSayNoCard.get());
            log.accept(responder.getName() + " cancelled " + actionCard.getName() + " with Just Say No.");
            return true;
        }

        private boolean tryCancelDoubleRentWithJustSayNo(ActionCard rentCard, ActionCard doubleRentCard, Player responder) {
            Optional<ActionCard> justSayNoCard = GuiDialogs.chooseJustSayNoCard(responder, doubleRentCard.getName());
            if (justSayNoCard.isEmpty()) {
                return false;
            }
            gameController.playDoubleRentWithJustSayNo(rentCard, doubleRentCard, responder, justSayNoCard.get());
            log.accept(responder.getName() + " cancelled double rent with Just Say No.");
            return true;
        }

        private List<Player> opponents() {
            String currentName = game().getCurrentPlayer().getName();
            return game().getPlayers().stream()
                    .filter(player -> !player.getName().equals(currentName))
                    .toList();
        }

        private List<Card> targetProperties(Player player) {
            return player.getBoardState().getAllProperties().values().stream()
                    .flatMap(List::stream)
                    .toList();
        }

        private Game game() {
            return gameController.getGame();
        }
    }