package com.monopolydeal.ui.gui;

import com.monopolydeal.controller.GameController;
import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.WildCard;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.PropertyColor;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class MonopolyDealFxApplication extends Application {
    private static final String FONT_FAMILY = "\"Avenir Next\", \"Inter\", \"SF Pro Display\", Arial, sans-serif";
    private static final String ROOT_STYLE = "-fx-font-family: " + FONT_FAMILY + ";"
            + "-fx-background-color: linear-gradient(to bottom right, #12372f, #1b4c3d 46%, #e8d8a8);";
    private static final String START_STYLE = "-fx-background-color: "
            + "radial-gradient(center 20% 20%, radius 70%, rgba(255,255,255,0.20), transparent), "
            + "linear-gradient(to bottom right, #0f332d, #175242 58%, #e0be68);";
    private static final String PANEL_STYLE = "-fx-background-color: rgba(255,255,255,0.92);"
            + "-fx-border-color: rgba(14,43,37,0.12);";
    private static final String CARD_BASE_STYLE = "-fx-pref-width: 118; -fx-pref-height: 142;"
            + "-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-width: 2;"
            + "-fx-border-color: rgba(8,28,25,0.18);"
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.18), 12, 0.22, 0, 4);";
    private static final String MINI_CARD_SIZE = "-fx-pref-width: 86; -fx-pref-height: 104;";

    private static GameController configuredController;

    private GameController gameController;
    private BorderPane root;
    private VBox eventLog;
    private FlowPane handPane;
    private VBox currentPlayerPanel;
    private VBox opponentsPanel;
    private Label statusLabel;
    private Label turnLabel;
    private Label actionsLabel;
    private Card selectedCard;

    public static void setGameController(GameController gameController) {
        configuredController = Objects.requireNonNull(gameController, "gameController");
    }

    @Override
    public void start(Stage stage) {
        if (configuredController == null) {
            throw new IllegalStateException("Game controller has not been configured");
        }
        gameController = configuredController;
        root = new BorderPane();
        root.setStyle(ROOT_STYLE);

        Scene scene = new Scene(root, 1280, 820);

        stage.setTitle("Monopoly Deal");
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.setScene(scene);
        showStartScreen();
        stage.show();
    }

    private void showStartScreen() {
        VBox hero = new VBox(22);
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setPadding(new Insets(72));
        hero.setStyle(START_STYLE);

        Label title = new Label("Monopoly Deal");
        title.setStyle("-fx-font-size: 64; -fx-font-weight: 900; -fx-text-fill: white;");
        Label subtitle = new Label("Engine-backed JavaFX table with fast turn controls and live board state.");
        subtitle.setMaxWidth(620);
        subtitle.setStyle("-fx-font-size: 18; -fx-text-fill: rgba(255,255,255,0.82);");

        TextField playerOne = playerField("Alice");
        TextField playerTwo = playerField("Bob");
        TextField playerThree = playerField("");

        HBox form = new HBox(12, playerOne, playerTwo, playerThree);
        form.setAlignment(Pos.CENTER_LEFT);

        Button start = new Button("Start Game");
        start.setStyle(primaryButtonStyle() + "-fx-min-height: 48; -fx-padding: 0 24; -fx-font-size: 15;");
        start.setOnAction(event -> {
            List<String> names = new ArrayList<>();
            addName(names, playerOne);
            addName(names, playerTwo);
            addName(names, playerThree);
            if (names.size() < 2) {
                showError("Game requires at least two players.");
                return;
            }
            gameController.startGame(names);
            log("Game started with " + names.size() + " players.");
            showGameTable();
        });

        VBox panel = new VBox(18, title, subtitle, form, start);
        panel.setMaxWidth(760);
        hero.getChildren().add(panel);
        root.setCenter(hero);
        root.setTop(null);
        root.setLeft(null);
        root.setRight(null);
        root.setBottom(null);
    }

    private TextField playerField(String text) {
        TextField field = new TextField(text);
        field.setPromptText("Player name");
        field.setPrefWidth(190);
        field.setMinHeight(44);
        field.setStyle("-fx-background-radius: 7; -fx-border-radius: 7;"
                + "-fx-border-color: rgba(255,255,255,0.32);"
                + "-fx-background-color: rgba(255,255,255,0.14);"
                + "-fx-text-fill: white; -fx-prompt-text-fill: rgba(255,255,255,0.58);");
        return field;
    }

    private void addName(List<String> names, TextField field) {
        String value = field.getText();
        if (value != null && !value.isBlank()) {
            names.add(value.trim());
        }
    }

    private void showGameTable() {
        root.setTop(buildHeader());
        root.setLeft(buildCurrentPlayerPanel());
        root.setCenter(buildCenterTable());
        root.setRight(buildEventPanel());
        root.setBottom(buildHandPanel());
        refresh();
    }

    private HBox buildHeader() {
        HBox header = new HBox(18);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18, 24, 14, 24));
        header.setStyle("-fx-background-color: rgba(10,31,28,0.92);"
                + "-fx-border-color: rgba(255,255,255,0.10); -fx-border-width: 0 0 1 0;");

        Label title = new Label("Monopoly Deal");
        title.setStyle("-fx-font-size: 28; -fx-font-weight: 900; -fx-text-fill: white;");
        statusLabel = new Label();
        applyStatusPill(statusLabel);
        turnLabel = new Label();
        applyStatusPill(turnLabel);
        actionsLabel = new Label();
        applyStatusPill(actionsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button newGame = new Button("New Game");
        newGame.setStyle(secondaryButtonStyle());
        newGame.setOnAction(event -> showStartScreen());

        header.getChildren().addAll(title, statusLabel, turnLabel, actionsLabel, spacer, newGame);
        return header;
    }

    private VBox buildCurrentPlayerPanel() {
        currentPlayerPanel = new VBox(14);
        currentPlayerPanel.setPadding(new Insets(18));
        currentPlayerPanel.setStyle(PANEL_STYLE);
        currentPlayerPanel.setPrefWidth(300);
        return currentPlayerPanel;
    }

    private ScrollPane buildCenterTable() {
        opponentsPanel = new VBox(18);
        opponentsPanel.setPadding(new Insets(18));
        opponentsPanel.setStyle("-fx-background-color: rgba(236,227,201,0.82);");

        ScrollPane scrollPane = new ScrollPane(opponentsPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return scrollPane;
    }

    private VBox buildEventPanel() {
        VBox wrapper = new VBox(14);
        wrapper.setPadding(new Insets(18));
        wrapper.setPrefWidth(320);
        wrapper.setStyle(PANEL_STYLE);

        Label title = sectionTitle("Events");
        eventLog = new VBox(8);
        eventLog.setPadding(new Insets(3));
        ScrollPane scrollPane = new ScrollPane(eventLog);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        wrapper.getChildren().addAll(title, scrollPane);
        return wrapper;
    }

    private VBox buildHandPanel() {
        VBox wrapper = new VBox(12);
        wrapper.setPadding(new Insets(12, 24, 24, 24));
        wrapper.setStyle("-fx-background-color: rgba(11,32,29,0.95);"
                + "-fx-border-color: rgba(255,255,255,0.12); -fx-border-width: 1 0 0 0;");

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_LEFT);

        Button draw = actionButton("Draw", this::drawForCurrentPlayer);
        Button bank = actionButton("Bank", this::bankSelectedCard);
        Button property = actionButton("Property", this::playSelectedProperty);
        Button action = actionButton("Action", this::playSelectedSimpleAction);
        Button end = actionButton("End Turn", this::endTurn);
        actions.getChildren().addAll(draw, bank, property, action, end);

        handPane = new FlowPane(10, 10);
        handPane.setMinHeight(150);

        wrapper.getChildren().addAll(actions, handPane);
        return wrapper;
    }

    private Button actionButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setStyle(actionButtonStyle());
        button.setOnAction(event -> runSafely(action));
        return button;
    }

    private void drawForCurrentPlayer() {
        gameController.drawForCurrentPlayer();
        log(game().getCurrentPlayer().getName() + " drew for turn.");
        selectedCard = null;
        refresh();
    }

    private void bankSelectedCard() {
        Card card = requireSelectedCard();
        gameController.playCardToBank(card);
        log(game().getCurrentPlayer().getName() + " banked " + card.getName() + ".");
        selectedCard = null;
        refresh();
    }

    private void playSelectedProperty() {
        Card card = requireSelectedCard();
        if (!isPropertyLike(card)) {
            throw new IllegalArgumentException("Selected card is not a property.");
        }
        PropertyColor color = choosePropertyColor(card);
        gameController.playProperty(card, color);
        log(game().getCurrentPlayer().getName() + " played " + card.getName() + " to " + color + ".");
        selectedCard = null;
        refresh();
    }

    private void playSelectedSimpleAction() {
        Card card = requireSelectedCard();
        if (!(card instanceof ActionCard actionCard)) {
            throw new IllegalArgumentException("Selected card is not an action card.");
        }
        if (actionCard.getActionType() != ActionType.PASS_GO) {
            showInfo("This action needs a target or extra choices. It will be wired in the next GUI pass.");
            return;
        }
        gameController.playActionCard(actionCard);
        log(game().getCurrentPlayer().getName() + " played " + card.getName() + ".");
        selectedCard = null;
        refresh();
    }

    private void endTurn() {
        gameController.endTurn();
        selectedCard = null;
        log("Turn passed to " + game().getCurrentPlayer().getName() + ".");
        refresh();
    }

    private Card requireSelectedCard() {
        if (selectedCard == null) {
            throw new IllegalArgumentException("Select a hand card first.");
        }
        return selectedCard;
    }

    private PropertyColor choosePropertyColor(Card card) {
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

    private boolean isPropertyLike(Card card) {
        return card.getType() == CardType.PROPERTY || card.getType() == CardType.WILD_PROPERTY;
    }

    private void refresh() {
        Game game = game();
        if (game == null) {
            return;
        }
        statusLabel.setText(game.getGameState().name());
        turnLabel.setText(game.getTurnState().name());
        actionsLabel.setText("Actions " + game.getActionsPlayedThisTurn() + "/3");
        renderCurrentPlayer(game.getCurrentPlayer());
        renderOpponents(game);
        renderHand(game.getCurrentPlayer());
        if (game.getGameState() == GameState.FINISHED && game.getWinner() != null) {
            log(game.getWinner().getName() + " won the game.");
        }
    }

    private void renderCurrentPlayer(Player player) {
        currentPlayerPanel.getChildren().setAll(
                sectionTitle("Current Player"),
                playerHeader(player),
                metric("Hand", String.valueOf(player.getHandSize())),
                metric("Bank", totalValue(player.getBank()) + "M"),
                sectionTitle("Bank"),
                cardFlow(player.getBank(), false),
                sectionTitle("Properties"),
                propertyGrid(player));
    }

    private void renderOpponents(Game game) {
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
                    + "-fx-border-color: rgba(20,54,48,0.12);");
            panel.getChildren().addAll(
                    playerHeader(player),
                    metric("Hand", String.valueOf(player.getHandSize())),
                    metric("Bank", totalValue(player.getBank()) + "M"),
                    propertyGrid(player));
            opponentsPanel.getChildren().add(panel);
        }
    }

    private void renderHand(Player player) {
        handPane.getChildren().clear();
        for (Card card : player.getHand()) {
            StackPane view = cardView(card);
            view.setStyle(view.getStyle() + "-fx-cursor: hand;");
            if (card == selectedCard) {
                view.setStyle(view.getStyle()
                        + "-fx-border-color: #f4d35e;"
                        + "-fx-effect: dropshadow(gaussian, rgba(244,211,94,0.72), 18, 0.35, 0, 0);");
            }
            view.setOnMouseClicked(event -> {
                selectedCard = card;
                renderHand(player);
            });
            handPane.getChildren().add(view);
        }
    }

    private VBox propertyGrid(Player player) {
        VBox grid = new VBox(8);
        Map<PropertyColor, List<Card>> properties = new EnumMap<>(player.getBoardState().getAllProperties());
        for (PropertyColor color : PropertyColor.values()) {
            List<Card> cards = properties.getOrDefault(color, List.of());
            if (cards.isEmpty()) {
                continue;
            }
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            Label colorChip = new Label(color.name().replace('_', ' '));
            colorChip.setMinWidth(104);
            colorChip.setStyle("-fx-padding: 7 9; -fx-background-radius: 7;"
                    + "-fx-text-fill: white; -fx-font-size: 10; -fx-font-weight: 900;"
                    + "-fx-background-color: " + colorFor(color) + ";");
            FlowPane cardsPane = cardFlow(cards, false);
            row.getChildren().addAll(colorChip, cardsPane);
            grid.getChildren().add(row);
        }
        if (grid.getChildren().isEmpty()) {
            Label empty = new Label("No properties");
            applyEmptyLabel(empty);
            grid.getChildren().add(empty);
        }
        return grid;
    }

    private FlowPane cardFlow(List<Card> cards, boolean selectable) {
        FlowPane flow = new FlowPane(8, 8);
        for (Card card : cards) {
            StackPane view = cardView(card, true);
            if (selectable) {
                view.setOnMouseClicked(event -> selectedCard = card);
            }
            flow.getChildren().add(view);
        }
        if (cards.isEmpty()) {
            Label empty = new Label("Empty");
            applyEmptyLabel(empty);
            flow.getChildren().add(empty);
        }
        return flow;
    }

    private StackPane cardView(Card card) {
        return cardView(card, false);
    }

    private StackPane cardView(Card card, boolean mini) {
        VBox body = new VBox(6);
        body.setAlignment(Pos.TOP_LEFT);
        body.setPadding(new Insets(10));

        Label type = new Label(card.getType().name().replace('_', ' '));
        type.setStyle("-fx-font-size: 10; -fx-font-weight: 900; -fx-text-fill: rgba(20,38,35,0.62);");
        Label name = new Label(card.getName());
        name.setStyle("-fx-font-size: " + (mini ? 11 : 14)
                + "; -fx-font-weight: 900; -fx-text-fill: #142c27;");
        name.setWrapText(true);
        Label value = new Label(card.getMonetaryValue() + "M");
        value.setStyle("-fx-font-size: " + (mini ? 14 : 18)
                + "; -fx-font-weight: 900; -fx-text-fill: #d71f32;");

        body.getChildren().addAll(type, name, value);
        StackPane wrapper = new StackPane(body);
        wrapper.setStyle(CARD_BASE_STYLE + (mini ? MINI_CARD_SIZE : "") + cardBackground(card));
        return wrapper;
    }

    private HBox playerHeader(Player player) {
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

    private HBox metric(String label, String value) {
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

    private Label sectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 13; -fx-font-weight: 900; -fx-text-fill: #24443d;");
        return label;
    }

    private void applyStatusPill(Label label) {
        label.setStyle("-fx-padding: 7 12; -fx-background-color: rgba(255,255,255,0.12);"
                + "-fx-background-radius: 999; -fx-text-fill: #f3ead0;"
                + "-fx-font-size: 12; -fx-font-weight: 700;");
    }

    private void applyEmptyLabel(Label label) {
        label.setStyle("-fx-text-fill: rgba(36,68,61,0.55); -fx-font-style: italic;");
    }

    private String primaryButtonStyle() {
        return "-fx-cursor: hand; -fx-background-radius: 7; -fx-border-radius: 7;"
                + "-fx-font-weight: 900; -fx-background-color: #d71f32; -fx-text-fill: white;";
    }

    private String secondaryButtonStyle() {
        return "-fx-cursor: hand; -fx-background-radius: 7; -fx-border-radius: 7;"
                + "-fx-font-weight: 900; -fx-background-color: rgba(255,255,255,0.12);"
                + "-fx-text-fill: white; -fx-border-color: rgba(255,255,255,0.18);";
    }

    private String actionButtonStyle() {
        return "-fx-cursor: hand; -fx-background-radius: 7; -fx-border-radius: 7;"
                + "-fx-font-weight: 900; -fx-min-width: 104; -fx-min-height: 38;"
                + "-fx-background-color: #f3d46b; -fx-text-fill: #18362f;";
    }

    private String cardBackground(Card card) {
        return switch (card.getType()) {
            case MONEY -> "-fx-background-color: linear-gradient(to bottom, #e8f5cf, #b4d36f);";
            case PROPERTY -> "-fx-background-color: linear-gradient(to bottom, #f7fbff, #b8d4ea);";
            case WILD_PROPERTY -> "-fx-background-color: linear-gradient(to bottom right, #f9e27d, #72c0a2 48%, #5b7dd8);";
            case ACTION -> "-fx-background-color: linear-gradient(to bottom, #ffe4e7, #f4a0aa);";
            case RULE -> "-fx-background-color: linear-gradient(to bottom, #eeeeee, #cccccc);";
        };
    }

    private String colorFor(PropertyColor color) {
        return switch (color) {
            case BROWN -> "#7a4a27";
            case LIGHT_BLUE -> "#6bbce8";
            case PINK -> "#d94c94";
            case ORANGE -> "#e97722";
            case RED -> "#c92e2f";
            case YELLOW -> "#d3a91b";
            case GREEN -> "#237a50";
            case DARK_BLUE -> "#1d3f90";
            case RAILROAD -> "#3c4246";
            case UTILITY -> "#698979";
        };
    }


    private int totalValue(List<Card> cards) {
        return cards.stream().mapToInt(Card::getMonetaryValue).sum();
    }

    private void runSafely(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
            refresh();
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Move blocked");
        alert.setHeaderText("That move is not available");
        alert.setContentText(message == null ? "Unknown error" : message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Action");
        alert.setHeaderText("More choices needed");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void log(String message) {
        if (eventLog == null) {
            return;
        }
        Label item = new Label(message);
        item.setWrapText(true);
        item.setStyle("-fx-padding: 9 10; -fx-background-color: rgba(20,54,48,0.08);"
                + "-fx-background-radius: 7; -fx-text-fill: #24443d; -fx-font-size: 12;");
        eventLog.getChildren().addFirst(item);
        while (eventLog.getChildren().size() > 18) {
            eventLog.getChildren().removeLast();
        }
    }

    private Game game() {
        return gameController.getGame();
    }
}