package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import javafx.scene.CacheHint;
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

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Renders the read-only parts of the table from the current {@link Game}: each player's property
 * sets, banks and improvements, with the active player highlighted. Pure view code — it builds
 * JavaFX nodes from game state and never mutates the game.
 */
final class GameTableRenderer {

    private GameTableRenderer() {
    }

    static void renderPlayerBlocks(VBox container, Game game, Player selfPlayer) {
        container.getChildren().clear();
        container.setFillWidth(true);
        Player active = game.getCurrentPlayer();
        FlowPane opponentRow = new FlowPane(16, 16);
        opponentRow.setAlignment(Pos.TOP_CENTER);
        for (Player player : game.getPlayers()) {
            if (player == selfPlayer) {
                continue;
            }
            opponentRow.getChildren().add(opponentPanel(player, player == active));
        }

        Label opponentsCaption = new Label("OPPONENTS");
        GuiStyles.applyTableCaption(opponentsCaption);
        VBox opponentsArea = new VBox(6, opponentsCaption, opponentRow);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        spacer.setMinHeight(12);

        container.getChildren().addAll(opponentsArea, spacer);

        if (selfPlayer != null) {
            Region divider = new Region();
            GuiStyles.applyTableDivider(divider);
            Label selfCaption = new Label("YOUR TABLEAU — " + selfPlayer.getName().toUpperCase());
            GuiStyles.applyTableCaption(selfCaption);
            container.getChildren().addAll(divider, selfCaption, selfPanel(selfPlayer, selfPlayer == active));
        }
    }

    static void renderHand(FlowPane handPane, Player player, Card selectedCard, Consumer<Card> onSelect) {
        handPane.getChildren().clear();
        for (Card card : player.getHand()) {
            StackPane view = cardView(card);
            view.setUserData(card);
            GuiStyles.applyCard(view, card, false, true, java.util.Objects.equals(card, selectedCard));
            view.setOnMouseClicked(event -> onSelect.accept(card));
            handPane.getChildren().add(view);
        }
    }

    /**
     * A full-size, non-interactive copy of a card, used for the play/draw/discard animations.
     */
    static StackPane flyingCardView(Card card) {
        StackPane view = cardView(card, false);
        // Rasterize once and transform the bitmap so high-res card images stay smooth while moving.
        view.setCache(true);
        view.setCacheHint(CacheHint.SPEED);
        return view;
    }

    static Label sectionTitle(String text) {
        Label label = new Label(text);
        GuiStyles.applySectionTitle(label);
        return label;
    }

// --- Player panels -----------------------------------------------------

    private static VBox opponentPanel(Player player, boolean active) {
        VBox panel = new VBox(8);
        GuiStyles.applyPlayerBlock(panel, false, active);
        panel.setMinWidth(280);
        panel.setMaxWidth(360);
        panel.getChildren().addAll(
                headerRow(player, active),
                statPills(player),
                propertyTiles(player, true));
        return panel;
    }

    private static VBox selfPanel(Player player, boolean active) {
        VBox panel = new VBox(12);
        GuiStyles.applyPlayerBlock(panel, true, active);
        panel.setMaxWidth(940);
        panel.getChildren().addAll(
                headerRow(player, active),
                statPills(player),
                propertyTiles(player, false));
        return panel;
    }

    private static HBox headerRow(Player player, boolean active) {
        Label avatar = new Label(player.getName().substring(0, 1).toUpperCase());
        avatar.setMinSize(34, 34);
        avatar.setAlignment(Pos.CENTER);
        GuiStyles.applyAvatar(avatar);

        Label name = new Label(player.getName());
        GuiStyles.applyOpponentPlayerName(name);

        HBox row = new HBox(10, avatar, name);
        row.setAlignment(Pos.CENTER_LEFT);
        if (active) {
            Label turn = new Label("● TURN");
            GuiStyles.applyStatusPill(turn);
            row.getChildren().add(turn);
        }
        return row;
    }

    private static HBox statPills(Player player) {
        long completeSets = player.getBoardState().getAllProperties().keySet().stream()
                .filter(color -> player.getBoardState().isCompleteSet(color))
                .count();
        HBox row = new HBox(8,
                pill("✋ " + player.getHandSize()),
                pill("🏦 " + totalValue(player.getBank()) + "M"),
                pill("🏠 " + completeSets + "/3 sets"));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static Label pill(String text) {
        Label label = new Label(text);
        GuiStyles.applyStatusPill(label);
        return label;
    }

    private static FlowPane propertyTiles(Player player, boolean mini) {
        FlowPane flow = new FlowPane(mini ? 8 : 10, mini ? 8 : 10);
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
            flow.getChildren().add(propertySetTile(player, color, cards,
                    improvements.getOrDefault(color, List.of()), mini));
        }
        if (!any) {
            Label empty = new Label("No properties yet");
            GuiStyles.applyOpponentEmptyLabel(empty);
            flow.getChildren().add(empty);
        }
        return flow;
    }

    private static VBox propertySetTile(Player player, PropertyColor color,
                                        List<Card> cards, List<ActionCard> improvements, boolean mini) {
        boolean complete = player.getBoardState().isCompleteSet(color);

        VBox tile = new VBox(1);
        tile.setAlignment(Pos.CENTER);
        GuiStyles.applyPropertySetTile(tile, color, complete, mini);

        Label name = new Label(shortColor(color));
        GuiStyles.applyTileColorName(name, mini);

        Label count = new Label(cards.size() + "/" + color.getSetSize());
        GuiStyles.applyTileCount(count, mini);

        tile.getChildren().addAll(name, count);

        if (!improvements.isEmpty()) {
            StringBuilder badges = new StringBuilder();
            for (ActionCard improvement : improvements) {
                badges.append(improvement.getActionType() == ActionType.HOTEL ? "🏨" : "🏠");
            }
            Label improvementLabel = new Label(badges.toString());
            GuiStyles.applyTileBadge(improvementLabel, mini);
            tile.getChildren().add(improvementLabel);
        }
        if (complete) {
            Label check = new Label("✓ SET");
            GuiStyles.applyTileBadge(check, mini);
            tile.getChildren().add(check);
        }
        return tile;
    }

    private static String shortColor(PropertyColor color) {
        return switch (color) {
            case BROWN -> "BROWN";
            case LIGHT_BLUE -> "LT BLUE";
            case PINK -> "PINK";
            case ORANGE -> "ORANGE";
            case RED -> "RED";
            case YELLOW -> "YELLOW";
            case GREEN -> "GREEN";
            case DARK_BLUE -> "DK BLUE";
            case RAILROAD -> "RAIL";
            case UTILITY -> "UTIL";
        };
    }

    // --- Card views (hand) -------------------------------------------------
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
