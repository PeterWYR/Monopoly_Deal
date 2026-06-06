package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.WildCard;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.PropertyColor;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A stateless collection of pop-up dialogs used to collect the extra input a move needs — choosing
 * a property colour, a target player, which cards to pay with, etc. Each method builds a JavaFX
 * dialog and returns the player's choice, keeping all the modal-dialog plumbing in one place.
 */
final class GuiDialogs {
    private GuiDialogs() {
    }

    static PropertyColor choosePropertyColor(Card card) {
        List<PropertyColor> colors = new ArrayList<>();
        if (card instanceof PropertyCard propertyCard) {
            colors.add(propertyCard.getPropertyColor());
        } else if (card instanceof WildCard wildCard) {
            colors.addAll(wildCard.getSupportedColors().stream()
                    .sorted(Comparator.comparing(Enum::name))
                    .toList());
        }
        ChoiceDialog<PropertyColor> dialog = new ChoiceDialog<>(colors.getFirst(), colors);
        applyDialogStyle(dialog);
        dialog.setTitle("Choose Property Color");
        dialog.setHeaderText("Place " + card.getName());
        dialog.setContentText("Color");
        return dialog.showAndWait().orElseThrow(() -> new IllegalArgumentException("No color selected."));
    }

    static PropertyColor chooseDestinationColor(Card card) {
        if (!isPropertyLike(card)) {
            throw new IllegalArgumentException("Only properties can be selected.");
        }
        return choosePropertyColor(card);
    }

    static PropertyColor chooseRentColor(ActionCard rentCard, List<PropertyColor> colors) {
        if (colors.isEmpty()) {
            throw new IllegalArgumentException("No owned color can be charged by this rent card.");
        }
        ChoiceDialog<PropertyColor> dialog = new ChoiceDialog<>(colors.getFirst(), colors);
        applyDialogStyle(dialog);
        dialog.setTitle("Choose Rent Color");
        dialog.setHeaderText("Charge rent with " + rentCard.getName());
        dialog.setContentText("Color");
        return dialog.showAndWait().orElseThrow(() -> new IllegalArgumentException("No rent color selected."));
    }

    static Player chooseOpponent(String title, List<Player> players) {
        if (players.isEmpty()) {
            throw new IllegalArgumentException("No target player is available.");
        }
        List<String> names = players.stream().map(Player::getName).toList();
        ChoiceDialog<String> dialog = new ChoiceDialog<>(names.getFirst(), names);
        applyDialogStyle(dialog);
        dialog.setTitle(title);
        dialog.setHeaderText("Choose target player");
        dialog.setContentText("Player");
        String chosen = dialog.showAndWait().orElseThrow(() -> new IllegalArgumentException("No player selected."));
        return players.stream()
                .filter(player -> player.getName().equals(chosen))
                .findFirst()
                .orElseThrow();
    }

    static PropertyColor chooseColor(String title, String header, List<PropertyColor> colors) {
        if (colors.isEmpty()) {
            throw new IllegalArgumentException("No property set is available.");
        }
        ChoiceDialog<PropertyColor> dialog = new ChoiceDialog<>(colors.getFirst(), colors);
        applyDialogStyle(dialog);
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.setContentText("Color");
        return dialog.showAndWait().orElseThrow(() -> new IllegalArgumentException("No color selected."));
    }

    static PropertyColor chooseOwnedColor(String title, Player player, boolean completeOnly) {
        List<PropertyColor> colors = player.getBoardState().getAllProperties().keySet().stream()
                .filter(color -> !completeOnly || player.getBoardState().isCompleteSet(color))
                .sorted(Comparator.comparing(Enum::name))
                .toList();
        if (colors.isEmpty()) {
            throw new IllegalArgumentException(completeOnly
                    ? player.getName() + " has no complete property set."
                    : player.getName() + " has no property set.");
        }
        return chooseColor(title, player.getName() + " property colors", colors);
    }

