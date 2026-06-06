package com.monopolydeal.network.client;

import com.monopolydeal.controller.GameController;
import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.network.protocol.ActionRequestPayload;
import com.monopolydeal.network.protocol.GameEventPayload;
import com.monopolydeal.network.protocol.GameOverPayload;
import com.monopolydeal.network.protocol.GameStatePayload;
import com.monopolydeal.network.protocol.JoinGamePayload;
import com.monopolydeal.network.protocol.LobbyUpdatePayload;
import com.monopolydeal.network.protocol.Message;
import com.monopolydeal.network.protocol.MessageType;
import com.monopolydeal.network.protocol.PaymentRequestPayload;
import com.monopolydeal.network.protocol.PaymentResponsePayload;
import com.monopolydeal.network.protocol.ReactionRequestPayload;
import com.monopolydeal.network.protocol.ReactionResponsePayload;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * The networked implementation of {@link GameController}. To the UI it looks identical to the
 * local controller, but instead of mutating a game in-process it serializes each move into an
 * {@link ActionRequestPayload} and sends it to the server. As {@link NetworkGameClient.Listener}
 * it receives server updates and refreshes the local {@link ClientGameState} mirror that the UI
 * reads. This symmetry is what lets the same UI run both single-machine and online.
 */
public class NetworkGameController implements GameController, NetworkGameClient.Listener {

    private final NetworkGameClient client;
    private final ClientGameState state;
    private volatile Consumer<String> errorHandler;
    private volatile Consumer<ReactionRequestPayload> reactionHandler;
    private volatile Consumer<PaymentRequestPayload> paymentRequestHandler;
    private volatile Consumer<String> eventLogHandler;

    public NetworkGameController() {
        this.state = new ClientGameState();
        this.client = new NetworkGameClient(this);
    }

    // --- Network lifecycle ---

    public CompletableFuture<Void> connect(String host, int port) {
        return client.connect(host, port, null);
    }

    public CompletableFuture<Void> connect(String host, int port, String roomId) {
        return client.connect(host, port, roomId);
    }

    public void joinGame(String playerName) {
        client.send(Message.of(MessageType.JOIN_GAME, new JoinGamePayload(playerName)));
    }

