package com.monopolydeal.network.server;

import com.monopolydeal.network.protocol.ActionRequestPayload;
import com.monopolydeal.network.protocol.ErrorPayload;
import com.monopolydeal.network.protocol.JoinGamePayload;
import com.monopolydeal.network.protocol.Message;
import com.monopolydeal.network.protocol.MessageCodec;
import com.monopolydeal.network.protocol.MessageType;
import com.monopolydeal.network.protocol.PaymentResponsePayload;
import com.monopolydeal.network.protocol.ReactionResponsePayload;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketClose;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketError;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketMessage;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketOpen;
import org.eclipse.jetty.websocket.api.annotations.WebSocket;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The WebSocket endpoint for a single room: Jetty calls the {@code @OnWebSocket*} methods as
 * clients connect, send messages, and disconnect. Its job is purely transport + routing — it
 * decodes each incoming {@link Message} and dispatches it (by message type, then action name) to
 * the matching handler on {@link ServerGameSession}, which holds the actual game and rules.
 */
@WebSocket
public class GameWebSocket {
    private final ServerGameSession session;
    private final Runnable onEmpty;
    private final Map<Session, ServerPlayerConnection> connections = new ConcurrentHashMap<>();

    public GameWebSocket(ServerGameSession session, Runnable onEmpty) {
        this.session = session;
        this.onEmpty = onEmpty;
    }

    @OnWebSocketOpen
    public void onOpen(Session wsSession) {

        ServerPlayerConnection conn = new ServerPlayerConnection(wsSession);
        connections.put(wsSession, conn);
        System.out.println("Client connected: " + wsSession.getRemoteSocketAddress()
                + " to room " + session.getGameId());
    }

    @OnWebSocketMessage
    public void onMessage(Session wsSession, String text) {
        ServerPlayerConnection conn = connections.get(wsSession);
        if (conn == null) {
            return;
        }
        try {
            Message message = MessageCodec.decode(text);
            handleMessage(conn, message);
        } catch (Exception e) {
            conn.send(Message.of(MessageType.ERROR, new ErrorPayload(e.getMessage())));
        }
    }

    @OnWebSocketClose
    public void onClose(Session wsSession, int statusCode, String reason) {
        ServerPlayerConnection conn = connections.remove(wsSession);
        if (conn != null && conn.getPlayerName() != null) {
            session.removeConnection(conn);
            System.out.println(conn.getPlayerName() + " disconnected from room " + session.getGameId());
        }
        onEmpty.run();
    }

    @OnWebSocketError
    public void onError(Session wsSession, Throwable error) {
        System.err.println("WebSocket error: " + error.getMessage());
    }

    private void handleMessage(ServerPlayerConnection conn, Message message) {
        switch (message.type()) {
            case JOIN_GAME -> {
                JoinGamePayload payload = message.payloadAs(JoinGamePayload.class);
                conn.setPlayerName(payload.playerName());
                conn.setReady(true);
                session.addConnection(conn);
                System.out.println(payload.playerName() + " joined game " + session.getGameId());
            }
            case ACTION_REQUEST -> {
                ActionRequestPayload payload = message.payloadAs(ActionRequestPayload.class);
                handleAction(conn, payload);
            }
            case REACTION_RESPONSE -> {
                ReactionResponsePayload payload = message.payloadAs(ReactionResponsePayload.class);
                session.handleReactionResponse(conn, payload);
            }
            case PAYMENT_RESPONSE -> {
                PaymentResponsePayload payload = message.payloadAs(PaymentResponsePayload.class);
                session.handlePaymentResponse(conn, payload);
            }
            default -> conn.send(Message.of(MessageType.ERROR,
                    new ErrorPayload("Unexpected message type: " + message.type())));
        }
    }

    // Fans an ACTION_REQUEST out to the right game operation based on its action name. These
    // names mirror the moves on GameController; the session translates them into facade calls.
    private void handleAction(ServerPlayerConnection conn, ActionRequestPayload payload) {
        String action = payload.actionType();
        switch (action) {
            case "DRAW" -> session.handleDraw(conn);
            case "BANK_CARD" -> session.handleBankCard(conn, payload.cardId());
            case "PLAY_PROPERTY" -> session.handleProperty(conn, payload.cardId(), payload.propertyColor());
            case "PLAY_ACTION" -> session.handleSimpleAction(conn, payload.cardId());
            case "PLAY_HOUSE" -> session.handleHouse(conn, payload.cardId(), payload.propertyColor());
            case "PLAY_HOTEL" -> session.handleHotel(conn, payload.cardId(), payload.propertyColor());
            case "END_TURN" -> session.handleEndTurn(conn);
            case "DISCARD" -> session.handleDiscard(conn, payload.cardId());
            case "START_GAME" -> {
                if (session.allReady()) {
                    session.startGame();
                } else {
                    conn.send(Message.of(MessageType.ERROR,
                            new ErrorPayload("Not all players are ready")));
                }
            }
            case "SET_READY" -> session.setReady(conn, true);
            case "DEBT_COLLECTOR" -> session.handleDebtCollector(conn,
            payload.cardId(), payload.targetPlayerName());
            case "BIRTHDAY" -> session.handleBirthday(conn, payload.cardId());
            case "RENT" -> session.handleRent(conn,
            payload.cardId(), payload.propertyColor(), payload.targetPlayerName());
            case "DOUBLE_RENT" -> session.handleDoubleRent(conn,
                    payload.rentCardId(), payload.doubleRentCardId(),
            payload.propertyColor(), payload.targetPlayerName());
            case "SLY_DEAL" -> session.handleSlyDeal(conn,
                    payload.cardId(), payload.targetPlayerName(),
                    payload.targetPropertyCardId(), payload.destinationColor());
            case "FORCED_DEAL" -> session.handleForcedDeal(conn,
                    payload.cardId(), payload.targetPlayerName(),
                    payload.currentPlayerPropertyCardId(), payload.targetDestinationColor(),
                    payload.targetPropertyCardId(), payload.currentPlayerDestinationColor());
            case "DEAL_BREAKER" -> session.handleDealBreaker(conn,
                    payload.cardId(), payload.targetPlayerName(), payload.propertyColor());
            case "PLAY_JUST_SAY_NO" -> session.handlePlayJustSayNo(conn,
                    payload.cardId(), payload.targetPlayerName(), payload.targetPropertyCardId());
            case "PLAY_DOUBLE_RENT_SAY_NO" -> session.handlePlayDoubleRentSayNo(conn,
                    payload.cardId(), payload.targetPlayerName(),
                    payload.rentCardId(), payload.doubleRentCardId());
            default -> conn.send(Message.of(MessageType.ERROR,
                    new ErrorPayload("Unknown action: " + action)));
        }
    }
}