    static <T extends Card> T chooseCard(String title, List<T> cards) {
        if (cards.isEmpty()) {
            throw new IllegalArgumentException("No card is available.");
        }
        Map<String, T> cardsByLabel = new java.util.LinkedHashMap<>();
        for (int index = 0; index < cards.size(); index++) {
            cardsByLabel.put((index + 1) + ". " + cardLabel(cards.get(index)), cards.get(index));
        }
        ChoiceDialog<String> dialog = new ChoiceDialog<>(cardsByLabel.keySet().iterator().next(), cardsByLabel.keySet());
        applyDialogStyle(dialog);
        dialog.setTitle(title);
        dialog.setHeaderText(title);
        dialog.setContentText("Card");
        String chosen = dialog.showAndWait().orElseThrow(() -> new IllegalArgumentException("No card selected."));
        return cardsByLabel.get(chosen);
    }

    static List<Card> choosePaymentCards(Player payer, String title, int amountDue) {
        return choosePaymentCards(payer, title, amountDue, false);
    }

    static List<Card> choosePayerPaymentCards(Player payer, String title, int amountDue) {
        return choosePaymentCards(payer, title, amountDue, true);
    }

    private static List<Card> choosePaymentCards(Player payer, String title, int amountDue, boolean payerChooses) {
        List<Card> available = tableCards(payer);
        if (available.isEmpty()) {
            return List.of();
        }
        int requiredAmount = Math.min(amountDue, available.stream().mapToInt(Card::getMonetaryValue).sum());

        if (payerChooses) {
            showPaymentTurnPrompt(payer, amountDue, requiredAmount);
        }

        Dialog<List<Card>> dialog = new Dialog<>();
        applyDialogStyle(dialog);
        dialog.setTitle(payerChooses ? payer.getName() + " Chooses Payment" : "Choose Payment");
        dialog.setHeaderText(payerChooses ? payer.getName() + ", choose cards to pay" : title);
        if (payerChooses) {
            dialog.setContentText(title);
        }
        ButtonType confirm = new ButtonType("Pay selected", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().add(confirm);

        VBox content = new VBox(10);
        content.setPadding(new Insets(8));
        Label summary = new Label();
        summary.setStyle("-fx-font-weight: 900; -fx-text-fill: #14352f;");
        content.getChildren().add(summary);

        List<CheckBox> boxes = new ArrayList<>();
        addPaymentGroup(content, boxes, "Bank", payer.getBank());
        addPaymentGroup(content, boxes, "Properties", payer.getBoardState().getAllProperties().values().stream()
                .flatMap(List::stream)
                .toList());
        addPaymentGroup(content, boxes, "Buildings", payer.getBoardState().getAllImprovements().values().stream()
                .flatMap(List::stream)
                .toList());

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(Math.min(320, 44 + available.size() * 34));
        dialog.getDialogPane().setContent(scrollPane);
        Button confirmButton = (Button) dialog.getDialogPane().lookupButton(confirm);
        Runnable updateSummary = () -> {
            int selectedTotal = selectedPaymentTotal(boxes);
            summary.setText("Due " + amountDue + "M   Required " + requiredAmount + "M   Selected " + selectedTotal + "M");
            summary.setStyle("-fx-font-weight: 900; -fx-text-fill: "
                    + (selectedTotal >= requiredAmount ? "#237a50;" : "#c92e2f;"));
            confirmButton.setDisable(requiredAmount > 0 && selectedTotal < requiredAmount);
        };
        boxes.forEach(box -> box.selectedProperty().addListener((observable, oldValue, newValue) -> updateSummary.run()));
        updateSummary.run();
        dialog.setResultConverter(button -> {
            if (button != confirm) {
                return null;
            }
            return boxes.stream()
                    .filter(CheckBox::isSelected)
                    .map(box -> (Card) box.getUserData())
                    .toList();
        });
        Optional<List<Card>> result = dialog.showAndWait();
        return result.orElseThrow(() -> new IllegalArgumentException("No payment selected."));
    }

    private static void showPaymentTurnPrompt(Player payer, int amountDue, int requiredAmount) {
        Alert prompt = new Alert(Alert.AlertType.INFORMATION);
        applyDialogStyle(prompt);
        prompt.setTitle("Payment Choice");
        prompt.setHeaderText(payer.getName() + " chooses the payment");
        prompt.setContentText("Pass control to " + payer.getName()
                + ". They owe " + amountDue + "M and must select at least "
                + requiredAmount + "M from their table.");
        prompt.showAndWait();
    }

    private static void addPaymentGroup(VBox content, List<CheckBox> boxes, String title, List<? extends Card> cards) {
        if (cards.isEmpty()) {
            return;
        }
        Label group = new Label(title);
        group.setStyle("-fx-padding: 8 0 0 0; -fx-font-size: 12; -fx-font-weight: 900; -fx-text-fill: #56716a;");
        content.getChildren().add(group);
        for (Card card : cards) {
            CheckBox box = new CheckBox(cardLabel(card));
            box.setUserData(card);
            boxes.add(box);
            content.getChildren().add(box);
        }
    }

    private static int selectedPaymentTotal(List<CheckBox> boxes) {
        return boxes.stream()
                .filter(CheckBox::isSelected)
                .map(box -> (Card) box.getUserData())
                .mapToInt(Card::getMonetaryValue)
                .sum();
    }

    static Optional<ActionCard> chooseJustSayNoCard(Player responder, String actionName) {
        List<ActionCard> justSayNoCards = responder.getHand().stream()
                .filter(ActionCard.class::isInstance)
                .map(ActionCard.class::cast)
                .filter(card -> card.getActionType() == ActionType.JUST_SAY_NO)
                .toList();
        if (justSayNoCards.isEmpty()) {
            return Optional.empty();
        }

        ButtonType use = new ButtonType("Use Just Say No", ButtonBar.ButtonData.OK_DONE);
        ButtonType skip = new ButtonType("Allow action", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert prompt = new Alert(Alert.AlertType.CONFIRMATION);
        applyDialogStyle(prompt);
        prompt.setTitle("Reaction");
        prompt.setHeaderText(responder.getName() + " can cancel " + actionName);
        prompt.setContentText("Use Just Say No?");
        prompt.getButtonTypes().setAll(use, skip);
        if (prompt.showAndWait().orElse(skip) != use) {
            return Optional.empty();
        }

        if (justSayNoCards.size() == 1) {
            return Optional.of(justSayNoCards.getFirst());
        }
        return Optional.of(chooseCard("Choose Just Say No", justSayNoCards));
    }

    static List<Card> showNetworkPaymentDialog(Player localPlayer, int amountDue,
                                               int timeoutSeconds, String description) {
        List<Card> available = tableCards(localPlayer);
        if (available.isEmpty()) {
            return List.of();
        }
        int requiredAmount = Math.min(amountDue, available.stream().mapToInt(Card::getMonetaryValue).sum());

        Dialog<List<Card>> dialog = new Dialog<>();
        applyDialogStyle(dialog);
        dialog.setTitle("Payment Request");
        dialog.setHeaderText("You owe " + amountDue + "M — choose cards to pay");
        dialog.setContentText(description);
        ButtonType confirm = new ButtonType("Pay selected", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().add(confirm);

        VBox content = new VBox(10);
        content.setPadding(new Insets(8));
        Label summary = new Label();
        summary.setStyle("-fx-font-weight: 900; -fx-text-fill: #14352f;");
        content.getChildren().add(summary);

        Label timerLabel = new Label();
        timerLabel.setStyle("-fx-font-size: 13; -fx-text-fill: #c92e2f;");
        content.getChildren().add(timerLabel);

        List<CheckBox> boxes = new ArrayList<>();
        addPaymentGroup(content, boxes, "Bank", localPlayer.getBank());
        addPaymentGroup(content, boxes, "Properties", localPlayer.getBoardState().getAllProperties().values().stream()
                .flatMap(List::stream)
                .toList());
        addPaymentGroup(content, boxes, "Buildings", localPlayer.getBoardState().getAllImprovements().values().stream()
                .flatMap(List::stream)
                .toList());

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(Math.min(320, 44 + available.size() * 34));
        dialog.getDialogPane().setContent(scrollPane);

        Button confirmButton = (Button) dialog.getDialogPane().lookupButton(confirm);
        Runnable updateSummary = () -> {
            int selectedTotal = selectedPaymentTotal(boxes);
            summary.setText("Due " + amountDue + "M   Required " + requiredAmount + "M   Selected " + selectedTotal + "M");
            summary.setStyle("-fx-font-weight: 900; -fx-text-fill: "
                    + (selectedTotal >= requiredAmount ? "#237a50;" : "#c92e2f;"));
            confirmButton.setDisable(requiredAmount > 0 && selectedTotal < requiredAmount);
        };
        boxes.forEach(box -> box.selectedProperty().addListener((o, oldV, newV) -> updateSummary.run()));
        updateSummary.run();

        int[] remaining = {timeoutSeconds};
        Timeline timer = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    remaining[0]--;
                    if (remaining[0] <= 0) {
                        dialog.close();
                    } else {
                        timerLabel.setText("Time remaining: " + remaining[0] + "s");
                    }
                })
        );
        timer.setCycleCount(timeoutSeconds);
        timer.play();

        dialog.setResultConverter(button -> {
            if (button != confirm) {
                return null;
            }
            return boxes.stream()
                    .filter(CheckBox::isSelected)
                    .map(box -> (Card) box.getUserData())
                    .toList();
        });

        Optional<List<Card>> result = dialog.showAndWait();
        timer.stop();
        return result.orElse(List.of());
    }

