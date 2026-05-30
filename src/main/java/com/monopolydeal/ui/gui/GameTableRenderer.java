package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

final class GameTableRenderer {
    private GameTableRenderer() {
    }

    static void renderCurrentPlayer(VBox currentPlayerPanel, Player player) {
        currentPlayerPanel.getChildren().setAll(
                sectionTitle("Current Player"),
                playerHeader(player, false),
                metricRow(
                        metric("Hand", String.valueOf(player.getHandSize()), false),
                        metric("Bank", totalValue(player.getBank()) + "M", false)),
                sectionTitle("Bank"),
                cardFlow(player.getBank()),
                sectionTitle("Properties"),
                propertyGrid(player));
    }

    static void renderOpponents(FlowPane opponentsPanel, Game game) {
        opponentsPanel.getChildren().clear();
        for (Player player : game.getPlayers()) {
            if (player == game.getCurrentPlayer()) {
                continue;
            }
            VBox panel = new VBox(12);
            panel.setPrefWidth(280);
            panel.setMaxWidth(300);
            GuiStyles.applyOpponentCard(panel);
            panel.getChildren().addAll(
                    playerHeader(player, true),
                    metricRow(
                            metric("Hand", String.valueOf(player.getHandSize()), true),
                            metric("Bank", totalValue(player.getBank()) + "M", true)),
                    opponentPropertySummary(player));
            opponentsPanel.getChildren().add(panel);
        }
    }

    static void renderHand(FlowPane handPane, Player player, Card selectedCard, Consumer<Card> onSelect) {
        handPane.getChildren().clear();
        for (Card card : player.getHand()) {
            StackPane view = cardView(card);
            GuiStyles.applyCard(view, card, false, true, card == selectedCard);
            view.setOnMouseClicked(event -> onSelect.accept(card));
            handPane.getChildren().add(view);
        }
    }

    static Label sectionTitle(String text) {
        Label label = new Label(text);
        GuiStyles.applySectionTitle(label);
        return label;
    }

    private static VBox propertyGrid(Player player) {
        VBox grid = new VBox(8);
        Map<PropertyColor, List<Card>> properties = new EnumMap<>(player.getBoardState().getAllProperties());
        Map<PropertyColor, List<ActionCard>> improvements = new EnumMap<>(player.getBoardState().getAllImprovements());
        for (PropertyColor color : PropertyColor.values()) {
            List<Card> cards = properties.getOrDefault(color, List.of());
            if (cards.isEmpty()) {
                continue;
            }
            VBox row = new VBox(6);
            HBox propertyLine = new HBox(8);
            propertyLine.setAlignment(Pos.CENTER_LEFT);
            boolean complete = player.getBoardState().isCompleteSet(color);
            Label colorChip = new Label(color.name().replace('_', ' ')
                    + "  " + cards.size() + "/" + color.getSetSize());
            colorChip.setMinWidth(124);
            GuiStyles.applyPropertyChip(colorChip, GuiStyles.propertyColor(color));
            Label setState = new Label(complete ? "COMPLETE SET" : "Open Set");
            GuiStyles.applySetState(setState, complete);
            FlowPane cardsPane = cardFlow(cards);
            propertyLine.getChildren().addAll(colorChip, setState, cardsPane);
            row.getChildren().add(propertyLine);
            List<ActionCard> colorImprovements = improvements.getOrDefault(color, List.of());
            if (!colorImprovements.isEmpty()) {
                HBox improvementLine = new HBox(8);
                improvementLine.setAlignment(Pos.CENTER_LEFT);
                Label improvementLabel = new Label("Buildings");
                improvementLabel.setMinWidth(104);
                GuiStyles.applyImprovementChip(improvementLabel);
                improvementLine.getChildren().addAll(improvementLabel, cardFlow(new ArrayList<>(colorImprovements)));
                row.getChildren().add(improvementLine);
            }
            grid.getChildren().add(row);
        }
        if (grid.getChildren().isEmpty()) {
            Label empty = new Label("No properties");
            GuiStyles.applyEmptyLabel(empty);
            grid.getChildren().add(empty);
        }
        return grid;
    }

    private static FlowPane cardFlow(List<Card> cards) {
        FlowPane flow = new FlowPane(8, 8);
        for (Card card : cards) {
            flow.getChildren().add(cardView(card, true));
        }
        if (cards.isEmpty()) {
            Label empty = new Label("Empty");
            GuiStyles.applyEmptyLabel(empty);
            flow.getChildren().add(empty);
        }
        return flow;
    }

