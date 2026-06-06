package com.monopolydeal.ui.gui;

import com.monopolydeal.controller.GameController;
import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.state.TurnState;
import com.monopolydeal.network.client.NetworkGameController;
import com.monopolydeal.network.server.GameServer;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import java.util.List;
import java.util.Objects;

/**
 * The main JavaFX window and the view layer's hub. It builds the game table (hand, banks, property
 * boards, deck/discard, status bar), refreshes it from the current {@link Game} after every change,
 * and plays the card animations. All player input is delegated to {@link GuiActionHandler}, and the
 * UI talks to the game only through a {@link GameController} — so the same screen drives both a
 * local game and a networked one depending on which controller was injected.
 */
public class MonopolyDealFxApplication extends Application {
    private static GameController configuredController;

    private GameController gameController;
    private GameController localController;
    private GameServer hostedServer;
    private Pane animationOverlay;
    private StackPane boardArea;
    private Region discardPile;
    private Region deckPile;
    private String lastHandOwner;
    private Set<String> lastHandIds = Set.of();
    private GuiActionHandler actionHandler;
    private BorderPane root;
    private VBox eventLog;
    private FlowPane handPane;
    private VBox playerBlocksPanel;
    private Label deckCountLabel;
    private Label discardCountLabel;
    private Label turnPlayerLabel;
    private Label turnPhaseLabel;
    private VBox turnBadge;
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
    private boolean gameTableBuilt;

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
        animationOverlay = new Pane();
        animationOverlay.setMouseTransparent(true);
        StackPane sceneRoot = new StackPane(root, animationOverlay);
        Scene scene = new Scene(sceneRoot, 1280, 820);

