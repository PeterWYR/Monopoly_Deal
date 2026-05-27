package com.monopolydeal.ui.gui;

import com.monopolydeal.controller.GameController;
import com.monopolydeal.domain.Game;

import com.monopolydeal.domain.card.Card;

import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.state.TurnState;



import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;





import java.util.Objects;


public class MonopolyDealFxApplication extends Application {



    private static GameController configuredController;

    private GameController gameController;

    private GuiActionHandler actionHandler;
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
        actionHandler = new GuiActionHandler(
                gameController,
                () -> selectedCard,
                card -> selectedCard = card,
                this::refresh,
                this::log);
        root = new BorderPane();

        Scene scene = new Scene(root, 1280, 820);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("style.css")).toExternalForm());

        stage.setTitle("Monopoly Deal");
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.setScene(scene);
        showStartScreen();
        stage.show();
    }

    private void showStartScreen() {
        root.setCenter(GuiStartScreen.create(names -> {
            gameController.startGame(names);
            selectedCard = null;
            winnerAnnounced = false;
            log("Game started with " + names.size() + " players.");
            showGameTable();
        }));
        root.setTop(null);
        root.setLeft(null);
        root.setRight(null);
        root.setBottom(null);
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

        drawButton = actionButton("Draw", actionHandler::drawForCurrentPlayer);
        bankButton = actionButton("Bank", actionHandler::bankSelectedCard);
        propertyButton = actionButton("Property", actionHandler::playSelectedProperty);
        actionButton = actionButton("Action", actionHandler::playSelectedSimpleAction);
        discardButton = actionButton("Discard", actionHandler::discardSelectedCard);
        endTurnButton = actionButton("End Turn", actionHandler::endTurn);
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