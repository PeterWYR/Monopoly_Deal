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
                playerHeader(player),
                metricRow(
                        metric("Hand", String.valueOf(player.getHandSize())),
                        metric("Bank", totalValue(player.getBank()) + "M")),
                sectionTitle("Bank"),
                cardFlow(player.getBank()),
                sectionTitle("Properties"),
                propertyGrid(player));
    }

    static void renderOpponents(VBox opponentsPanel, Game game) {
        opponentsPanel.getChildren().clear();
        opponentsPanel.getChildren().add(sectionTitle("Players"));
        for (Player player : game.getPlayers()) {
            if (player == game.getCurrentPlayer()) {
                continue;
            }
            VBox panel = new VBox(12);
            panel.getStyleClass().add("opponent-card");
            panel.getChildren().addAll(
                    playerHeader(player),
                    metricRow(
                            metric("Hand", String.valueOf(player.getHandSize())),
                            metric("Bank", totalValue(player.getBank()) + "M")),
                    propertyGrid(player));
            opponentsPanel.getChildren().add(panel);
        }
    }

    static void renderHand(FlowPane handPane, Player player, Card selectedCard, Consumer<Card> onSelect) {
        handPane.getChildren().clear();
        for (Card card : player.getHand()) {
            StackPane view = cardView(card);
            view.getStyleClass().add("card-interactive");
            if (card == selectedCard) {
                view.getStyleClass().add("card-selected");
            }
            view.setOnMouseClicked(event -> onSelect.accept(card));
            handPane.getChildren().add(view);
        }
    }

    static Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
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
            colorChip.getStyleClass().add("property-chip");
            colorChip.setStyle("-fx-background-color: " + GuiStyles.propertyColor(color) + ";");
            Label setState = new Label(complete ? "COMPLETE SET" : "Open Set");
            setState.getStyleClass().addAll("set-state", complete ? "set-complete" : "set-open");
            FlowPane cardsPane = cardFlow(cards);
            propertyLine.getChildren().addAll(colorChip, setState, cardsPane);
            row.getChildren().add(propertyLine);
            List<ActionCard> colorImprovements = improvements.getOrDefault(color, List.of());
            if (!colorImprovements.isEmpty()) {
                HBox improvementLine = new HBox(8);
                improvementLine.setAlignment(Pos.CENTER_LEFT);
                Label improvementLabel = new Label("Buildings");
                improvementLabel.setMinWidth(104);
                improvementLabel.getStyleClass().add("property-chip"); // Reusing for similar look
                improvementLabel.setStyle("-fx-text-fill: #24443d; -fx-background-color: rgba(20,54,48,0.10);");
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
        VBox body = new VBox(mini ? 4 : 6);
        body.setAlignment(Pos.TOP_LEFT);
        body.setPadding(new Insets(0, 10, 10, 10));

        Label accent = new Label();
        accent.getStyleClass().add("card-accent");
        accent.setMaxWidth(Double.MAX_VALUE);
        accent.setStyle("-fx-background-color: " + GuiStyles.cardAccent(card) + ";");

        Label type = new Label(card.getType().name().replace('_', ' '));
        type.getStyleClass().add("card-type");

        Label name = new Label(card.getName());
        name.getStyleClass().add("card-name");
        name.setWrapText(true);
        name.setMaxHeight(mini ? 40 : 60);

        HBox valueContainer = new HBox();
        valueContainer.getStyleClass().add("card-value-container");
        Label value = new Label(card.getMonetaryValue() + "M");
        value.getStyleClass().add("card-value");
        valueContainer.getChildren().add(value);

        body.getChildren().addAll(accent, type, name, valueContainer);
        StackPane wrapper = new StackPane(body);
        wrapper.getStyleClass().add("card-base");
        if (mini) wrapper.getStyleClass().add("card-mini");
        wrapper.getStyleClass().add(GuiStyles.cardClass(card));
        return wrapper;
    }

    private static HBox playerHeader(Player player) {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label avatar = new Label(player.getName().substring(0, 1).toUpperCase());
        avatar.setMinWidth(36);
        avatar.setMinHeight(36);
        avatar.setAlignment(Pos.CENTER);
        avatar.getStyleClass().add("avatar");
        Label name = new Label(player.getName());
        name.getStyleClass().add("player-name");
        header.getChildren().addAll(avatar, name);
        return header;
    }

    private static HBox metric(String label, String value) {
        HBox box = new HBox(8);
        box.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(box, Priority.ALWAYS);
        box.getStyleClass().add("metric-box");
        Label key = new Label(label);
        key.getStyleClass().add("metric-key");
        Label val = new Label(value);
        val.getStyleClass().add("metric-val");
        box.getChildren().addAll(key, val);
        return box;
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