    public void setReady(boolean ready) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                new ActionRequestPayload("SET_READY", null, null, null, null,
                        null, null, null, null, null, null, null, null, null)));
    }

    public void startGame() {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                new ActionRequestPayload("START_GAME", null, null, null, null,
                        null, null, null, null, null, null, null, null, null)));
    }

    public void sendReactionResponse(boolean useJustSayNo, String justSayNoCardId) {
        client.send(Message.of(MessageType.REACTION_RESPONSE,
                new ReactionResponsePayload(useJustSayNo, justSayNoCardId)));
    }

    public void disconnect() {
        client.close();
    }

    public ClientGameState getClientState() {
        return state;
    }

    public void setErrorHandler(Consumer<String> handler) {
        this.errorHandler = handler;
    }

    public void setReactionHandler(Consumer<ReactionRequestPayload> handler) {
        this.reactionHandler = handler;
    }

    public void setPaymentRequestHandler(Consumer<PaymentRequestPayload> handler) {
        this.paymentRequestHandler = handler;
    }

    public void setEventLogHandler(Consumer<String> handler) {
        this.eventLogHandler = handler;
    }

    public void sendPaymentResponse(List<String> selectedCardIds) {
        client.send(Message.of(MessageType.PAYMENT_RESPONSE,
                new PaymentResponsePayload(selectedCardIds)));
    }

    // --- NetworkGameClient.Listener ---

    @Override
    public void onLobbyUpdate(LobbyUpdatePayload lobby) {
        state.onLobbyUpdate(lobby);
    }

    @Override
    public void onGameStarted(GameStatePayload gameState) {
        state.onGameStarted(gameState);
    }

    @Override
    public void onGameStateUpdate(GameStatePayload gameState) {
        state.onGameStateUpdate(gameState);
    }

    @Override
    public void onGameOver(GameOverPayload gameOver) {
        state.onGameOver(gameOver);
    }

    @Override
    public void onReactionRequest(ReactionRequestPayload reaction) {
        Consumer<ReactionRequestPayload> handler = reactionHandler;
        if (handler != null) {
            handler.accept(reaction);
        }
    }

    @Override
    public void onPaymentRequest(PaymentRequestPayload payment) {
        Consumer<PaymentRequestPayload> handler = paymentRequestHandler;
        if (handler != null) {
            handler.accept(payment);
        }
    }

    @Override
    public void onGameEvent(GameEventPayload event) {
        Consumer<String> handler = eventLogHandler;
        if (handler != null) {
            handler.accept(event.message());
        }
    }

    @Override
    public void onError(String message) {
        Consumer<String> handler = errorHandler;
        if (handler != null) {
            handler.accept(message);
        }
    }

    // --- GameController implementation ---

    @Override
    public Game startGame(List<String> playerNames) {
        throw new UnsupportedOperationException(
                "Use connect() + joinGame() + setReady() + startGame() instead");
    }

    @Override
    public Game getGame() {
        GameStatePayload payload = state.getCurrentState();
        if (payload == null) {
            return null;
        }
        return ClientStateMapper.buildGame(payload, state.getGameOver());
    }

    @Override
    public void drawForCurrentPlayer() {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                payload("DRAW")));
    }

    @Override
    public void playCardToBank(Card card) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                payload("BANK_CARD", cardId(card))));
    }

    @Override
    public void playProperty(Card card, PropertyColor color) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                payload("PLAY_PROPERTY", cardId(card), color.name())));
    }

    @Override
    public void playActionCard(ActionCard actionCard) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                payload("PLAY_ACTION", cardId(actionCard))));
    }

    @Override
    public void playHouse(ActionCard houseCard, PropertyColor color) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                payload("PLAY_HOUSE", cardId(houseCard), color.name())));
    }

    @Override
    public void playHotel(ActionCard hotelCard, PropertyColor color) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                payload("PLAY_HOTEL", cardId(hotelCard), color.name())));
    }

    @Override
    public void playDebtCollector(ActionCard actionCard, Player target, List<Card> paymentCards) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
        payload("DEBT_COLLECTOR", cardId(actionCard), target.getName(), null)));
    }

    @Override
    public void playSlyDeal(ActionCard actionCard, Player target, Card stolenProperty, PropertyColor destinationColor) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                payload("SLY_DEAL", cardId(actionCard), target.getName(), null,
                        destinationColor.name(), cardId(stolenProperty))));
    }

    @Override
    public void playForcedDeal(ActionCard actionCard, Player target,
                               Card currentPlayerProperty, PropertyColor targetDestinationColor,
                               Card targetProperty, PropertyColor currentPlayerDestinationColor) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                new ActionRequestPayload("FORCED_DEAL", cardId(actionCard), target.getName(),
                        null, null, cardId(targetProperty),
                        cardId(currentPlayerProperty), targetDestinationColor.name(),
                        currentPlayerDestinationColor.name(), null, null,
                        null, null, null)));
    }

    @Override
    public void playDealBreaker(ActionCard actionCard, Player target, PropertyColor color) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                payload("DEAL_BREAKER", cardId(actionCard), target.getName(), color.name())));
    }

    @Override
    public void playJustSayNo(ActionCard canceledActionCard, Player responder, ActionCard justSayNoCard) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                new ActionRequestPayload("PLAY_JUST_SAY_NO", cardId(justSayNoCard), responder.getName(),
                        null, null, cardId(canceledActionCard),
                        null, null, null, null, null,
                        null, null, null)));
    }

    @Override
    public void playDoubleRentWithJustSayNo(ActionCard rentCard, ActionCard doubleRentCard,
                                            Player responder, ActionCard justSayNoCard) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                new ActionRequestPayload("PLAY_DOUBLE_RENT_SAY_NO", cardId(justSayNoCard), responder.getName(),
                        null, null, null,
                        null, null, null, null, null,
                        cardId(rentCard), cardId(doubleRentCard), null)));
    }

    @Override
    public void playRent(ActionCard rentCard, PropertyColor color, Player target, List<Card> paymentCards) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
        payload("RENT", cardId(rentCard), target.getName(), color.name())));
    }

    @Override
    public void playDoubleRent(ActionCard rentCard, ActionCard doubleRentCard,
                               PropertyColor color, Player target, List<Card> paymentCards) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                new ActionRequestPayload("DOUBLE_RENT", cardId(rentCard), target.getName(), color.name(),
                        null, null,
                        null, null, null, null, null,
                        cardId(rentCard), cardId(doubleRentCard), null)));
    }

    @Override
    public void playBirthday(ActionCard actionCard, Map<Player, List<Card>> paymentsByPlayer) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
        payload("BIRTHDAY", cardId(actionCard))));
    }

    @Override
    public void endTurn() {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                payload("END_TURN")));
    }

    @Override
    public void discardCard(Card card) {
        client.send(Message.of(MessageType.ACTION_REQUEST,
                payload("DISCARD", cardId(card))));
    }

    // --- Payload builders ---

    private static String cardId(Card card) {
        return card != null ? card.getCardId() : null;
    }

    private static ActionRequestPayload payload(String actionType) {
        return new ActionRequestPayload(actionType, null, null, null, null, null,
                null, null, null, null, null, null, null, null);
    }

    private static ActionRequestPayload payload(String actionType, String cardId) {
        return new ActionRequestPayload(actionType, cardId, null, null, null, null,
                null, null, null, null, null, null, null, null);
    }

    private static ActionRequestPayload payload(String actionType, String cardId, String propertyColor) {
        return new ActionRequestPayload(actionType, cardId, null, propertyColor, null, null,
                null, null, null, null, null, null, null, null);
    }

    private static ActionRequestPayload payload(String actionType, String cardId, String targetPlayerName,
                                                String propertyColor) {
        return new ActionRequestPayload(actionType, cardId, targetPlayerName, propertyColor, null, null,
                null, null, null, null, null, null, null, null);
    }

    private static ActionRequestPayload payload(String actionType, String cardId, String targetPlayerName,
                                                String propertyColor, String destinationColor,
                                                String targetPropertyCardId) {
        return new ActionRequestPayload(actionType, cardId, targetPlayerName, propertyColor, destinationColor,
                targetPropertyCardId, null, null, null, null, null, null, null, null);
    }

    private static ActionRequestPayload payload(String actionType, String cardId, String targetPlayerName,
                                                String propertyColor, String destinationColor,
                                                String targetPropertyCardId, List<String> paymentCardIds,
                                                Map<String, List<String>> paymentsByPlayer) {
        return new ActionRequestPayload(actionType, cardId, targetPlayerName, propertyColor, destinationColor,
                targetPropertyCardId, null, null, null, paymentCardIds, paymentsByPlayer,
                null, null, null);
    }
}