package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.PropertyColor;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

final class GameTableRenderer {
    private static final int[] DENOMINATIONS = {10, 5, 4, 3, 2, 1};

    private GameTableRenderer() {
    }

    static void renderPlayerBlocks(VBox container, Game game, Player selfPlayer) {
        container.getChildren().clear();
        Player active = game.getCurrentPlayer();
        if (selfPlayer != null) {
            container.getChildren().add(playerBlock(selfPlayer, true, selfPlayer == active));
        }
        for (Player player : game.getPlayers()) {
            if (player == selfPlayer) {
                continue;
            }
            container.getChildren().add(playerBlock(player, false, player == active));
        }
    }

    static void renderHand(FlowPane handPane, Player player, Card selectedCard, Consumer<Card> onSelect) {
        handPane.getChildren().clear();
        for (Card card : player.getHand()) {
            StackPane view = cardView(card);
            GuiStyles.applyCard(view, card, false, true, java.util.Objects.equals(card, selectedCard));
            view.setOnMouseClicked(event -> onSelect.accept(card));
            handPane.getChildren().add(view);
        }
    }

    static Label sectionTitle(String text) {
        Label label = new Label(text);
        GuiStyles.applySectionTitle(label);
        return label;
    }

    private static VBox playerBlock(Player player, boolean self, boolean active) {
        VBox block = new VBox(12);
        GuiStyles.applyPlayerBlock(block, self, active);

        block.getChildren().addAll(
                playerHeaderRow(player),
                bankRow(player),
                propertiesRow(player));
        return block;
    }

    private static HBox playerHeaderRow(Player player) {
        Label avatar = new Label(player.getName().substring(0, 1).toUpperCase());
        avatar.setMinWidth(34);
        avatar.setMinHeight(34);
        avatar.setAlignment(Pos.CENTER);
        GuiStyles.applyAvatar(avatar);

        Label name = new Label(player.getName());
        GuiStyles.applyOpponentPlayerName(name);

        Label hand = new Label("Hand: " + player.getHandSize());
        GuiStyles.applyHandCountPill(hand);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(10, avatar, name, spacer, hand);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static HBox bankRow(Player player) {
        VBox totalColumn = new VBox(2);
        totalColumn.setAlignment(Pos.CENTER);
        totalColumn.setMinWidth(88);
        Label total = new Label(totalValue(player.getBank()) + "M");
        GuiStyles.applyBankTotal(total);
        Label totalLabel = new Label("BANK");
        GuiStyles.applyCounterLabel(totalLabel);
        totalColumn.getChildren().addAll(total, totalLabel);

        Map<Integer, Long> bankCounts = player.getBank().stream()
                .collect(Collectors.groupingBy(Card::getMonetaryValue, Collectors.counting()));

        FlowPane chipsFlow = new FlowPane(8, 8);
        chipsFlow.setAlignment(Pos.CENTER_LEFT);
        for (int value : DENOMINATIONS) {
            int count = bankCounts.getOrDefault(value, 0L).intValue();
            chipsFlow.getChildren().add(denominationChip(value, count));
        }

        HBox row = new HBox(14, totalColumn, chipsFlow);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(chipsFlow, Priority.ALWAYS);
        return row;
    }

    private static StackPane denominationChip(int value, int count) {
        boolean has = count > 0;
        Label face = new Label(value + "M");
        GuiStyles.applyDenominationFace(face, has);
        Label countLabel = new Label(String.valueOf(count));
        GuiStyles.applyDenominationCount(countLabel, has);
        VBox content = new VBox(0, face, countLabel);
        content.setAlignment(Pos.CENTER);
        StackPane chip = new StackPane(content);
        GuiStyles.applyDenominationChip(chip, has);
        return chip;
    }

    private static FlowPane propertiesRow(Player player) {
        FlowPane flow = new FlowPane(10, 8);
        flow.setAlignment(Pos.CENTER_LEFT);
        Map<PropertyColor, List<Card>> properties = player.getBoardState().getAllProperties();
        Map<PropertyColor, List<ActionCard>> improvements = player.getBoardState().getAllImprovements();

        boolean any = false;
        for (PropertyColor color : PropertyColor.values()) {
            List<Card> cards = properties.getOrDefault(color, List.of());
            if (cards.isEmpty()) {
                continue;
            }
            any = true;
            flow.getChildren().add(propertySetGroup(player, color, cards,
                    improvements.getOrDefault(color, List.of())));
        }
        if (!any) {
            Label empty = new Label("No properties");
            GuiStyles.applyOpponentEmptyLabel(empty);
            flow.getChildren().add(empty);
        }
        return flow;
    }

    private static HBox propertySetGroup(Player player, PropertyColor color,
                                         List<Card> cards, List<ActionCard> improvements) {
        boolean complete = player.getBoardState().isCompleteSet(color);

        Label chip = new Label(color.name().replace('_', ' ')
                + "  " + cards.size() + "/" + color.getSetSize()
                + (complete ? "  ✓" : ""));
        GuiStyles.applyPropertyChip(chip, GuiStyles.propertyColor(color));

        FlowPane mini = new FlowPane(4, 4);
        for (Card card : cards) {
            mini.getChildren().add(cardView(card, true));
        }
        for (ActionCard improvement : improvements) {
            mini.getChildren().add(cardView(improvement, true));
        }
        HBox group = new HBox(8, chip, mini);
        group.setAlignment(Pos.CENTER_LEFT);
        group.setPadding(new Insets(2, 8, 2, 4));
        return group;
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
        imageView.setFitWidth(mini ? 62 : 120);
        imageView.setFitHeight(mini ? 82 : 160);
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);

        StackPane wrapper = new StackPane(imageView);
        GuiStyles.applyCard(wrapper, card, mini, false, false);
        return wrapper;
    }

    private static StackPane drawnCardView(Card card, boolean mini) {
        VBox body = new VBox(mini ? 2 : 6);
        body.setAlignment(Pos.TOP_LEFT);
        body.setPadding(new Insets(0, mini ? 6 : 10, mini ? 6 : 10, mini ? 6 : 10));

        Label accent = new Label();
        accent.setMaxWidth(Double.MAX_VALUE);
        GuiStyles.applyCardAccent(accent, card);

        Label name = new Label(card.getName());
        GuiStyles.applyCardName(name, mini);
        name.setWrapText(true);
        name.setMaxHeight(mini ? 32 : 60);

        Label value = new Label(card.getMonetaryValue() + "M");
        GuiStyles.applyCardValue(value, mini);
        if (mini) {
            body.getChildren().addAll(accent, name, value);
        } else {
            Label type = new Label(card.getType().name().replace('_', ' '));
            GuiStyles.applyCardType(type);
            HBox valueContainer = new HBox(value);
            GuiStyles.applyCardValueContainer(valueContainer);
            body.getChildren().addAll(accent, type, name, valueContainer);
        }
        StackPane wrapper = new StackPane(body);
        GuiStyles.applyCard(wrapper, card, mini, false, false);
        return wrapper;
    }

    private static int totalValue(List<Card> cards) {
        return cards.stream().mapToInt(Card::getMonetaryValue).sum();
    }
}