        stage.setTitle("Monopoly Deal");
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.setScene(scene);
        showStartScreen();
        stage.show();
    }

    private void showStartScreen() {
        gameTableBuilt = false;
        stopHostedServer();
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
                (server, name) -> networkJoin(server, name),
                (port, name) -> networkHost(port, name)));
        root.setTop(null);
        root.setLeft(null);
        root.setRight(null);
        root.setBottom(null);
    }

    private void networkHost(int port, String name) {
        stopHostedServer();
        GameServer server = new GameServer(port);
        try {
            server.start();
        } catch (Exception e) {
            GuiDialogs.showError("Failed to host on port " + port + ": " + e.getMessage());
            return;
        }
        hostedServer = server;
        log("Hosting room on port " + port + ".");
        networkJoin("localhost:" + port, name);
    }

    private void stopHostedServer() {
        if (hostedServer != null) {
            try {
                hostedServer.stop();
            } catch (Exception ignored) {
                // best-effort shutdown
            }
            hostedServer = null;
        }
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
        netController.setEventLogHandler(msg -> Platform.runLater(() -> log(msg)));
        netController.setReactionHandler(reaction -> {
            Platform.runLater(() -> {
                boolean useJustSayNo = GuiDialogs.showNetworkReactionDialog(
                        reaction.actorName(), reaction.actionType(),
                        reaction.description(), reaction.timeoutSeconds());
                netController.sendReactionResponse(useJustSayNo, null);
            });
        });
        netController.setPaymentRequestHandler(payment -> {
            Platform.runLater(() -> {
                Game game = netController.getGame();
                Player localPlayer = game.getPlayers().stream()
                        .filter(p -> p.getName().equals(netController.getClientState().getMyPlayerName()))
                        .findFirst()
                        .orElse(null);
                if (localPlayer == null) {
                    netController.sendPaymentResponse(List.of());
                    return;
                }
                List<Card> selected = GuiDialogs.showNetworkPaymentDialog(
                        localPlayer, payment.amountDue(),
                        payment.timeoutSeconds(), payment.description());
                List<String> selectedIds = selected.stream()
                        .map(Card::getCardId)
                        .toList();
                netController.sendPaymentResponse(selectedIds);
            });
        });
        netController.getClientState().addChangeListener(() -> {
            if (netController.getClientState().isInGame()) {
                Platform.runLater(() -> {
                    selectedCard = null;
                    winnerAnnounced = false;
                    if (!gameTableBuilt) {
                        showGameTable();
                        gameTableBuilt = true;
                    } else {
                        refresh();
                    }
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
        root.setLeft(buildSidebar());
        root.setCenter(buildBoardArea());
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

    private VBox buildSidebar() {
        VBox sidebar = new VBox(16);
        GuiStyles.applySidebar(sidebar);
        sidebar.setMinWidth(220);
        sidebar.setPrefWidth(220);
        sidebar.setMaxWidth(240);

        Label gameTitle = new Label("Monopoly Deal");
        GuiStyles.applySidebarHeading(gameTitle);

        deckCountLabel = new Label("0");
        GuiStyles.applyCounterValue(deckCountLabel);
        VBox deckCounter = new VBox(0, deckCountLabel, counterCaption("DECK"));
        deckCounter.setAlignment(Pos.CENTER);
        GuiStyles.applyDeckCounter(deckCounter);
        deckPile = deckCounter;

        discardCountLabel = new Label("0");
        GuiStyles.applyCounterValue(discardCountLabel);
        VBox discardCounter = new VBox(0, discardCountLabel, counterCaption("DISCARD"));
        discardCounter.setAlignment(Pos.CENTER);
        GuiStyles.applyDiscardCounter(discardCounter);
        discardPile = discardCounter;

        HBox countersRow = new HBox(12, deckCounter, discardCounter);
        countersRow.setAlignment(Pos.CENTER_LEFT);

        turnPlayerLabel = new Label();
        GuiStyles.applyTurnBadgeText(turnPlayerLabel, true, false);
        turnPhaseLabel = new Label();
        GuiStyles.applyTurnBadgeText(turnPhaseLabel, false, false);
        turnBadge = new VBox(4, turnPlayerLabel, turnPhaseLabel);
        turnBadge.setAlignment(Pos.CENTER_LEFT);
        GuiStyles.applyTurnBadge(turnBadge, false);

        sidebar.getChildren().addAll(gameTitle, countersRow, turnBadge);
        return sidebar;
    }

    private Label counterCaption(String text) {
        Label label = new Label(text);
        GuiStyles.applyCounterLabel(label);
        return label;
    }

    private StackPane buildBoardArea() {
        playerBlocksPanel = new VBox(14);
        playerBlocksPanel.setPadding(new Insets(0));

        ScrollPane scrollPane = new ScrollPane(playerBlocksPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        GuiStyles.applyBoardScrollPane(scrollPane);

        StackPane board = new StackPane(scrollPane, buildVictoryBroadcast());
        GuiStyles.applyBoardArea(board);
        StackPane.setAlignment(scrollPane, Pos.TOP_CENTER);
        boardArea = board;
        return board;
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

    private VBox buildEventPanel() {
        VBox wrapper = new VBox(14);
        GuiStyles.applyEventPanel(wrapper);
        wrapper.setPrefWidth(230);
        wrapper.setMinWidth(200);
        wrapper.setMaxWidth(250);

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
        bankButton = cardActionButton("Bank", actionHandler::bankSelectedCard, this::tableTargetScene);
        propertyButton = cardActionButton("Property", actionHandler::playSelectedProperty, this::tableTargetScene);
        actionButton = cardActionButton("Action", actionHandler::playSelectedSimpleAction, this::tableTargetScene);
        discardButton = cardActionButton("Discard", actionHandler::discardSelectedCard, this::discardTargetScene);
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

    private void maybeAnimateDraw(Player player) {
        if (player == null) {
            lastHandOwner = null;
            lastHandIds = Set.of();
            return;
        }
        Set<String> current = player.getHand().stream()
                .map(Card::getCardId)
                .collect(Collectors.toSet());
        if (player.getName().equals(lastHandOwner)) {
            List<Card> added = player.getHand().stream()
                    .filter(card -> !lastHandIds.contains(card.getCardId()))
                    .toList();
            if (!added.isEmpty()) {
                Bounds source = deckSourceBounds();
                if (source != null) {
                    animateDrawCards(added, source);
                }
            }
        }
        lastHandOwner = player.getName();
        lastHandIds = current;
    }

    private Bounds deckSourceBounds() {
        if (deckPile == null || deckPile.getScene() == null || deckPile.getWidth() <= 0) {
            return null;
        }
        return deckPile.localToScene(deckPile.getBoundsInLocal());
    }

    private Point2D handTargetScene() {
        if (handPane == null || handPane.getScene() == null || handPane.getWidth() <= 0) {
            return null;
        }
        Bounds bounds = handPane.getBoundsInLocal();
        return handPane.localToScene(bounds.getCenterX(), bounds.getCenterY());
    }

    private void animateDrawCards(List<Card> cards, Bounds deckInScene) {
        if (animationOverlay == null || cards.isEmpty()) {
            return;
        }
        Point2D handCenter = handTargetScene();
        if (handCenter == null) {
            return;
        }
        int count = cards.size();
        for (int index = 0; index < count; index++) {
            double spreadX = (index - (count - 1) / 2.0) * 30;
            animateDrawCard(cards.get(index), deckInScene, handCenter, index * 110, spreadX);
        }
    }

    private void animateDrawCard(Card card, Bounds deckInScene, Point2D handCenterScene,
                                 double delayMs, double spreadX) {
        StackPane ghost = GameTableRenderer.flyingCardView(card);
        ghost.setMouseTransparent(true);
        ghost.setManaged(false);
        ghost.setOpacity(0);
        double cardWidth = 120;
        double cardHeight = 160;
        ghost.resize(cardWidth, cardHeight);

        Point2D deckTopLeft = animationOverlay.sceneToLocal(deckInScene.getMinX(), deckInScene.getMinY());
        double deckCenterX = deckTopLeft.getX() + deckInScene.getWidth() / 2;
        double deckCenterY = deckTopLeft.getY() + deckInScene.getHeight() / 2;
        ghost.setLayoutX(deckCenterX - cardWidth / 2);
        ghost.setLayoutY(deckCenterY - cardHeight / 2);
        ghost.setScaleX(0.45);
        ghost.setScaleY(0.45);
        animationOverlay.getChildren().add(ghost);

        Point2D handLocal = animationOverlay.sceneToLocal(handCenterScene);

        Duration flight = Duration.millis(440);
        Interpolator glide = Interpolator.SPLINE(0.3, 0.0, 0.2, 1.0);

        TranslateTransition move = new TranslateTransition(flight, ghost);
        move.setByX(handLocal.getX() + spreadX - deckCenterX);
        move.setByY(handLocal.getY() - deckCenterY);
        move.setInterpolator(glide);

        ScaleTransition scale = new ScaleTransition(flight, ghost);
        scale.setToX(1.0);
        scale.setToY(1.0);
        scale.setInterpolator(glide);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(140), ghost);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        // Fade out overlaps the tail of the flight so the card melts into the hand
        // instead of pausing at full opacity and then disappearing.
        FadeTransition fadeOut = new FadeTransition(Duration.millis(150), ghost);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setDelay(flight.subtract(Duration.millis(150)));

        ParallelTransition fly = new ParallelTransition(move, scale, fadeIn, fadeOut);
        fly.setDelay(Duration.millis(delayMs));
        fly.setOnFinished(event -> animationOverlay.getChildren().remove(ghost));
        fly.play();
    }

    private Button cardActionButton(String text, Runnable action, Supplier<Point2D> targetSupplier) {
        Button button = new Button(text);
        GuiStyles.applyActionButton(button);
        button.setOnAction(event -> runCardAction(action, targetSupplier));
        return button;
    }

    private void runCardAction(Runnable action, Supplier<Point2D> targetSupplier) {
        Card card = selectedCard;
        Bounds source = handCardBounds(card);
        try {
            action.run();
        } catch (RuntimeException exception) {
            GuiDialogs.showError(exception.getMessage());
            refresh();
            return;
        }
        if (card != null && source != null) {
            Point2D target = targetSupplier.get();
            if (target != null) {
                animateCard(card, source, target);
            }
        }
    }

    private Point2D tableTargetScene() {
        if (boardArea == null || boardArea.getScene() == null || boardArea.getWidth() <= 0) {
            return null;
        }
        Bounds bounds = boardArea.getBoundsInLocal();
        return boardArea.localToScene(
                bounds.getCenterX(),
                bounds.getMinY() + bounds.getHeight() * 0.62);
    }

    private Point2D discardTargetScene() {
        if (discardPile == null || discardPile.getScene() == null || discardPile.getWidth() <= 0) {
            return null;
        }
        Bounds bounds = discardPile.getBoundsInLocal();
        return discardPile.localToScene(bounds.getCenterX(), bounds.getCenterY());
    }

    private Bounds handCardBounds(Card card) {
        if (card == null || handPane == null) {
            return null;
        }
        for (Node node : handPane.getChildren()) {
            if (card.equals(node.getUserData())) {
                return node.localToScene(node.getBoundsInLocal());
            }
        }
        return null;
    }

    private void animateCard(Card card, Bounds sourceInScene, Point2D targetInScene) {
        if (animationOverlay == null) {
            return;
        }
        StackPane ghost = GameTableRenderer.flyingCardView(card);
        ghost.setMouseTransparent(true);
        ghost.setManaged(false);
        ghost.resize(sourceInScene.getWidth(), sourceInScene.getHeight());

        Point2D start = animationOverlay.sceneToLocal(sourceInScene.getMinX(), sourceInScene.getMinY());
        ghost.setLayoutX(start.getX());
        ghost.setLayoutY(start.getY());
        animationOverlay.getChildren().add(ghost);

        Point2D target = animationOverlay.sceneToLocal(targetInScene);
        double startCenterX = start.getX() + sourceInScene.getWidth() / 2;
        double startCenterY = start.getY() + sourceInScene.getHeight() / 2;

        Duration flight = Duration.millis(420);
        Interpolator glide = Interpolator.SPLINE(0.3, 0.0, 0.2, 1.0);

        TranslateTransition move = new TranslateTransition(flight, ghost);
        move.setByX(target.getX() - startCenterX);
        move.setByY(target.getY() - startCenterY);
        move.setInterpolator(glide);

        ScaleTransition scale = new ScaleTransition(flight, ghost);
        scale.setToX(0.42);
        scale.setToY(0.42);
        scale.setInterpolator(glide);

        RotateTransition rotate = new RotateTransition(flight, ghost);
        rotate.setByAngle(-8);
        rotate.setInterpolator(glide);

        // Fade overlaps the last stretch of the toss so the card settles onto the
        // table in one continuous motion rather than stopping, then vanishing.
        FadeTransition fade = new FadeTransition(Duration.millis(160), ghost);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setDelay(flight.subtract(Duration.millis(160)));

        ParallelTransition toss = new ParallelTransition(move, scale, rotate, fade);
        toss.setOnFinished(event -> animationOverlay.getChildren().remove(ghost));
        toss.play();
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
        GameTableRenderer.renderPlayerBlocks(playerBlocksPanel, game, displayPlayer);
        updateSidebar(game);
        renderHand(displayPlayer);
        maybeAnimateDraw(displayPlayer);
        updateControlAvailability(game);
        updateVictoryBroadcast(game);
        if (game.getGameState() == GameState.FINISHED && game.getWinner() != null && !winnerAnnounced) {
            winnerAnnounced = true;
            log(game.getWinner().getName() + " won the game.");
            GuiDialogs.showWinner(game.getWinner().getName());
        }
    }

    private void updateSidebar(Game game) {
        if (deckCountLabel != null) {
            deckCountLabel.setText(String.valueOf(game.getDeck().size()));
        }
        if (discardCountLabel != null) {
            discardCountLabel.setText(String.valueOf(game.getDiscardPile().size()));
        }
        if (turnBadge != null) {
            boolean myTurn = isMyTurn();
            GuiStyles.applyTurnBadge(turnBadge, myTurn);
            turnPlayerLabel.setText(game.getCurrentPlayer().getName());
            turnPhaseLabel.setText(game.getTurnState().name()
                    + "   Actions " + game.getActionsPlayedThisTurn() + "/3");
            GuiStyles.applyTurnBadgeText(turnPlayerLabel, true, myTurn);
            GuiStyles.applyTurnBadgeText(turnPhaseLabel, false, myTurn);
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
            victorySubtitle.setText(victorySubtitleText());
        }
    }

    private String victorySubtitleText() {
        if (gameController instanceof NetworkGameController net) {
            var gameOver = net.getClientState().getGameOver();
            if (gameOver != null && gameOver.reason() != null && !gameOver.reason().isBlank()) {
                return gameOver.reason();
            }
        }
        return "Completed three full property sets";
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

        VBox hostInfo = buildHostInfo();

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

        VBox content = new VBox(22);
        content.getChildren().add(title);
        content.getChildren().add(status);
        if (hostInfo != null) {
            content.getChildren().add(hostInfo);
        }
        content.getChildren().addAll(playerList, buttons);
        content.setMaxWidth(560);
        panel.getChildren().add(content);
        return panel;
    }

    private VBox buildHostInfo() {
        if (hostedServer == null) {
            return null;
        }
        VBox box = new VBox(6);
        Label title = new Label("You are hosting — others can join at:");
        title.setStyle("-fx-font-size: 14; -fx-font-weight: 900; -fx-text-fill: #f0c040;");
        box.getChildren().add(title);
        for (String address : hostedServer.getConnectAddresses()) {
            Label addressLabel = new Label("    " + address);
            addressLabel.setStyle("""
                    -fx-font-size: 16;
                    -fx-font-weight: 800;
                    -fx-text-fill: #fff4d6;
                    -fx-font-family: 'Menlo', 'Consolas', monospace;
                    """);
            box.getChildren().add(addressLabel);
        }
        Label hint = new Label("Share a host:port address with players on the same network.");
        hint.setStyle("-fx-font-size: 12; -fx-text-fill: rgba(255,255,255,0.55);");
        box.getChildren().add(hint);
        return box;
    }
}