    static boolean showNetworkReactionDialog(String actorName, String actionType,
                                             String description, int timeoutSeconds) {
        ButtonType useButton = new ButtonType("Use Just Say No", ButtonBar.ButtonData.OK_DONE);
        ButtonType declineButton = new ButtonType("Allow action", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        applyDialogStyle(alert);
        alert.setTitle("React to " + actionType);
        alert.setHeaderText(actorName + ": " + description);
        alert.setContentText("Use a Just Say No card to cancel this action? ("
                + timeoutSeconds + " seconds remaining)");
        alert.getButtonTypes().setAll(useButton, declineButton);

        int[] remaining = {timeoutSeconds};
        Timeline timer = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    remaining[0]--;
                    if (remaining[0] <= 0) {
                        alert.close();
                    } else {
                        alert.setContentText("Use a Just Say No card to cancel this action? ("
                                + remaining[0] + " seconds remaining)");
                    }
                })
        );
        timer.setCycleCount(timeoutSeconds);
        timer.play();

        boolean userChoseUse = alert.showAndWait().orElse(declineButton) == useButton;
        timer.stop();
        return userChoseUse;
    }

    static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        applyDialogStyle(alert);
        alert.setTitle("Move blocked");
        alert.setHeaderText("That move is not available");
        alert.setContentText(message == null ? "Unknown error" : message);
        alert.showAndWait();
    }

    static void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        applyDialogStyle(alert);
        alert.setTitle("Action");
        alert.setHeaderText("More choices needed");
        alert.setContentText(message);
        alert.showAndWait();
    }

    static void showWinner(String winnerName) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        applyDialogStyle(alert);
        alert.setTitle("Game Finished");
        alert.setHeaderText(winnerName + " wins!");
        alert.setContentText("They completed three full property sets.");
        alert.showAndWait();
    }

    static String readableColor(PropertyColor color) {
        return color.name().replace('_', ' ');
    }

    private static List<Card> tableCards(Player player) {
        List<Card> cards = new ArrayList<>(player.getBank());
        player.getBoardState().getAllProperties().values().forEach(cards::addAll);
        player.getBoardState().getAllImprovements().values().forEach(cards::addAll);
        return cards;
    }

    static String cardLabel(Card card) {
        List<String> details = new ArrayList<>();
        details.add(card.getType().name().replace('_', ' '));
        if (card instanceof PropertyCard propertyCard) {
            details.add(readableColor(propertyCard.getPropertyColor()));
        } else if (card instanceof WildCard wildCard) {
            details.add(wildCard.getSupportedColors().stream()
                    .sorted(Comparator.comparing(Enum::name))
                    .map(GuiDialogs::readableColor)
                    .reduce((first, second) -> first + "/" + second)
                    .orElseThrow());
        }
        details.add(card.getMonetaryValue() + "M");
        return card.getName() + " (" + String.join(", ", details) + ")";
    }

    private static boolean isPropertyLike(Card card) {
        return card != null
                && (card.getType() == CardType.PROPERTY || card.getType() == CardType.WILD_PROPERTY);
    }

    private static void applyDialogStyle(Dialog<?> dialog) {
        GuiStyles.applyDialogPane(dialog.getDialogPane());
    }
}