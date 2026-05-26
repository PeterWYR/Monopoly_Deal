package com.monopolydeal.ui.gui;

import com.monopolydeal.controller.GameController;
import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.state.TurnState;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.service.RentCalculator;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class MonopolyDealFxApplication extends Application {
    private static final int DEBT_COLLECTOR_AMOUNT = 5;
    private static final int BIRTHDAY_AMOUNT = 2;

    private static GameController configuredController;

    private GameController gameController;
    private final RentCalculator rentCalculator = new RentCalculator();
    private BorderPane root;
    private VBox eventLog;
    private FlowPane handPane;
    private VBox currentPlayerPanel;
    private VBox opponentsPanel;
    private Label statusLabel;
    private Label turnLabel;
    private Label actionsLabel;
    private Label handHintLabel;
    private Button drawButton;
    private Button bankButton;
    private Button propertyButton;
    private Button actionButton;
    private Button discardButton;
    private Button endTurnButton;
    private Card selectedCard;
    private boolean winnerAnnounced;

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

        Scene scene = new Scene(root, 1280, 820);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("com/monopolydeal/ui/gui/style.css")).toExternalForm());

        stage.setTitle("Monopoly Deal");
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.setScene(scene);
        showStartScreen();
        stage.show();
    }

    private void showStartScreen() {
        VBox hero = new VBox(24);
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setPadding(new Insets(72));
        hero.getStyleClass().add("start-screen");

        Label badge = new Label("JavaFX Monopoly Deal");
        badge.getStyleClass().add("start-badge");
        Label title = new Label("Monopoly Deal");
        title.getStyleClass().add("start-title");
        Label subtitle = new Label("A polished desktop table for the full core game: properties, rent, deals, payments, reactions, and turn flow.");
        subtitle.setMaxWidth(620);
        subtitle.getStyleClass().add("start-subtitle");

        TextField playerOne = playerField("Alice");
        TextField playerTwo = playerField("Bob");
        TextField playerThree = playerField("");

        HBox form = new HBox(12, playerOne, playerTwo, playerThree);
        form.setAlignment(Pos.CENTER_LEFT);

        HBox highlights = new HBox(12,
                startFeature("3 sets", "Win condition"),
                startFeature("3 actions", "Per turn"),
                startFeature("2-3 players", "Quick setup"));
        highlights.setAlignment(Pos.CENTER_LEFT);

        Button start = new Button("Start Game");
        start.getStyleClass().addAll("primary-button");
        start.setStyle("-fx-min-height: 48; -fx-padding: 0 24; -fx-font-size: 15;");
        start.setOnAction(event -> {
            List<String> names = new ArrayList<>();
            addName(names, playerOne);
            addName(names, playerTwo);
            addName(names, playerThree);
            if (names.size() < 2) {
                GuiDialogs.showError("Game requires at least two players.");
                return;
            }
            gameController.startGame(names);
            winnerAnnounced = false;
            log("Game started with " + names.size() + " players.");
            showGameTable();
        });

        Label setupLabel = new Label("Players");
        setupLabel.setStyle("-fx-font-size: 13; -fx-font-weight: 900; -fx-text-fill: rgba(255,255,255,0.72);");

        VBox panel = new VBox(18, badge, title, subtitle, highlights, setupLabel, form, start);
        panel.setMaxWidth(760);
        hero.getChildren().add(panel);
        root.setCenter(hero);
        root.setTop(null);
        root.setLeft(null);
        root.setRight(null);
        root.setBottom(null);
    }

    private VBox startFeature(String value, String label) {
        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("feature-value");
        Label labelText = new Label(label);
        labelText.getStyleClass().add("feature-label");
        VBox box = new VBox(3, valueLabel, labelText);
        box.getStyleClass().add("feature-box");
        box.setMinWidth(128);
        return box;
    }

    private TextField playerField(String text) {
        TextField field = new TextField(text);
        field.setPromptText("Player name");
        field.setPrefWidth(190);
        field.setMinHeight(44);
        field.getStyleClass().add("player-field");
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
        header.getStyleClass().add("header");

        Label title = new Label("Monopoly Deal");
        title.getStyleClass().add("header-title");
        statusLabel = new Label();
        GuiStyles.applyStatusPill(statusLabel);
        turnLabel = new Label();
        GuiStyles.applyStatusPill(turnLabel);
        actionsLabel = new Label();
        GuiStyles.applyStatusPill(actionsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button newGame = new Button("New Game");
        newGame.getStyleClass().add("secondary-button");
        newGame.setOnAction(event -> showStartScreen());

        header.getChildren().addAll(title, statusLabel, turnLabel, actionsLabel, spacer, newGame);
        return header;
    }

    private VBox buildCurrentPlayerPanel() {
        currentPlayerPanel = new VBox(14);
        currentPlayerPanel.getStyleClass().add("current-player-panel");
        currentPlayerPanel.setPrefWidth(300);
        return currentPlayerPanel;
    }

    private ScrollPane buildCenterTable() {
        opponentsPanel = new VBox(18);
        opponentsPanel.getStyleClass().add("opponents-panel");

        ScrollPane scrollPane = new ScrollPane(opponentsPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return scrollPane;
    }

    private VBox buildEventPanel() {
        VBox wrapper = new VBox(14);
        wrapper.getStyleClass().add("event-panel");
        wrapper.setPrefWidth(320);

        Label title = GameTableRenderer.sectionTitle("Events");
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
        wrapper.getStyleClass().add("hand-panel");

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_LEFT);

        handHintLabel = new Label();
        handHintLabel.setWrapText(true);
        handHintLabel.getStyleClass().add("hand-hint");

        drawButton = actionButton("Draw", this::drawForCurrentPlayer);
        bankButton = actionButton("Bank", this::bankSelectedCard);
        propertyButton = actionButton("Property", this::playSelectedProperty);
        actionButton = actionButton("Action", this::playSelectedSimpleAction);
        discardButton = actionButton("Discard", this::discardSelectedCard);
        endTurnButton = actionButton("End Turn", this::endTurn);
        actions.getChildren().addAll(drawButton, bankButton, propertyButton, actionButton, discardButton, endTurnButton);

        handPane = new FlowPane(15, 15);
        handPane.setPadding(new Insets(10, 0, 0, 0));
        handPane.setMinHeight(180);

        wrapper.getChildren().addAll(handHintLabel, actions, handPane);
        return wrapper;
    }

    private Button actionButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("action-button");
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
        if (!GuiMoveAvailability.isPropertyLike(card)) {
            throw new IllegalArgumentException("Selected card is not a property.");
        }
        PropertyColor color = GuiDialogs.choosePropertyColor(card);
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
        selectedCard = null;
        refresh();
    }

    private void discardSelectedCard() {
        Card card = requireSelectedCard();
        gameController.discardCard(card);
        log(game().getCurrentPlayer().getName() + " discarded " + card.getName() + ".");
        selectedCard = null;
        refresh();
    }

    private void playPassGo(ActionCard actionCard) {
        gameController.playActionCard(actionCard);
        log(game().getCurrentPlayer().getName() + " played " + actionCard.getName() + ".");
    }

    private void playHouse(ActionCard actionCard) {
        PropertyColor color = chooseOwnedColor("Build House", game().getCurrentPlayer(), false);
        gameController.playHouse(actionCard, color);
        log(game().getCurrentPlayer().getName() + " built a house on " + GuiDialogs.readableColor(color) + ".");
    }

    private void playHotel(ActionCard actionCard) {
        PropertyColor color = chooseOwnedColor("Build Hotel", game().getCurrentPlayer(), false);
        gameController.playHotel(actionCard, color);
        log(game().getCurrentPlayer().getName() + " built a hotel on " + GuiDialogs.readableColor(color) + ".");
    }

    private void playDebtCollector(ActionCard actionCard) {
        Player target = chooseOpponent("Debt Collector");
        if (tryCancelWithJustSayNo(actionCard, target)) {
            return;
        }
        List<Card> payments = choosePaymentCards(target,
                "Collect debt from " + target.getName(), DEBT_COLLECTOR_AMOUNT);
        gameController.playDebtCollector(actionCard, target, payments);
        log(game().getCurrentPlayer().getName() + " collected debt from " + target.getName() + ".");
    }

    private void playBirthday(ActionCard actionCard) {
        for (Player player : opponents()) {
            if (tryCancelWithJustSayNo(actionCard, player)) {
                return;
            }
        }
        Map<Player, List<Card>> payments = new java.util.LinkedHashMap<>();
        for (Player player : opponents()) {
            payments.put(player, choosePaymentCards(player,
                    "Birthday payment from " + player.getName(), BIRTHDAY_AMOUNT));
        }
        gameController.playBirthday(actionCard, payments);
        log(game().getCurrentPlayer().getName() + " charged every player for birthday.");
    }

    private void playRent(ActionCard rentCard) {
        Player target = chooseOpponent("Rent");
        if (tryCancelWithJustSayNo(rentCard, target)) {
            return;
        }
        PropertyColor color = chooseRentColor(rentCard);
        int rentAmount = rentCalculator.calculateRent(game().getCurrentPlayer(), color);
        List<Card> payments = choosePaymentCards(target,
                "Rent payment from " + target.getName() + " on " + GuiDialogs.readableColor(color), rentAmount);
        gameController.playRent(rentCard, color, target, payments);
        log(game().getCurrentPlayer().getName() + " charged " + target.getName()
                + " rent on " + GuiDialogs.readableColor(color) + ".");
    }

    private void playDoubleRent(ActionCard doubleRentCard) {
        ActionCard rentCard = chooseRentCard();
        Player target = chooseOpponent("Double Rent");
        if (tryCancelDoubleRentWithJustSayNo(rentCard, doubleRentCard, target)) {
            return;
        }
        PropertyColor color = chooseRentColor(rentCard);
        int rentAmount = rentCalculator.calculateRent(game().getCurrentPlayer(), color) * 2;
        List<Card> payments = choosePaymentCards(target,
                "Double rent payment from " + target.getName() + " on " + GuiDialogs.readableColor(color), rentAmount);
        gameController.playDoubleRent(rentCard, doubleRentCard, color, target, payments);
        log(game().getCurrentPlayer().getName() + " doubled rent against " + target.getName() + ".");
    }

    private void playSlyDeal(ActionCard actionCard) {
        Player target = chooseOpponent("Sly Deal");
        if (tryCancelWithJustSayNo(actionCard, target)) {
            return;
        }
        Card stolenProperty = GuiDialogs.chooseCard("Steal Property", targetProperties(target));
        PropertyColor destination = GuiDialogs.chooseDestinationColor(stolenProperty);
        gameController.playSlyDeal(actionCard, target, stolenProperty, destination);
        log(game().getCurrentPlayer().getName() + " stole " + stolenProperty.getName()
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
        log(game().getCurrentPlayer().getName() + " swapped properties with " + target.getName() + ".");
    }

    private void playDealBreaker(ActionCard actionCard) {
        Player target = chooseOpponent("Deal Breaker");
        if (tryCancelWithJustSayNo(actionCard, target)) {
            return;
        }
        PropertyColor color = chooseOwnedColor("Take Complete Set", target, true);
        gameController.playDealBreaker(actionCard, target, color);
        log(game().getCurrentPlayer().getName() + " took " + target.getName()
                + "'s " + GuiDialogs.readableColor(color) + " set.");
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

    private List<Card> choosePaymentCards(Player payer, String title, int amountDue) {
        return GuiDialogs.choosePaymentCards(payer, title, amountDue);
    }

    private boolean tryCancelWithJustSayNo(ActionCard actionCard, Player responder) {
        Optional<ActionCard> justSayNoCard = GuiDialogs.chooseJustSayNoCard(responder, actionCard.getName());
        if (justSayNoCard.isEmpty()) {
            return false;
        }
        gameController.playJustSayNo(actionCard, responder, justSayNoCard.get());
        log(responder.getName() + " cancelled " + actionCard.getName() + " with Just Say No.");
        return true;
    }

    private boolean tryCancelDoubleRentWithJustSayNo(ActionCard rentCard, ActionCard doubleRentCard, Player responder) {
        Optional<ActionCard> justSayNoCard = GuiDialogs.chooseJustSayNoCard(responder, doubleRentCard.getName());
        if (justSayNoCard.isEmpty()) {
            return false;
        }
        gameController.playDoubleRentWithJustSayNo(rentCard, doubleRentCard, responder, justSayNoCard.get());
        log(responder.getName() + " cancelled double rent with Just Say No.");
        return true;
    }

    private List<Player> opponents() {
        Player current = game().getCurrentPlayer();
        return game().getPlayers().stream()
                .filter(player -> player != current)
                .toList();
    }

    private List<Card> targetProperties(Player player) {
        return player.getBoardState().getAllProperties().values().stream()
                .flatMap(List::stream)
                .toList();
    }

    private void refresh() {
        Game game = game();
        if (game == null) {
            return;
        }
        statusLabel.setText(game.getGameState().name());
        turnLabel.setText(game.getTurnState().name());
        actionsLabel.setText("Actions " + game.getActionsPlayedThisTurn() + "/3");
        handHintLabel.setText(handHint(game));
        GameTableRenderer.renderCurrentPlayer(currentPlayerPanel, game.getCurrentPlayer());
        GameTableRenderer.renderOpponents(opponentsPanel, game);
        renderHand(game);
        updateControlAvailability(game);
        if (game.getGameState() == GameState.FINISHED && game.getWinner() != null && !winnerAnnounced) {
            winnerAnnounced = true;
            log(game.getWinner().getName() + " won the game.");
            GuiDialogs.showWinner(game.getWinner().getName());
        }
    }

    private void renderHand(Game game) {
        GameTableRenderer.renderHand(handPane, game.getCurrentPlayer(), selectedCard, card -> {
            selectedCard = card;
            renderHand(game());
            updateControlAvailability(game());
        });
    }

    private String handHint(Game game) {
        if (game.getGameState() == GameState.FINISHED) {
            return "Game over. Start a new game to play again.";
        }
        if (game.getTurnState() == TurnState.DRAW) {
            return game.getCurrentPlayer().getName() + " must draw before playing cards.";
        }
        if (game.getTurnState() == TurnState.DISCARD) {
            return "Discard down to 7 cards, then end the turn.";
        }
        return "Select a hand card, then choose Bank, Property, Action, or End Turn.";
    }

    private void updateControlAvailability(Game game) {
        GuiMoveAvailability.Controls controls = GuiMoveAvailability.controlsFor(game, selectedCard);
        setButtonEnabled(drawButton, controls.draw());
        setButtonEnabled(bankButton, controls.bank());
        setButtonEnabled(propertyButton, controls.property());
        setButtonEnabled(actionButton, controls.action());
        setButtonEnabled(discardButton, controls.discard());
        setButtonEnabled(endTurnButton, controls.endTurn());
        updateSuggestedAction(controls);
    }


    private void setButtonEnabled(Button button, boolean enabled) {
        if (button != null) {
            button.setDisable(!enabled);
        }
    }
    private void updateSuggestedAction(GuiMoveAvailability.Controls controls) {
        clearSuggestedAction(drawButton, bankButton, propertyButton, actionButton, discardButton, endTurnButton);
        if (controls.draw()) {
            markSuggestedAction(drawButton);
        } else if (controls.discard()) {
            markSuggestedAction(discardButton);
        } else if (controls.action()) {
            markSuggestedAction(actionButton);
        } else if (controls.property()) {
            markSuggestedAction(propertyButton);
        } else if (controls.bank()) {
            markSuggestedAction(bankButton);
        } else if (controls.endTurn()) {
            markSuggestedAction(endTurnButton);
        }
    }

    private void clearSuggestedAction(Button... buttons) {
        for (Button button : buttons) {
            if (button != null) {
                button.getStyleClass().remove("suggested-action");
            }
        }
    }

    private void markSuggestedAction(Button button) {
        if (button != null && !button.getStyleClass().contains("suggested-action")) {
            button.getStyleClass().add("suggested-action");
        }
    }


    private void runSafely(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            GuiDialogs.showError(exception.getMessage());
            refresh();
        }
    }

    private void log(String message) {
        if (eventLog == null) {
            return;
        }
        Label item = new Label(message);
        item.setWrapText(true);
        item.getStyleClass().add("event-item");
        eventLog.getChildren().addFirst(item);
        while (eventLog.getChildren().size() > 18) {
            eventLog.getChildren().removeLast();
        }
    }

    private Game game() {
        return gameController.getGame();
    }
}