    private static StackPane cardView(Card card) {
        return cardView(card, false);
    }

    private static StackPane cardView(Card card, boolean mini) {
        return CardImageResolver.imageFor(card)
                .map(image -> imageCardView(card, image, mini))
                .orElseGet(() -> drawnCardView(card, mini));
    }

    private static StackPane imageCardView(Card card, Image image, boolean mini) {
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(mini ? 90 : 120);
        imageView.setFitHeight(mini ? 120 : 160);
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);

        StackPane wrapper = new StackPane(imageView);
        GuiStyles.applyCard(wrapper, card, mini, false, false);
        return wrapper;
    }

    private static StackPane drawnCardView(Card card, boolean mini) {
        VBox body = new VBox(mini ? 4 : 6);
        body.setAlignment(Pos.TOP_LEFT);
        body.setPadding(new Insets(0, 10, 10, 10));

        Label accent = new Label();
        accent.setMaxWidth(Double.MAX_VALUE);
        GuiStyles.applyCardAccent(accent, card);

        Label type = new Label(card.getType().name().replace('_', ' '));
        GuiStyles.applyCardType(type);

        Label name = new Label(card.getName());
        GuiStyles.applyCardName(name, mini);
        name.setWrapText(true);
        name.setMaxHeight(mini ? 40 : 60);

        HBox valueContainer = new HBox();
        GuiStyles.applyCardValueContainer(valueContainer);
        Label value = new Label(card.getMonetaryValue() + "M");
        GuiStyles.applyCardValue(value, mini);
        valueContainer.getChildren().add(value);

        body.getChildren().addAll(accent, type, name, valueContainer);
        StackPane wrapper = new StackPane(body);
        GuiStyles.applyCard(wrapper, card, mini, false, false);
        return wrapper;
    }

    private static HBox playerHeader(Player player, boolean onDark) {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label avatar = new Label(player.getName().substring(0, 1).toUpperCase());
        avatar.setMinWidth(36);
        avatar.setMinHeight(36);
        avatar.setAlignment(Pos.CENTER);
        GuiStyles.applyAvatar(avatar);
        Label name = new Label(player.getName());
        if (onDark) {
            GuiStyles.applyOpponentPlayerName(name);
        } else {
            GuiStyles.applyPlayerName(name);
        }
        header.getChildren().addAll(avatar, name);
        return header;
    }

    private static HBox metric(String label, String value, boolean onDark) {
        HBox box = new HBox(8);
        box.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(box, Priority.ALWAYS);
        if (onDark) {
            GuiStyles.applyOpponentMetricBox(box);
        } else {
            GuiStyles.applyMetricBox(box);
        }
        Label key = new Label(label);
        if (onDark) {
            GuiStyles.applyOpponentMetricKey(key);
        } else {
            GuiStyles.applyMetricKey(key);
        }
        Label val = new Label(value);
        if (onDark) {
            GuiStyles.applyOpponentMetricValue(val);
        } else {
            GuiStyles.applyMetricValue(val);
        }
        box.getChildren().addAll(key, val);
        return box;
    }

    private static VBox opponentPropertySummary(Player player) {
        VBox summary = new VBox(6);
        Map<PropertyColor, List<Card>> properties = player.getBoardState().getAllProperties();
        boolean hasProperties = properties.values().stream().anyMatch(cards -> !cards.isEmpty());
        if (!hasProperties) {
            Label empty = new Label("No properties");
            GuiStyles.applyOpponentEmptyLabel(empty);
            summary.getChildren().add(empty);
            return summary;
        }
        for (PropertyColor color : PropertyColor.values()) {
            List<Card> cards = properties.getOrDefault(color, List.of());
            if (cards.isEmpty()) {
                continue;
            }
            Label colorChip = new Label(color.name().replace('_', ' ')
                    + "  " + cards.size() + "/" + color.getSetSize());
            GuiStyles.applyPropertyChip(colorChip, GuiStyles.propertyColor(color));
            summary.getChildren().add(colorChip);
        }
        return summary;
    }

    private static HBox metricRow(HBox first, HBox second) {
        HBox row = new HBox(8);
        row.getChildren().addAll(first, second);
        return row;
    }

    private static int totalValue(List<Card> cards) {
        return cards.stream().mapToInt(Card::getMonetaryValue).sum();
    }
}
