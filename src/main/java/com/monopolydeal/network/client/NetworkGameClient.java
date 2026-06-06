package com.monopolydeal.network.client;

import com.monopolydeal.network.protocol.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Low-level WebSocket client: owns the connection to the server, sends encoded {@link Message}s,
 * and decodes incoming ones, dispatching each to a typed callback on its {@link Listener}. It
 * deals only with transport concerns — connecting, a periodic ping heartbeat to keep the socket
 * alive, reassembling fragmented text frames, and clean shutdown. Game meaning is added a layer
 * up in {@link NetworkGameController}, which implements the Listener.
 */
public class NetworkGameClient {

    private final HttpClient httpClient;
    private volatile WebSocket webSocket;
    private final Listener listener;
    private final MessageBuffer buffer = new MessageBuffer();
    private final ScheduledExecutorService heartbeatScheduler =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "ws-heartbeat");
                t.setDaemon(true);
                return t;
            });
    private volatile ScheduledFuture<?> heartbeatFuture;

    public NetworkGameClient(Listener listener) {
        this.httpClient = HttpClient.newHttpClient();
        this.listener = listener;
    }

    public CompletableFuture<Void> connect(String host, int port) {
        return connect(host, port, null);
    }

    public CompletableFuture<Void> connect(String host, int port, String roomId) {
        String path = roomId != null && !roomId.isBlank()
                ? "/?" + roomId
                : "/";
        URI uri = URI.create("ws://" + host + ":" + port + path);
        return httpClient.newWebSocketBuilder()
                .buildAsync(uri, new WebSocketListener())
                .thenAccept(ws -> {
                    this.webSocket = ws;
                    startHeartbeat();
                    listener.onConnected();
                });
    }

    public void send(Message message) {
        WebSocket ws = this.webSocket;
        if (ws == null) {
            throw new IllegalStateException("Not connected");
        }
        ws.sendText(MessageCodec.encode(message), true);
    }

    public void close() {
        stopHeartbeat();
        WebSocket ws = this.webSocket;
        if (ws != null) {
            ws.sendClose(WebSocket.NORMAL_CLOSURE, "");
        }
    }

    public boolean isConnected() {
        WebSocket ws = this.webSocket;
        return ws != null && !ws.isOutputClosed() && !ws.isInputClosed();
    }

    private void startHeartbeat() {
        heartbeatFuture = heartbeatScheduler.scheduleAtFixedRate(() -> {
            WebSocket ws = this.webSocket;
            if (ws != null && !ws.isOutputClosed()) {
                ws.sendPing(ByteBuffer.allocate(0));
            }
        }, 25, 25, TimeUnit.SECONDS);
    }

    private void stopHeartbeat() {
        ScheduledFuture<?> f = heartbeatFuture;
        if (f != null) {
            f.cancel(false);
            heartbeatFuture = null;
        }
    }

    /** Callbacks for each decoded server message; implemented by the controller. Defaults are no-ops. */
    public interface Listener {
        default void onConnected() {}
        default void onDisconnected() {}
        default void onLobbyUpdate(LobbyUpdatePayload lobby) {}
        default void onGameStarted(GameStatePayload state) {}
        default void onGameStateUpdate(GameStatePayload state) {}
        default void onGameOver(GameOverPayload gameOver) {}
        default void onReactionRequest(ReactionRequestPayload reaction) {}
        default void onPaymentRequest(PaymentRequestPayload payment) {}
        default void onGameEvent(GameEventPayload event) {}
        default void onError(String message) {}
    }

    private class WebSocketListener implements WebSocket.Listener {
        private final StringBuilder textBuffer = new StringBuilder();

        @Override
        public void onOpen(WebSocket webSocket) {
            webSocket.request(Long.MAX_VALUE);
            WebSocket.Listener.super.onOpen(webSocket);
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            textBuffer.append(data);
            if (last) {
                String text = textBuffer.toString();
                textBuffer.setLength(0);
                try {
                    Message msg = MessageCodec.decode(text);
                    dispatch(msg);
                } catch (Exception e) {
                    listener.onError("Failed to decode message: " + e.getMessage());
                }
            }
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            stopHeartbeat();
            listener.onDisconnected();
            return null;
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            listener.onError(error != null ? error.getMessage() : "Unknown error");
        }

        private void dispatch(Message msg) {
            switch (msg.type()) {
                case LOBBY_UPDATE -> listener.onLobbyUpdate(msg.payloadAs(LobbyUpdatePayload.class));
                case GAME_STARTED -> listener.onGameStarted(msg.payloadAs(GameStatePayload.class));
                case GAME_STATE_UPDATE -> listener.onGameStateUpdate(msg.payloadAs(GameStatePayload.class));
                case GAME_OVER -> listener.onGameOver(msg.payloadAs(GameOverPayload.class));
                case REACTION_REQUEST -> listener.onReactionRequest(msg.payloadAs(ReactionRequestPayload.class));
                case PAYMENT_REQUEST -> listener.onPaymentRequest(msg.payloadAs(PaymentRequestPayload.class));
                case GAME_EVENT -> listener.onGameEvent(msg.payloadAs(GameEventPayload.class));
                case ERROR -> {
                    var payload = msg.payloadAs(com.monopolydeal.network.protocol.ErrorPayload.class);
                    listener.onError(payload.message());
                }
                default -> {}
            }
        }
    }

    private static class MessageBuffer {
        // reserved for future flow-control / queued sends
    }
}