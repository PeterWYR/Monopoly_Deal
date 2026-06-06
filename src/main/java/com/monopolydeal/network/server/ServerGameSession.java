package com.monopolydeal.network.server;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.WildCard;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.facade.GameFacade;
import com.monopolydeal.network.protocol.CardView;
import com.monopolydeal.network.protocol.GameEventPayload;
import com.monopolydeal.network.protocol.GameOverPayload;
import com.monopolydeal.network.protocol.GameStatePayload;
import com.monopolydeal.network.protocol.LobbyUpdatePayload;
import com.monopolydeal.network.protocol.Message;
import com.monopolydeal.network.protocol.MessageType;
import com.monopolydeal.network.protocol.PaymentRequestPayload;
import com.monopolydeal.network.protocol.PaymentResponsePayload;
import com.monopolydeal.network.protocol.PlayerView;
import com.monopolydeal.network.protocol.ReactionRequestPayload;
import com.monopolydeal.network.protocol.ReactionResponsePayload;
import com.monopolydeal.observer.GameEvent;
import com.monopolydeal.observer.GameEventPublisher;
import com.monopolydeal.service.DeckFactory;
import com.monopolydeal.service.RentCalculator;
import com.monopolydeal.service.TurnManager;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * The authoritative server-side game for one room: the network counterpart of {@link GameFacade}.
 * It owns the single source-of-truth {@link Game}, applies each player's request through the
 * facade, and then broadcasts a redacted {@link GameStatePayload} to every client so nobody sees
 * another player's hand. It also manages the lobby (join/ready/start), runs per-turn and
 * per-reaction countdown timers, and handles the interactive flows that need a reply from another
 * player — "Just Say No" reactions ({@code pendingReaction}) and choosing payment cards
 * ({@code pendingPayment}). All game mutation happens here so clients stay thin and untrusted.
 */
public class ServerGameSession {
    private static final int DEFAULT_TURN_TIMEOUT_SECONDS = 120;
    private static final int DEFAULT_REACTION_TIMEOUT_SECONDS = 30;

    private final String gameId;
    private final GameEventPublisher eventPublisher;
    private final Map<String, ServerPlayerConnection> connections = new LinkedHashMap<>();
    private final ScheduledExecutorService timerExecutor;
    private final int turnTimeoutSeconds;
    private final int reactionTimeoutSeconds;
    private GameFacade gameFacade;
    private Game game;
    private boolean started;
    private ScheduledFuture<?> timerFuture;
    private String timerForPlayer;
    private PendingReaction pendingReaction;
    private PendingPayment pendingPayment;
    private final RentCalculator rentCalculator = new RentCalculator();

    public ServerGameSession() {
        this(DEFAULT_TURN_TIMEOUT_SECONDS);
    }

    public ServerGameSession(int turnTimeoutSeconds) {
        this(turnTimeoutSeconds, DEFAULT_REACTION_TIMEOUT_SECONDS);
    }

