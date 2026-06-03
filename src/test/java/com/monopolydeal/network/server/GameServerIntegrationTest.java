package com.monopolydeal.network.server;

import com.monopolydeal.network.protocol.ActionRequestPayload;
import com.monopolydeal.network.protocol.GameStatePayload;
import com.monopolydeal.network.protocol.JoinGamePayload;
import com.monopolydeal.network.protocol.LobbyUpdatePayload;
import com.monopolydeal.network.protocol.Message;
import com.monopolydeal.network.protocol.MessageCodec;
import com.monopolydeal.network.protocol.MessageType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameServerIntegrationTest {
    private GameServer server;
    private int port;
    private HttpClient httpClient;

    @BeforeEach
    void setUp() throws Exception {
        port = findFreePort();
        server = new GameServer(port);
        server.start();
        httpClient = HttpClient.newHttpClient();
    }

    @AfterEach
    void tearDown() throws Exception {
        server.stop();
    }

    @Test
    void shouldAcceptConnectionAndBroadcastLobbyOnJoin() throws Exception {
        MessageCollector collector = new MessageCollector();
        WebSocket client = connect(collector);
        sendJoin(client, "Alice");

        Message msg = collector.awaitType(MessageType.LOBBY_UPDATE, 3, TimeUnit.SECONDS);
        assertNotNull(msg, "Should receive lobby update");
        LobbyUpdatePayload lobby = msg.payloadAs(LobbyUpdatePayload.class);
        assertTrue(lobby.players().contains("Alice"));
        client.abort();
    }

    @Test
    void shouldNotifyBothPlayersInLobby() throws Exception {
        MessageCollector c1 = new MessageCollector();
        MessageCollector c2 = new MessageCollector();

        WebSocket client1 = connect(c1);
        WebSocket client2 = connect(c2);

        sendJoin(client1, "Alice");
        sendJoin(client2, "Bob");

        Message msg1 = c1.awaitType(MessageType.LOBBY_UPDATE, 3, TimeUnit.SECONDS);
        assertNotNull(msg1, "Client 1 should receive a message");

        Message msg2 = c2.awaitType(MessageType.LOBBY_UPDATE, 3, TimeUnit.SECONDS);
        assertNotNull(msg2, "Client 2 should receive a message");
        client1.abort();
        client2.abort();
    }

    @Test
    void shouldStartGameWithTwoReadyPlayers() throws Exception {
        MessageCollector c1 = new MessageCollector();
        MessageCollector c2 = new MessageCollector();

        WebSocket client1 = connect(c1);
        WebSocket client2 = connect(c2);

        sendJoin(client1, "Alice");
        sendJoin(client2, "Bob");

        // Wait for lobby updates to arrive on both clients, then drain stragglers
        assertNotNull(c1.awaitType(MessageType.LOBBY_UPDATE, 3, TimeUnit.SECONDS), "Client 1 should get lobby update");
        assertNotNull(c2.awaitType(MessageType.LOBBY_UPDATE, 3, TimeUnit.SECONDS), "Client 2 should get lobby update");
        Thread.sleep(200);
        c1.drainAll();
        c2.drainAll();

        // Send start game
        sendAction(client1, "START_GAME");

        // Wait for GAME_STARTED
        Message msg = c1.awaitType(MessageType.GAME_STARTED, 5, TimeUnit.SECONDS);
        assertNotNull(msg, "Should receive GAME_STARTED. Messages so far: " + c1.allMessages());
        assertEquals(MessageType.GAME_STARTED, msg.type());
    }

    @Test
    void shouldReceiveFilteredGameStateOnStart() throws Exception {
        MessageCollector c1 = new MessageCollector();
        MessageCollector c2 = new MessageCollector();

        WebSocket client1 = connect(c1);
        WebSocket client2 = connect(c2);

        sendJoin(client1, "Alice");
        sendJoin(client2, "Bob");

        // Wait for lobby updates to arrive on both clients, then drain stragglers
        assertNotNull(c1.awaitType(MessageType.LOBBY_UPDATE, 3, TimeUnit.SECONDS), "Client 1 should get lobby update");
        assertNotNull(c2.awaitType(MessageType.LOBBY_UPDATE, 3, TimeUnit.SECONDS), "Client 2 should get lobby update");
        Thread.sleep(200);
        c1.drainAll();
        c2.drainAll();

        sendAction(client1, "START_GAME");

        Message started = c1.awaitType(MessageType.GAME_STARTED, 5, TimeUnit.SECONDS);
        assertNotNull(started, "Should receive GAME_STARTED");
        GameStatePayload state = started.payloadAs(GameStatePayload.class);
        assertEquals("Alice", state.yourPlayerName());
        assertEquals(5, state.yourHand().size(), "Initial hand should have 5 cards");
        client1.abort();
        client2.abort();
    }

    private WebSocket connect(MessageCollector collector) {
        return httpClient.newWebSocketBuilder()
                .buildAsync(URI.create("ws://localhost:" + port + "/game"), collector)
                .join();
    }

    private void sendJoin(WebSocket client, String playerName) {
        Message msg = Message.of(MessageType.JOIN_GAME, new JoinGamePayload(playerName));
        client.sendText(MessageCodec.encode(msg), true).join();
    }

    private void sendAction(WebSocket client, String actionType) {
        ActionRequestPayload payload = new ActionRequestPayload(
                actionType, null, null, null, null, null, null, null,
                null, null, null, null, null, null);
        Message msg = Message.of(MessageType.ACTION_REQUEST, payload);
        client.sendText(MessageCodec.encode(msg), true).join();
    }

    private static int findFreePort() {
        try (java.net.ServerSocket socket = new java.net.ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (Exception e) {
            return 18080;
        }
    }

    private static class MessageCollector implements WebSocket.Listener {
        private final List<Message> messages = new ArrayList<>();
        private final StringBuilder buffer = new StringBuilder();

        void drainAll() {
            synchronized (messages) {
                messages.clear();
            }
        }

        List<String> allMessages() {
            synchronized (messages) {
                return messages.stream().map(m -> m.type().name()).toList();
            }
        }

        Message awaitType(MessageType type, int timeout, TimeUnit unit) throws InterruptedException {
            long deadline = System.nanoTime() + unit.toNanos(timeout);
            while (true) {
                synchronized (messages) {
                    for (Message message : messages) {
                        if (message.type() == type) {
                            return message;
                        }
                    }
                }
                if (System.nanoTime() >= deadline) {
                    return null;
                }
                Thread.sleep(50);
            }
        }

        @Override
        public void onOpen(WebSocket webSocket) {
            webSocket.request(Long.MAX_VALUE);
            WebSocket.Listener.super.onOpen(webSocket);
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                String text = buffer.toString();
                try {
                    Message msg = MessageCodec.decode(text);
                    synchronized (messages) {
                        messages.add(msg);
                    }
                } catch (Exception e) {
                    System.err.println("Failed to decode: " + text + " -- " + e.getMessage());
                }
                buffer.setLength(0);
            }
            return null;
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            System.err.println("WebSocket error: " + (error != null ? error.getMessage() : "null"));
        }

        @Override
        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            return null;
        }
    }
}
