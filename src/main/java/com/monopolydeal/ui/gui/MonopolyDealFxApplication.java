package com.monopolydeal.ui.gui;

import com.monopolydeal.controller.GameController;
import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.state.TurnState;
import com.monopolydeal.network.client.NetworkGameController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Ellipse;
import javafx.stage.Stage;

import java.util.Objects;

public class MonopolyDealFxApplication extends Application {
    private static GameController configuredController;

    private GameController gameController;
    private GameController localController;
    private GuiActionHandler actionHandler;
    private BorderPane root;
    private VBox eventLog;
    private FlowPane handPane;
    private VBox currentPlayerPanel;
    private FlowPane opponentsPanel;
    private Label statusLabel;
    private Label turnLabel;
    private Label actionsLabel;
    private Label handHintLabel;
    private StackPane victoryBroadcast;
    private Label victoryTitle;
    private Label victorySubtitle;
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
        localController = configuredController;
        actionHandler = new GuiActionHandler(
                gameController,
                () -> selectedCard,
                card -> selectedCard = card,
                this::refresh,
                this::log);
        root = new BorderPane();

        GuiStyles.applyRoot(root);
        Scene scene = new Scene(root, 1280, 820);

        stage.setTitle("Monopoly Deal");
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.setScene(scene);
        showStartScreen();
        stage.show();
    }

    private void showStartScreen() {
        root.setCenter(GuiStartScreen.create(
                names -> {
                    if (gameController instanceof NetworkGameController) {
                        gameController = localController;
                        actionHandler.setGameController(localController);
                    }
                    gameController.startGame(names);
                    selectedCard = null;
                    winnerAnnounced = false;
                    log("Game started with " + names.size() + " players.");
                    showGameTable();
                },
                (server, name) -> networkJoin(server, name)));
        root.setTop(null);
        root.setLeft(null);
        root.setRight(null);
        root.setBottom(null);
    }

    private void networkJoin(String server, String name) {
        String host;
        int port;
        String roomId = null;

        String addressPart = server;
        if (server.contains("/")) {
            String[] split = server.split("/", 2);
            addressPart = split[0].trim();
            roomId = split[1].trim();
            if (roomId.isEmpty()) roomId = null;
        }

        String[] parts = addressPart.split(":");
        if (parts.length != 2) {
            GuiDialogs.showError("Invalid server address. Use format: host:port[/room]");
            return;
        }
        host = parts[0].trim();
        try {
            port = Integer.parseInt(parts[1].trim());
        } catch (NumberFormatException e) {
            GuiDialogs.showError("Invalid port number.");
            return;
        }
        if (host.isEmpty() || name.isBlank()) {
            GuiDialogs.showError("Please enter valid server address and name.");
            return;
        }

        NetworkGameController netController = new NetworkGameController();
        this.gameController = netController;
        this.actionHandler.setGameController(netController);

        netController.setErrorHandler(msg -> Platform.runLater(() -> GuiDialogs.showError(msg)));
        netController.getClientState().addChangeListener(() -> {
            if (netController.getClientState().isInGame()) {
                Platform.runLater(() -> {
                    selectedCard = null;
                    winnerAnnounced = false;
                    showGameTable();
                });
            } else if (netController.getClientState().getLobbyState() != null) {
                Platform.runLater(() -> updateLobbyScreen(netController));
            }
        });

        netController.connect(host, port, roomId).thenRun(() -> {
            netController.joinGame(name);
            log("Connected to " + server + " as " + name);
            Platform.runLater(() -> showLobbyScreen(netController, name));
        }).exceptionally(ex -> {
            Platform.runLater(() -> GuiDialogs.showError("Connection failed: " + ex.getMessage()));
            return null;
        });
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
        GuiStyles.applyHeader(header);

        Label title = new Label("Monopoly Deal");
        GuiStyles.applyHeaderTitle(title);
        statusLabel = new Label();
        GuiStyles.applyStatusPill(statusLabel);
        turnLabel = new Label();
        GuiStyles.applyStatusPill(turnLabel);
        actionsLabel = new Label();
        GuiStyles.applyStatusPill(actionsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button newGame = new Button("New Game");
        GuiStyles.applySecondaryButton(newGame);
        newGame.setOnAction(event -> showStartScreen());

        header.getChildren().addAll(title, statusLabel, turnLabel, actionsLabel, spacer, newGame);
        return header;
    }

    private ScrollPane buildCurrentPlayerPanel() {
        currentPlayerPanel = new VBox(14);
        GuiStyles.applyCurrentPlayerPanel(currentPlayerPanel);
        currentPlayerPanel.setMinWidth(300);
        currentPlayerPanel.setPrefWidth(300);
        currentPlayerPanel.setMaxWidth(300);

        ScrollPane scrollPane = new ScrollPane(currentPlayerPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefWidth(306);
        scrollPane.setMinWidth(306);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        GuiStyles.applyCurrentPlayerScrollPane(scrollPane);
        return scrollPane;
    }

    private StackPane buildCenterTable() {
        opponentsPanel = new FlowPane(14, 14);
        GuiStyles.applyOpponentsPanel(opponentsPanel);

        ScrollPane scrollPane = new ScrollPane(opponentsPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setMaxHeight(250);
        GuiStyles.applyTableScrollPane(scrollPane);
        StackPane.setAlignment(scrollPane, Pos.TOP_CENTER);

        StackPane table = new StackPane();
        GuiStyles.applyTableBackdrop(table);
        table.getChildren().addAll(buildFeltTableLayer(), buildTableMarkers(), scrollPane, buildVictoryBroadcast());
        return table;
    }

    private StackPane buildVictoryBroadcast() {
        victoryTitle = new Label();
        victorySubtitle = new Label("Completed three full property sets");
        GuiStyles.applyVictoryTitle(victoryTitle);
        GuiStyles.applyVictorySubtitle(victorySubtitle);

        VBox content = new VBox(5, victoryTitle, victorySubtitle);
        content.setAlignment(Pos.CENTER);

        victoryBroadcast = new StackPane(content);
        victoryBroadcast.setMouseTransparent(true);
        victoryBroadcast.setVisible(false);
        victoryBroadcast.setManaged(false);
        GuiStyles.applyVictoryBroadcast(victoryBroadcast);
        StackPane.setAlignment(victoryBroadcast, Pos.CENTER);
        return victoryBroadcast;
    }

    private Pane buildFeltTableLayer() {
        Pane layer = new Pane();
        layer.setMouseTransparent(true);

        Ellipse rail = new Ellipse();
        rail.centerXProperty().bind(layer.widthProperty().divide(2));
        rail.centerYProperty().bind(layer.heightProperty().divide(2));
        rail.radiusXProperty().bind(layer.widthProperty().multiply(0.47));
        rail.radiusYProperty().bind(layer.heightProperty().multiply(0.40));
        GuiStyles.applyTableRail(rail);

        Ellipse felt = new Ellipse();
        felt.centerXProperty().bind(layer.widthProperty().divide(2));
        felt.centerYProperty().bind(layer.heightProperty().divide(2));
        felt.radiusXProperty().bind(layer.widthProperty().multiply(0.40));
        felt.radiusYProperty().bind(layer.heightProperty().multiply(0.33));
        GuiStyles.applyTableFelt(felt);

        Ellipse highlight = new Ellipse();
        highlight.centerXProperty().bind(layer.widthProperty().multiply(0.42));
        highlight.centerYProperty().bind(layer.heightProperty().multiply(0.38));
        highlight.radiusXProperty().bind(layer.widthProperty().multiply(0.22));
        highlight.radiusYProperty().bind(layer.heightProperty().multiply(0.12));
        highlight.setEffect(new GaussianBlur(28));
        GuiStyles.applyTableHighlight(highlight);

        layer.getChildren().addAll(rail, felt, highlight);
        return layer;
    }

    private HBox buildTableMarkers() {
        HBox markers = new HBox(22,
                tableMarker("DECK", "Draw pile"),
                tableMarker("DISCARD", "Played cards"));
        markers.setAlignment(Pos.CENTER);
        markers.setMouseTransparent(true);
        GuiStyles.applyTableMarkers(markers);
        return markers;
    }

    private VBox tableMarker(String title, String subtitle) {
        Label titleLabel = new Label(title);
        GuiStyles.applyTableMarkerTitle(titleLabel);
        Label subtitleLabel = new Label(subtitle);
        GuiStyles.applyTableMarkerSubtitle(subtitleLabel);
        VBox marker = new VBox(4, titleLabel, subtitleLabel);
        marker.setAlignment(Pos.CENTER);
        GuiStyles.applyTableMarker(marker);
        return marker;
    }

    private VBox buildEventPanel() {
        VBox wrapper = new VBox(14);
        GuiStyles.applyEventPanel(wrapper);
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
        GuiStyles.applyHandPanel(wrapper);

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_LEFT);

        handHintLabel = new Label();
        handHintLabel.setWrapText(true);
        GuiStyles.applyHandHint(handHintLabel);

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

        ScrollPane handScrollPane = new ScrollPane(handPane);
        handScrollPane.setFitToWidth(true);
        handScrollPane.setPrefViewportHeight(190);
        handScrollPane.setMaxHeight(220);
        handScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        handScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        GuiStyles.applyHandScrollPane(handScrollPane);

        wrapper.getChildren().addAll(handHintLabel, actions, handScrollPane);
        return wrapper;
    }

    private Button actionButton(String text, Runnable action) {
        Button button = new Button(text);
        GuiStyles.applyActionButton(button);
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

        Player displayPlayer = displayPlayer(game);
        GameTableRenderer.renderCurrentPlayer(currentPlayerPanel, displayPlayer);
        GameTableRenderer.renderOpponents(opponentsPanel, game);
        renderHand(displayPlayer);
        updateControlAvailability(game);
        updateVictoryBroadcast(game);
        if (game.getGameState() == GameState.FINISHED && game.getWinner() != null && !winnerAnnounced) {
            winnerAnnounced = true;
            log(game.getWinner().getName() + " won the game.");
            GuiDialogs.showWinner(game.getWinner().getName());
        }
    }

    private void updateVictoryBroadcast(Game game) {
        if (victoryBroadcast == null) {
            return;
        }
        boolean hasWinner = game.getGameState() == GameState.FINISHED && game.getWinner() != null;
        victoryBroadcast.setVisible(hasWinner);
        victoryBroadcast.setManaged(hasWinner);
        if (hasWinner) {
            victoryTitle.setText(game.getWinner().getName() + " wins!");
        }
    }

    private Player displayPlayer(Game game) {
        if (gameController instanceof NetworkGameController net) {
            String myName = net.getClientState().getMyPlayerName();
            if (myName != null) {
                return game.getPlayers().stream()
                        .filter(p -> p.getName().equals(myName))
                        .findFirst()
                        .orElse(game.getCurrentPlayer());
            }
        }
        return game.getCurrentPlayer();
    }

    private boolean isMyTurn() {
        if (gameController instanceof NetworkGameController net) {
            String myName = net.getClientState().getMyPlayerName();
            Game game = game();
            return myName != null && game != null && myName.equals(game.getCurrentPlayer().getName());
        }
        return true;
    }

    private void renderHand(Player player) {
        GameTableRenderer.renderHand(handPane, player, selectedCard, card -> {
            selectedCard = card;
            renderHand(displayPlayer(game()));
            updateControlAvailability(game());
        });
    }

    private String handHint(Game game) {
        if (game.getGameState() == GameState.FINISHED) {
            return "Game over. Start a new game to play again.";
        }
        if (!isMyTurn()) {
            return "Waiting for " + game.getCurrentPlayer().getName() + " to finish their turn...";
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
        GuiMoveAvailability.Controls controls;
        if (!isMyTurn()) {
            controls = new GuiMoveAvailability.Controls(false, false, false, false, false, false);
        } else {
            controls = GuiMoveAvailability.controlsFor(game, selectedCard);
        }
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
                GuiStyles.setSuggestedAction(button, false);
            }
        }
    }

    private void markSuggestedAction(Button button) {
        if (button != null) {
            GuiStyles.setSuggestedAction(button, true);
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
        GuiStyles.applyEventItem(item);
        eventLog.getChildren().addFirst(item);
        while (eventLog.getChildren().size() > 18) {
            eventLog.getChildren().removeLast();
        }
    }

    private Game game() {
        return gameController.getGame();
    }

    private void showLobbyScreen(NetworkGameController netController, String myName) {
        VBox panel = buildLobbyPanel(netController, myName);
        root.setCenter(panel);
        root.setTop(null);
        root.setLeft(null);
        root.setRight(null);
        root.setBottom(null);
    }

    private void updateLobbyScreen(NetworkGameController netController) {
        if (root.getCenter() instanceof VBox panel) {
            VBox updated = buildLobbyPanel(netController,
                    netController.getClientState().getMyPlayerName());
            root.setCenter(updated);
        }
    }

    private VBox buildLobbyPanel(NetworkGameController netController, String myName) {
        VBox panel = new VBox(18);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPadding(new Insets(72));
        GuiStyles.applyStartScreen(panel);

        Label title = new Label("Lobby");
        GuiStyles.applyStartTitle(title);

        Label status = new Label("Connected as " + (myName != null ? myName : "..."));
        status.setStyle("-fx-font-size: 16; -fx-text-fill: #4ecdc4;");

        VBox playerList = new VBox(8);
        playerList.setPadding(new Insets(12, 0, 12, 0));

        var lobby = netController.getClientState().getLobbyState();
        if (lobby != null) {
            for (String playerName : lobby.players()) {
                Boolean ready = lobby.readyStatus().getOrDefault(playerName, false);
                Label playerLabel = new Label("  " + (ready ? "[Ready] " : "[Waiting] ") + playerName);
                playerLabel.setStyle("-fx-font-size: 15; -fx-text-fill: "
                        + (ready ? "#4ecdc4" : "rgba(255,255,255,0.7)") + ";");
                playerList.getChildren().add(playerLabel);
            }
        } else {
            Label waitLabel = new Label("  Waiting for lobby info...");
            waitLabel.setStyle("-fx-font-size: 14; -fx-text-fill: rgba(255,255,255,0.5);");
            playerList.getChildren().add(waitLabel);
        }

        Button startButton = new Button("Start Game");
        GuiStyles.applyPrimaryButton(startButton);
        startButton.setMinHeight(44);
        startButton.setOnAction(e -> netController.startGame());

        Button disconnectButton = new Button("Disconnect");
        GuiStyles.applySecondaryButton(disconnectButton);
        disconnectButton.setOnAction(e -> {
            netController.disconnect();
            showStartScreen();
        });

        HBox buttons = new HBox(12, startButton, disconnectButton);

        VBox content = new VBox(22, title, status, playerList, buttons);
        content.setMaxWidth(560);
        panel.getChildren().add(content);
        return panel;
    }
}