    public ServerGameSession(int turnTimeoutSeconds, int reactionTimeoutSeconds) {
        this.gameId = UUID.randomUUID().toString().substring(0, 8);
        this.eventPublisher = new GameEventPublisher();
        this.eventPublisher.subscribe(this::onGameEvent);
        this.timerExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "turn-timer-" + gameId);
            t.setDaemon(true);
            return t;
        });
        this.turnTimeoutSeconds = turnTimeoutSeconds;
        this.reactionTimeoutSeconds = reactionTimeoutSeconds;
    }

    public String getGameId() {
        return gameId;
    }

    public boolean isStarted() {
        return started;
    }

    public Game getGame() {
        return game;
    }

    public int playerCount() {
        return connections.size();
    }

    public void addConnection(ServerPlayerConnection connection) {
        String playerName = connection.getPlayerName();
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("Player must set a name before joining");
        }
        connections.put(playerName, connection);
        connection.setGameId(gameId);
        broadcastLobby();
    }

    public void removeConnection(ServerPlayerConnection connection) {
        String name = connection.getPlayerName();
        connections.remove(name);
        connection.close();

        if (started && game != null && game.getGameState() != GameState.FINISHED) {
            handlePlayerDisconnect(name);
        } else {
            broadcastLobby();
        }
    }

    private void handlePlayerDisconnect(String playerName) {
        System.out.println("[Game:" + gameId + "] Player disconnected: " + playerName);

        if (pendingReaction != null) {
            if (pendingReaction.initiatorName.equals(playerName)) {
                cancelPendingReaction();
                broadcastState();
                return;
            }
            if (pendingReaction.targetName.equals(playerName)) {
                // Target disconnected — action proceeds without Just Say No
                Runnable executeAction = pendingReaction.executeAction;
                cancelPendingReaction();
                try {
                    executeAction.run();
                } catch (Exception e) {
                    System.err.println("[Game:" + gameId + "] Error executing action after target disconnect: " + e.getMessage());
                }
                if (pendingPayment == null) {
                    broadcastState();
                }
                return;
            }
        }

        if (pendingPayment != null && pendingPayment.pendingRespondents.contains(playerName)) {
            Player payer = findPlayer(playerName);
            List<Card> autoCards = autoSelectCheapestCards(payer, pendingPayment.amountDue);
            pendingPayment.payments.put(playerName, autoCards);
            pendingPayment.pendingRespondents.remove(playerName);
            if (pendingPayment.pendingRespondents.isEmpty()) {
                cancelPendingPaymentTimeout();
                var callback = pendingPayment.onComplete;
                var collected = Map.copyOf(pendingPayment.payments);
                pendingPayment = null;
                callback.accept(collected);
                broadcastState();
            }
        }

        boolean wasCurrentPlayer = game.getCurrentPlayer().getName().equals(playerName);

        if (connections.size() < 2) {
            Player winner = game.getPlayers().stream()
                    .filter(p -> !p.getName().equals(playerName))
                    .findFirst()
                    .orElse(null);
            if (winner != null) {
                game.finish(winner);
                cancelTurnTimer();
                GameOverPayload payload = new GameOverPayload(winner.getName(),
                        "Wins by forfeit (" + playerName + " disconnected)");
                for (ServerPlayerConnection conn : connections.values()) {
                    conn.send(Message.of(MessageType.GAME_OVER, payload));
                }
                System.out.println("[Game:" + gameId + "] Game ended: "
                        + payload.winnerName() + " — " + payload.reason());
            }
            return;
        }

        if (wasCurrentPlayer) {
            cancelTurnTimer();
            try {
                gameFacade.endTurn();
            } catch (Exception e) {
                System.err.println("[Game:" + gameId + "] Error ending turn for disconnected player: " + e.getMessage());
            }
        }

        broadcastState();
    }

    private void resetTurnTimer() {
        cancelTimerFuture();
        if (game == null || game.getGameState() != GameState.IN_PROGRESS) {
            return;
        }
        String currentPlayer = game.getCurrentPlayer().getName();
        timerForPlayer = currentPlayer;
        timerFuture = timerExecutor.schedule(() -> handleTurnTimeout(currentPlayer),
                turnTimeoutSeconds, TimeUnit.SECONDS);
    }

    private void cancelTimerFuture() {
        if (timerFuture != null && !timerFuture.isDone()) {
            timerFuture.cancel(false);
        }
        timerFuture = null;
        timerForPlayer = null;
    }

    private void cancelTurnTimer() {
        cancelTimerFuture();
    }

    private void handleTurnTimeout(String playerName) {
        if (game == null || game.getGameState() != GameState.IN_PROGRESS) {
            return;
        }
        if (!game.getCurrentPlayer().getName().equals(playerName)) {
            return;
        }
        System.out.println("[Game:" + gameId + "] Turn timed out for " + playerName + ". Auto-ending turn.");
        try {
            gameFacade.endTurn();
        } catch (Exception e) {
            System.err.println("[Game:" + gameId + "] Error during auto-end-turn: " + e.getMessage());
            return;
        }
        broadcastState();
    }

    public void shutdown() {
        cancelTimerFuture();
        cancelPendingReaction();
        cancelPendingPaymentTimeout();
        timerExecutor.shutdownNow();
    }

    // --- Pending reaction (Just Say No across network) ---

    private static class PendingReaction {
        final String initiatorName;
        final String targetName;
        final List<String> actionCardIds;
        final Runnable executeAction;
        final ScheduledFuture<?> timeoutFuture;

        PendingReaction(String initiatorName, String targetName, String actionCardId,
                        Runnable executeAction, ScheduledFuture<?> timeoutFuture) {
            this(initiatorName, targetName, List.of(actionCardId), executeAction, timeoutFuture);
        }

        PendingReaction(String initiatorName, String targetName, List<String> actionCardIds,
                        Runnable executeAction, ScheduledFuture<?> timeoutFuture) {
            this.initiatorName = initiatorName;
            this.targetName = targetName;
            this.actionCardIds = List.copyOf(actionCardIds);
            this.executeAction = executeAction;
            this.timeoutFuture = timeoutFuture;
        }
    }

    // --- Pending payment (target selects payment cards across network) ---

    private static class PendingPayment {
        final String actionDescription;
        final int amountDue;
        final Map<String, List<Card>> payments = new LinkedHashMap<>();
        final List<String> pendingRespondents;
        final java.util.function.Consumer<Map<String, List<Card>>> onComplete;
        final ScheduledFuture<?> timeoutFuture;

        PendingPayment(List<String> targetNames, int amountDue, String actionDescription,
                       java.util.function.Consumer<Map<String, List<Card>>> onComplete,
                       ScheduledFuture<?> timeoutFuture) {
            this.pendingRespondents = new ArrayList<>(targetNames);
            this.amountDue = amountDue;
            this.actionDescription = actionDescription;
            this.onComplete = onComplete;
            this.timeoutFuture = timeoutFuture;
        }
    }

    private void requestPayment(List<String> targetNames, int amountDue,
                                String description,
                                java.util.function.Consumer<Map<String, List<Card>>> onComplete) {
        ScheduledFuture<?> timeoutFuture = timerExecutor.schedule(
                () -> handlePaymentTimeout(new ArrayList<>(targetNames)),
                reactionTimeoutSeconds, TimeUnit.SECONDS);
        pendingPayment = new PendingPayment(targetNames, amountDue, description,
                onComplete, timeoutFuture);

        for (String targetName : targetNames) {
            ServerPlayerConnection targetConn = connections.get(targetName);
            if (targetConn != null) {
                PaymentRequestPayload request = new PaymentRequestPayload(
                        game.getCurrentPlayer().getName(),
                        "PAYMENT", amountDue, reactionTimeoutSeconds, description);
                targetConn.send(Message.of(MessageType.PAYMENT_REQUEST, request));
            }
        }
    }

    public void handlePaymentResponse(ServerPlayerConnection responder, PaymentResponsePayload payload) {
        if (pendingPayment == null) {
            return;
        }
        if (!pendingPayment.pendingRespondents.contains(responder.getPlayerName())) {
            return;
        }

        Player payer = findPlayer(responder.getPlayerName());
        List<Card> selectedCards;
        if (payload.selectedCardIds() == null || payload.selectedCardIds().isEmpty()) {
            selectedCards = autoSelectCheapestCards(payer, pendingPayment.amountDue);
        } else {
            selectedCards = findCardsOnTable(payer, payload.selectedCardIds());
        }

        pendingPayment.payments.put(responder.getPlayerName(), selectedCards);
        pendingPayment.pendingRespondents.remove(responder.getPlayerName());

        if (pendingPayment.pendingRespondents.isEmpty()) {
            cancelPendingPaymentTimeout();
            var callback = pendingPayment.onComplete;
            var collected = Map.copyOf(pendingPayment.payments);
            pendingPayment = null;
            callback.accept(collected);
            broadcastState();
        }
    }

    private void cancelPendingPaymentTimeout() {
        if (pendingPayment != null && pendingPayment.timeoutFuture != null
                && !pendingPayment.timeoutFuture.isDone()) {
            pendingPayment.timeoutFuture.cancel(false);
        }
    }

    private void handlePaymentTimeout(List<String> timedOutTargets) {
        if (pendingPayment == null) {
            return;
        }
        for (String targetName : timedOutTargets) {
            if (!pendingPayment.pendingRespondents.contains(targetName)) {
                continue;
            }
            System.out.println("[Game:" + gameId + "] Payment timed out for " + targetName
                    + ". Auto-selecting cheapest cards.");
            Player payer = findPlayer(targetName);
            List<Card> autoCards = autoSelectCheapestCards(payer, pendingPayment.amountDue);
            pendingPayment.payments.put(targetName, autoCards);
            pendingPayment.pendingRespondents.remove(targetName);
        }

        if (pendingPayment.pendingRespondents.isEmpty()) {
            var callback = pendingPayment.onComplete;
            var collected = Map.copyOf(pendingPayment.payments);
            pendingPayment = null;
            callback.accept(collected);
            broadcastState();
        }
    }

    private List<Card> autoSelectCheapestCards(Player player, int amountDue) {
        List<Card> allTableCards = new ArrayList<>();
        allTableCards.addAll(player.getBank());
        player.getBoardState().getAllProperties().values().forEach(allTableCards::addAll);
        player.getBoardState().getAllImprovements().values().forEach(allTableCards::addAll);

        int totalValue = allTableCards.stream().mapToInt(Card::getMonetaryValue).sum();
        int required = Math.min(amountDue, totalValue);

        allTableCards.sort(java.util.Comparator.comparingInt(Card::getMonetaryValue));

        List<Card> selected = new ArrayList<>();
        int collected = 0;
        for (Card card : allTableCards) {
            if (collected >= required) break;
            selected.add(card);
            collected += card.getMonetaryValue();
        }
        return selected;
    }

    private boolean hasJustSayNo(Player player) {
        return player.getHand().stream()
                .anyMatch(c -> c instanceof ActionCard ac
                        && ac.getActionType() == com.monopolydeal.domain.value.ActionType.JUST_SAY_NO);
    }

    private Card findJustSayNoCard(Player player) {
        return player.getHand().stream()
                .filter(c -> c instanceof ActionCard ac
                        && ac.getActionType() == com.monopolydeal.domain.value.ActionType.JUST_SAY_NO)
                .findFirst()
                .orElse(null);
    }

    private void executeOrRequestReaction(ServerPlayerConnection sender,
                                          String targetName,
                                          String actionType,
                                          String description,
                                          String actionCardId,
                                          Runnable executeAction) {
        executeOrRequestReaction(sender, targetName, actionType, description,
                List.of(actionCardId), executeAction);
    }

    private void executeOrRequestReaction(ServerPlayerConnection sender,
                                          String targetName,
                                          String actionType,
                                          String description,
                                          List<String> actionCardIds,
                                          Runnable executeAction) {
        Player target = findPlayer(targetName);
        if (hasJustSayNo(target)) {
            ScheduledFuture<?> timeoutFuture = timerExecutor.schedule(
                    () -> handleReactionTimeout(targetName),
                    reactionTimeoutSeconds, TimeUnit.SECONDS);
            pendingReaction = new PendingReaction(
                    sender.getPlayerName(), targetName, actionCardIds,
                    executeAction, timeoutFuture);

            ServerPlayerConnection targetConn = connections.get(targetName);
            ReactionRequestPayload reactionRequest = new ReactionRequestPayload(
                    sender.getPlayerName(), actionType, reactionTimeoutSeconds, description);
            targetConn.send(Message.of(MessageType.REACTION_REQUEST, reactionRequest));
        } else {
            executeAction.run();
            if (pendingPayment == null) {
                broadcastState();
            }
        }
    }

    private void cancelPendingReaction() {
        if (pendingReaction != null) {
            if (pendingReaction.timeoutFuture != null && !pendingReaction.timeoutFuture.isDone()) {
                pendingReaction.timeoutFuture.cancel(false);
            }
            pendingReaction = null;
        }
    }

    private void handleReactionTimeout(String targetName) {
        if (pendingReaction == null || !pendingReaction.targetName.equals(targetName)) {
            return;
        }
        System.out.println("[Game:" + gameId + "] Reaction timed out for " + targetName
                + ". Action proceeds.");

        // Action proceeds without Just Say No
        Runnable executeAction = pendingReaction.executeAction;
        pendingReaction = null;
        try {
            executeAction.run();
        } catch (Exception e) {
            System.err.println("[Game:" + gameId + "] Error executing action after reaction timeout: " + e.getMessage());
        }
        if (pendingPayment == null) {
            broadcastState();
        }
    }

    public void setReady(ServerPlayerConnection connection, boolean ready) {
        connection.setReady(ready);
        broadcastLobby();
    }

    public void startGame() {
        if (started) {
            throw new IllegalStateException("Game already started");
        }
        if (connections.size() < 2) {
            throw new IllegalStateException("Need at least 2 players");
        }
        List<String> playerNames = new ArrayList<>(connections.keySet());
        gameFacade = new GameFacade(new DeckFactory(), new TurnManager(), eventPublisher);
        game = gameFacade.startNewGame(playerNames);
        started = true;

        for (ServerPlayerConnection conn : connections.values()) {
            GameStatePayload state = buildGameState(conn.getPlayerName());
            conn.send(Message.of(MessageType.GAME_STARTED, state));
        }
        resetTurnTimer();
    }

    public boolean allReady() {
        return connections.size() >= 2 && connections.values().stream().allMatch(ServerPlayerConnection::isReady);
    }

    // --- Game action handlers ---

    public void handleDraw(ServerPlayerConnection sender) {
        requireTurn(sender);
        gameFacade.drawForCurrentPlayer();
        broadcastState();
    }

    public void handleBankCard(ServerPlayerConnection sender, String cardId) {
        requireTurn(sender);
        Card card = findInHand(cardId);
        gameFacade.playCardToBank(card);
        broadcastState();
    }

    public void handleProperty(ServerPlayerConnection sender, String cardId, String colorName) {
        requireTurn(sender);
        Card card = findInHand(cardId);
        PropertyColor color = PropertyColor.valueOf(colorName);
        gameFacade.playProperty(card, color);
        broadcastState();
    }

    public void handleSimpleAction(ServerPlayerConnection sender, String cardId) {
        requireTurn(sender);
        Card card = findInHand(cardId);
        if (!(card instanceof ActionCard actionCard)) {
            throw new IllegalArgumentException("Card is not an action card");
        }
        gameFacade.playActionCard(actionCard);
        broadcastState();
    }

    public void handleHouse(ServerPlayerConnection sender, String cardId, String colorName) {
        requireTurn(sender);
        Card card = findInHand(cardId);
        if (!(card instanceof ActionCard actionCard)) {
            throw new IllegalArgumentException("Card is not an action card");
        }
        gameFacade.playHouse(actionCard, PropertyColor.valueOf(colorName));
        broadcastState();
    }

    public void handleHotel(ServerPlayerConnection sender, String cardId, String colorName) {
        requireTurn(sender);
        Card card = findInHand(cardId);
        if (!(card instanceof ActionCard actionCard)) {
            throw new IllegalArgumentException("Card is not an action card");
        }
        gameFacade.playHotel(actionCard, PropertyColor.valueOf(colorName));
        broadcastState();
    }

    public void handleEndTurn(ServerPlayerConnection sender) {
        requireTurn(sender);
        gameFacade.endTurn();
        broadcastState();
    }

    public void handleDiscard(ServerPlayerConnection sender, String cardId) {
        requireTurn(sender);
        Card card = findInHand(cardId);
        gameFacade.discardCard(card);
        broadcastState();
    }

    public void handleDebtCollector(ServerPlayerConnection sender, String cardId,
        String targetName) {
            requireTurn(sender);
            ActionCard actionCard = requireActionCard(cardId);
            Player target = findPlayer(targetName);
            executeOrRequestReaction(sender, targetName, "DEBT_COLLECTOR",
                    sender.getPlayerName() + " demands 5M from you with Debt Collector",
                    cardId,
            () -> requestPayment(List.of(targetName), 5,
                    sender.getPlayerName() + " demands 5M (Debt Collector)",
                    payments -> {
                        gameFacade.playDebtCollector(actionCard, target,
                                payments.getOrDefault(targetName, List.of()));
                        broadcastState();
                    }));
        }
        public void handleBirthday(ServerPlayerConnection sender, String cardId) {
                requireTurn(sender);
                ActionCard actionCard = requireActionCard(cardId);
                List<String> opponentNames = game.getPlayers().stream()
                        .map(Player::getName)
                        .filter(name -> !name.equals(sender.getPlayerName()))
                        .toList();
                String firstTarget = opponentNames.isEmpty() ? "" : opponentNames.getFirst();
                executeOrRequestReaction(sender, firstTarget, "BIRTHDAY",
                        sender.getPlayerName() + " plays Birthday — everyone pays 2M",
                        cardId,
                () -> requestPayment(opponentNames, 2,
                        sender.getPlayerName() + " charges everyone 2M (Birthday)",
                        payments -> {
                            Map<Player, List<Card>> paymentsByPlayer = new LinkedHashMap<>();
                            for (String name : opponentNames) {
                                paymentsByPlayer.put(findPlayer(name),
                                        payments.getOrDefault(name, List.of()));
                            }
                            gameFacade.playBirthday(actionCard, paymentsByPlayer);
                            broadcastState();
                        }));
            }


            public void handleRent(ServerPlayerConnection sender, String cardId, String colorName,
                String targetName) {
                    requireTurn(sender);
                    ActionCard rentCard = requireActionCard(cardId);
                    PropertyColor color = PropertyColor.valueOf(colorName);
                    Player target = findPlayer(targetName);
                    int amountDue = rentCalculator.calculateRent(game.getCurrentPlayer(), color);
                    executeOrRequestReaction(sender, targetName, "RENT",
                            sender.getPlayerName() + " charges you rent (" + colorName + ")",
                            cardId,
                    () -> requestPayment(List.of(targetName), amountDue,
                            sender.getPlayerName() + " charges rent on " + colorName,
                            payments -> {
                                gameFacade.playRent(rentCard, color, target,
                                        payments.getOrDefault(targetName, List.of()));
                                broadcastState();
                            }));
                }

                public void handleDoubleRent(ServerPlayerConnection sender, String rentCardId,
                        String doubleRentCardId, String colorName,
                    String targetName) {
                        requireTurn(sender);
                        ActionCard rentCard = requireActionCard(rentCardId);
                        ActionCard doubleRentCard = (ActionCard) findInHand(doubleRentCardId);
                        PropertyColor color = PropertyColor.valueOf(colorName);
                        Player target = findPlayer(targetName);
                        int amountDue = rentCalculator.calculateRent(game.getCurrentPlayer(), color) * 2;
                        executeOrRequestReaction(sender, targetName, "DOUBLE_RENT",
                                sender.getPlayerName() + " charges you double rent (" + colorName + ")",
                                List.of(rentCardId, doubleRentCardId),
                        () -> requestPayment(List.of(targetName), amountDue,
                                sender.getPlayerName() + " charges double rent on " + colorName,
                                payments -> {
                                    gameFacade.playDoubleRent(rentCard, doubleRentCard, color, target,
                                            payments.getOrDefault(targetName, List.of()));
                                    broadcastState();
                                }));
                    }

                    public void handleSlyDeal(ServerPlayerConnection sender, String cardId,
                            String targetName, String stolenPropertyCardId,
                            String destinationColorName) {
                        requireTurn(sender);
                        ActionCard actionCard = requireActionCard(cardId);
                        Player target = findPlayer(targetName);
                        Card stolenProperty = findPropertyOnBoard(target, stolenPropertyCardId);
                        PropertyColor destinationColor = PropertyColor.valueOf(destinationColorName);
                        executeOrRequestReaction(sender, targetName, "SLY_DEAL",
                                sender.getPlayerName() + " wants to steal your " + stolenProperty.getName(),
                                cardId,
                                () -> gameFacade.playSlyDeal(actionCard, target, stolenProperty, destinationColor));
                    }

                    public void handleForcedDeal(ServerPlayerConnection sender, String cardId,
                            String targetName, String currentPlayerPropertyCardId,
                            String targetDestinationColorName, String targetPropertyCardId,
                            String currentPlayerDestinationColorName) {
                        requireTurn(sender);
                        ActionCard actionCard = requireActionCard(cardId);
                        Player currentPlayer = game.getCurrentPlayer();
                        Player target = findPlayer(targetName);
                        Card ownProperty = findPropertyOnBoard(currentPlayer, currentPlayerPropertyCardId);
                        Card targetProperty = findPropertyOnBoard(target, targetPropertyCardId);
                        PropertyColor targetDestColor = PropertyColor.valueOf(targetDestinationColorName);
                        PropertyColor currentDestColor = PropertyColor.valueOf(currentPlayerDestinationColorName);
                        executeOrRequestReaction(sender, targetName, "FORCED_DEAL",
                                sender.getPlayerName() + " wants to swap " + ownProperty.getName()
                                        + " for your " + targetProperty.getName(),
                                cardId,
                                () -> gameFacade.playForcedDeal(actionCard, target,
                                        ownProperty, targetDestColor,
                                        targetProperty, currentDestColor));
                    }

                    public void handleDealBreaker(ServerPlayerConnection sender, String cardId,
                            String targetName, String colorName) {
                        requireTurn(sender);
                        ActionCard actionCard = requireActionCard(cardId);
                        Player target = findPlayer(targetName);
                        PropertyColor color = PropertyColor.valueOf(colorName);
                        executeOrRequestReaction(sender, targetName, "DEAL_BREAKER",
                                sender.getPlayerName() + " wants to steal your complete " + colorName + " set",
                                cardId,
                                () -> gameFacade.playDealBreaker(actionCard, target, color));
                    }

                    public void handlePlayJustSayNo(ServerPlayerConnection sender, String justSayNoCardId,
                            String targetPlayerName, String canceledActionCardId) {
                        requireTurn(sender);
                        ActionCard justSayNoCard = (ActionCard) findCardInHand(game.getCurrentPlayer(), justSayNoCardId);
                        Player responder = findPlayer(targetPlayerName);
                        ActionCard canceledActionCard = (ActionCard) findCardInHand(game.getCurrentPlayer(), canceledActionCardId);
                        gameFacade.playJustSayNo(canceledActionCard, responder, justSayNoCard);
                        broadcastState();
                    }

                    public void handlePlayDoubleRentSayNo(ServerPlayerConnection sender, String justSayNoCardId,
                            String targetPlayerName, String rentCardId,
                            String doubleRentCardId) {
                        requireTurn(sender);
                        ActionCard justSayNoCard = (ActionCard) findCardInHand(game.getCurrentPlayer(), justSayNoCardId);
                        Player responder = findPlayer(targetPlayerName);
                        ActionCard rentCard = (ActionCard) findCardInHand(game.getCurrentPlayer(), rentCardId);
                        ActionCard doubleRentCard = (ActionCard) findCardInHand(game.getCurrentPlayer(), doubleRentCardId);
                        gameFacade.playDoubleRentWithJustSayNo(rentCard, doubleRentCard, responder, justSayNoCard);
                        broadcastState();
                    }

                    public void handleReactionResponse(ServerPlayerConnection responder, ReactionResponsePayload payload) {
                        if (pendingReaction == null) {
                            return;
                        }
                        if (!responder.getPlayerName().equals(pendingReaction.targetName)) {
                            return;
                        }

                        cancelPendingTimeout();

                        if (payload.useJustSayNo()) {
                            System.out.println("[Game:" + gameId + "] Just Say No used by " + responder.getPlayerName()
                                    + " against " + pendingReaction.initiatorName + "'s action");

                            Player target = findPlayer(pendingReaction.targetName);
                            Player initiator = findPlayer(pendingReaction.initiatorName);

                            Card jsnCard = findJustSayNoCard(target);
                            if (jsnCard != null) {
                                target.removeFromHand(jsnCard);
                                game.getDiscardPile().addLast(jsnCard);
                            }

                            for (String actionCardId : pendingReaction.actionCardIds) {
                                Card actionCard = findCardInHand(initiator, actionCardId);
                                initiator.removeFromHand(actionCard);
                                game.getDiscardPile().addLast(actionCard);
                            }
                        } else {
                            System.out.println("[Game:" + gameId + "] " + responder.getPlayerName()
                                    + " declined to use Just Say No. Action proceeds.");
                            pendingReaction.executeAction.run();
                        }

                        pendingReaction = null;
                        broadcastState();
                        if (pendingPayment == null) {
                            broadcastState();
                        }
                    }

                    private void cancelPendingTimeout() {
                        if (pendingReaction != null && pendingReaction.timeoutFuture != null
                                && !pendingReaction.timeoutFuture.isDone()) {
                            pendingReaction.timeoutFuture.cancel(false);
                        }
                    }

                    // --- State broadcasting ---

                    public void broadcastState() {
                        for (ServerPlayerConnection conn : connections.values()) {
                            GameStatePayload state = buildGameState(conn.getPlayerName());
                            conn.send(Message.of(MessageType.GAME_STATE_UPDATE, state));
                        }
                        checkGameOver();
                        resetTurnTimer();
                    }

                    private void broadcastLobby() {
                        LobbyUpdatePayload lobby = buildLobbyState();
                        for (ServerPlayerConnection conn : connections.values()) {
                            conn.send(Message.of(MessageType.LOBBY_UPDATE, lobby));
                        }
                    }

                    private LobbyUpdatePayload buildLobbyState() {
                        List<String> names = new ArrayList<>(connections.keySet());
                        Map<String, Boolean> readyMap = new LinkedHashMap<>();
                        for (var entry : connections.entrySet()) {
                            readyMap.put(entry.getKey(), entry.getValue().isReady());
                        }
                        String host = names.isEmpty() ? null : names.getFirst();
                        return new LobbyUpdatePayload(names, readyMap, host);
                    }

                    private void checkGameOver() {
                        if (game != null && game.getGameState() == GameState.FINISHED && game.getWinner() != null) {
                            GameOverPayload payload = new GameOverPayload(game.getWinner().getName());
                            for (ServerPlayerConnection conn : connections.values()) {
                                conn.send(Message.of(MessageType.GAME_OVER, payload));
                            }
                        }
                    }

                    // --- State filtering ---

                    private GameStatePayload buildGameState(String forPlayerName) {
                        Player you = findPlayer(forPlayerName);
                        List<PlayerView> opponents = game.getPlayers().stream()
                                .filter(p -> !p.getName().equals(forPlayerName))
                                .map(this::toPlayerView)
                                .toList();

                        return new GameStatePayload(
                                game.getGameState().name(),
                                game.getTurnState().name(),
                                game.getCurrentPlayer().getName(),
                                game.getActionsPlayedThisTurn(),
                                forPlayerName,
                                you.getHand().stream().map(ServerGameSession::toCardView).toList(),
                                you.getBank().stream().map(ServerGameSession::toCardView).toList(),
                                toPlayerView(you),
                                opponents,
                                game.getDiscardPile().isEmpty() ? null : toCardView(game.getDiscardPile().peekLast()),
                                game.getDeck().size()
                        );
                    }

                    private PlayerView toPlayerView(Player player) {
                        Map<String, List<CardView>> props = new LinkedHashMap<>();
                        for (var entry : player.getBoardState().getAllProperties().entrySet()) {
                            props.put(entry.getKey().name(), entry.getValue().stream().map(ServerGameSession::toCardView).toList());
                        }
                        Map<String, List<CardView>> imps = new LinkedHashMap<>();
                        for (var entry : player.getBoardState().getAllImprovements().entrySet()) {
                            imps.put(entry.getKey().name(), entry.getValue().stream().map(ServerGameSession::toCardView).toList());
                        }
                        return new PlayerView(
                                player.getName(),
                                player.getHandSize(),
                                props,
                                imps,
                                player.getBank().stream().map(ServerGameSession::toCardView).toList(),
                                player.getBoardState().countCompleteSets()
                        );
                    }

                    static CardView toCardView(Card card) {
                        String color = null;
                        String actionType = null;
                        List<String> supportedColors = null;

                        if (card instanceof PropertyCard pc) {
                            color = pc.getPropertyColor().name();
                        } else if (card instanceof WildCard wc) {
                            color = wc.getSupportedColors().iterator().next().name();
                            supportedColors = wc.getSupportedColors().stream().map(Enum::name).toList();
                        } else if (card instanceof com.monopolydeal.domain.card.RentCard rc) {
                            actionType = rc.getActionType().name();
                            supportedColors = rc.getApplicableColors().stream().map(Enum::name).toList();
                        } else if (card instanceof ActionCard ac) {
                            actionType = ac.getActionType().name();
                        }

                        return new CardView(
                                card.getCardId(),
                                card.getName(),
                                card.getType().name(),
                                card.getMonetaryValue(),
                                color,
                                actionType,
                                supportedColors
                        );
                    }

                    // --- Helpers ---

                    private void requireTurn(ServerPlayerConnection sender) {
                        if (game == null) {
                            throw new IllegalStateException("Game not started");
                        }
                        if (!game.getCurrentPlayer().getName().equals(sender.getPlayerName())) {
                            throw new IllegalStateException("It is not your turn");
                        }
                    }

                    private Card findInHand(String cardId) {
                        return findCardInHand(game.getCurrentPlayer(), cardId);
                    }

                    private ActionCard requireActionCard(String cardId) {
                        Card card = findInHand(cardId);
                        if (!(card instanceof ActionCard actionCard)) {
                            throw new IllegalArgumentException("Card is not an action card: " + cardId);
                        }
                        return actionCard;
                    }

                    private static Card findCardInHand(Player player, String cardId) {
                        return player.getHand().stream()
                                .filter(c -> c.getCardId().equals(cardId))
                                .findFirst()
                                .orElseThrow(() -> new IllegalArgumentException(
                                        "Card not found in " + player.getName() + "'s hand: " + cardId));
                    }

                    private static Card findCardOnTable(Player player, String cardId) {
                        return player.getBank().stream()
                                .filter(c -> c.getCardId().equals(cardId))
                                .findFirst()
                                .or(() -> player.getBoardState().getAllProperties().values().stream()
                                        .flatMap(List::stream)
                                        .filter(c -> c.getCardId().equals(cardId))
                                        .findFirst())
                                .orElseThrow(() -> new IllegalArgumentException(
                                        "Card not found on " + player.getName() + "'s table: " + cardId));
                    }

                    private static List<Card> findCardsOnTable(Player player, List<String> cardIds) {
                        return cardIds.stream()
                                .map(id -> findCardOnTable(player, id))
                                .toList();
                    }

                    private static Card findPropertyOnBoard(Player player, String cardId) {
                        return player.getBoardState().getAllProperties().values().stream()
                                .flatMap(List::stream)
                                .filter(c -> c.getCardId().equals(cardId))
                                .findFirst()
                                .orElseThrow(() -> new IllegalArgumentException(
                                        "Property not found on " + player.getName() + "'s board: " + cardId));
                    }

                    private Player findPlayer(String name) {
                        return game.getPlayers().stream()
                                .filter(p -> p.getName().equals(name))
                                .findFirst()
                                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + name));
                    }

                    private void onGameEvent(GameEvent event) {
                        System.out.println("[Game:" + gameId + "] " + event.type() + ": " + event.message());
                        GameEventPayload payload = new GameEventPayload(event.type(), event.message());
                        for (ServerPlayerConnection conn : connections.values()) {
                            conn.send(Message.of(MessageType.GAME_EVENT, payload));
                        }
                    }
                }