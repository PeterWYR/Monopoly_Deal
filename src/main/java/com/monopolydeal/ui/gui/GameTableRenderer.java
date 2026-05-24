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
        currentPlayerPanel.setStyle(GuiStyles.CURRENT_PLAYER_PANEL);
        currentPlayerPanel.getChildren().setAll(
                sectionTitle("Current Player"),
                playerHeader(player),
                metric("Hand", String.valueOf(player.getHandSize())),
                metric("Bank", totalValue(player.getBank()) + "M"),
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
            panel.setPadding(new Insets(16));
            panel.setStyle("-fx-background-color: rgba(255,255,255,0.82);"
                    + "-fx-background-radius: 8; -fx-border-radius: 8;"
                    + "-fx-border-color: rgba(20,54,48,0.12);"
                    + "-fx-effect: dropshadow(gaussian, rgba(20,54,48,0.10), 10, 0.18, 0, 2);");
            panel.getChildren().addAll(
                    playerHeader(player),
                    metric("Hand", String.valueOf(player.getHandSize())),
                    metric("Bank", totalValue(player.getBank()) + "M"),
                    propertyGrid(player));
            opponentsPanel.getChildren().add(panel);
        }
    }

    static void renderHand(FlowPane handPane, Player player, Card selectedCard, Consumer<Card> onSelect) {
        handPane.getChildren().clear();
        for (Card card : player.getHand()) {
            StackPane view = cardView(card);
            view.setStyle(view.getStyle() + "-fx-cursor: hand;");
            if (card == selectedCard) {
                view.setStyle(view.getStyle()
                        + "-fx-border-color: #f4d35e;"
                        + "-fx-effect: dropshadow(gaussian, rgba(244,211,94,0.72), 18, 0.35, 0, 0);");
            }
            view.setOnMouseClicked(event -> onSelect.accept(card));
            handPane.getChildren().add(view);
        }
    }

    static Label sectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 13; -fx-font-weight: 900; -fx-text-fill: #24443d;");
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
            colorChip.setStyle("-fx-padding: 7 9; -fx-background-radius: 7;"
                    + "-fx-text-fill: white; -fx-font-size: 10; -fx-font-weight: 900;"
                    + "-fx-background-color: " + GuiStyles.propertyColor(color) + ";");
            Label setState = new Label(complete ? "COMPLETE SET" : "Open Set");
            setState.setStyle("-fx-padding: 6 8; -fx-background-radius: 7;"
                    + "-fx-font-size: 10; -fx-font-weight: 900;"
                    + (complete
                    ? "-fx-background-color: rgba(35,122,80,0.15); -fx-text-fill: #237a50;"
                    : "-fx-background-color: rgba(20,54,48,0.08); -fx-text-fill: #56716a;"));
            FlowPane cardsPane = cardFlow(cards);
            propertyLine.getChildren().addAll(colorChip, setState, cardsPane);
            row.getChildren().add(propertyLine);
            List<ActionCard> colorImprovements = improvements.getOrDefault(color, List.of());
            if (!colorImprovements.isEmpty()) {
                HBox improvementLine = new HBox(8);
                improvementLine.setAlignment(Pos.CENTER_LEFT);
                Label improvementLabel = new Label("Buildings");
                improvementLabel.setMinWidth(104);
                improvementLabel.setStyle("-fx-padding: 6 9; -fx-background-radius: 7;"
                        + "-fx-text-fill: #24443d; -fx-font-size: 10; -fx-font-weight: 900;"
                        + "-fx-background-color: rgba(20,54,48,0.10);");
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
        VBox body = new VBox(6);
        body.setAlignment(Pos.TOP_LEFT);
        body.setPadding(new Insets(0, 10, 10, 10));

        Label accent = new Label();
        accent.setMinHeight(8);
        accent.setMaxWidth(Double.MAX_VALUE);
        accent.setStyle("-fx-background-radius: 8 8 0 0;"
                + "-fx-background-color: " + GuiStyles.cardAccent(card) + ";");

        Label type = new Label(card.getType().name().replace('_', ' '));
        type.setStyle("-fx-font-size: 10; -fx-font-weight: 900; -fx-text-fill: rgba(20,38,35,0.62);");
        Label name = new Label(card.getName());
        name.setStyle("-fx-font-size: " + (mini ? 11 : 14)
                + "; -fx-font-weight: 900; -fx-text-fill: #142c27;");
        name.setWrapText(true);
        Label value = new Label(card.getMonetaryValue() + "M");
        value.setStyle("-fx-font-size: " + (mini ? 14 : 18)
                + "; -fx-font-weight: 900; -fx-text-fill: #d71f32;");

        body.getChildren().addAll(accent, type, name, value);
        StackPane wrapper = new StackPane(body);
        wrapper.setStyle(GuiStyles.CARD_BASE
                + (mini ? GuiStyles.MINI_CARD_SIZE : "")
                + GuiStyles.cardBackground(card));
        return wrapper;
    }

    private static HBox playerHeader(Player player) {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label avatar = new Label(player.getName().substring(0, 1).toUpperCase());
        avatar.setMinWidth(36);
        avatar.setMinHeight(36);
        avatar.setAlignment(Pos.CENTER);
        avatar.setStyle("-fx-background-radius: 999; -fx-background-color: #d71f32;"
                + "-fx-text-fill: white; -fx-font-weight: 900;");
        Label name = new Label(player.getName());
        name.setStyle("-fx-font-size: 19; -fx-font-weight: 900; -fx-text-fill: #14352f;");
        header.getChildren().addAll(avatar, name);
        return header;
    }

    private static HBox metric(String label, String value) {
        HBox box = new HBox(8);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(8, 10, 8, 10));
        box.setStyle("-fx-background-color: rgba(20,54,48,0.08); -fx-background-radius: 7;");
        Label key = new Label(label);
        key.setStyle("-fx-text-fill: #56716a; -fx-font-size: 12; -fx-font-weight: 800;");
        Label val = new Label(value);
        val.setStyle("-fx-text-fill: #14352f; -fx-font-size: 14; -fx-font-weight: 900;");
        box.getChildren().addAll(key, val);
        return box;
    }

    private static int totalValue(List<Card> cards) {
        return cards.stream().mapToInt(Card::getMonetaryValue).sum();
    }
}