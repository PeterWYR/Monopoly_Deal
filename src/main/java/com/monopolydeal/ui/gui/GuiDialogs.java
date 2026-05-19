package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.WildCard;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.PropertyColor;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Dialog;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
        dialog.setTitle(title);
        dialog.setHeaderText("Choose target player");
        dialog.setContentText("Player");
        String chosen = dialog.showAndWait().orElseThrow(() -> new IllegalArgumentException("No player selected."));
        return players.stream()
                .filter(player -> player.getName().equals(chosen))
                .findFirst()
                .orElseThrow();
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
        ChoiceDialog<PropertyColor> dialog = new ChoiceDialog<>(colors.getFirst(), colors);
        dialog.setTitle(title);
        dialog.setHeaderText(player.getName() + " property colors");
        dialog.setContentText("Color");
        return dialog.showAndWait().orElseThrow(() -> new IllegalArgumentException("No color selected."));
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
        dialog.setTitle(title);
        dialog.setHeaderText(title);
        dialog.setContentText("Card");
        String chosen = dialog.showAndWait().orElseThrow(() -> new IllegalArgumentException("No card selected."));
        return cardsByLabel.get(chosen);
    }

    static List<Card> choosePaymentCards(Player payer, String title) {
        List<Card> available = tableCards(payer);
        if (available.isEmpty()) {
            return List.of();
        }

        Dialog<List<Card>> dialog = new Dialog<>();
        dialog.setTitle("Choose Payment");
        dialog.setHeaderText(title);
        ButtonType confirm = new ButtonType("Pay selected", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirm, ButtonType.CANCEL);

        VBox content = new VBox(8);
        content.setPadding(new Insets(8));
        List<CheckBox> boxes = new ArrayList<>();
        for (Card card : available) {
            CheckBox box = new CheckBox(cardLabel(card));
            box.setUserData(card);
            boxes.add(box);
            content.getChildren().add(box);
        }
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(Math.min(320, 44 + available.size() * 34));
        dialog.getDialogPane().setContent(scrollPane);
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
        ButtonType skip = new ButtonType("Let it happen", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert prompt = new Alert(Alert.AlertType.CONFIRMATION);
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

    static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Move blocked");
        alert.setHeaderText("That move is not available");
        alert.setContentText(message == null ? "Unknown error" : message);
        alert.showAndWait();
    }

    static void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Action");
        alert.setHeaderText("More choices needed");
        alert.setContentText(message);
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

    private static String cardLabel(Card card) {
        return card.getName() + " (" + card.getType().name().replace('_', ' ')
                + ", " + card.getMonetaryValue() + "M)";
    }

    private static boolean isPropertyLike(Card card) {
        return card != null
                && (card.getType() == CardType.PROPERTY || card.getType() == CardType.WILD_PROPERTY);
    }
}
