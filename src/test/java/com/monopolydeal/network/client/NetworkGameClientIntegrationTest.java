package com.monopolydeal.network.client;

import com.monopolydeal.network.protocol.GameStatePayload;
import com.monopolydeal.network.protocol.LobbyUpdatePayload;
import com.monopolydeal.network.server.GameServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetworkGameClientIntegrationTest {

    private GameServer server;
    private int port;

    @BeforeEach
    void setUp() throws Exception {
        port = findFreePort();
        server = new GameServer(port);
        server.start();
    }

    @AfterEach
    void tearDown() throws Exception {
        server.stop();
    }

    @Test
    void shouldJoinAndReceiveLobbyUpdate() throws Exception {
        AtomicReference<LobbyUpdatePayload> lobbyRef = new AtomicReference<>();
        CountDownLatch lobbyLatch = new CountDownLatch(1);

        NetworkGameClient client = new NetworkGameClient(new NetworkGameClient.Listener() {
            @Override
            public void onLobbyUpdate(LobbyUpdatePayload lobby) {
                lobbyRef.set(lobby);
                lobbyLatch.countDown();
            }
        });

        client.connect("localhost", port).join();
        client.send(com.monopolydeal.network.protocol.Message.of(
                com.monopolydeal.network.protocol.MessageType.JOIN_GAME,
                new com.monopolydeal.network.protocol.JoinGamePayload("Alice")));

        assertTrue(lobbyLatch.await(3, TimeUnit.SECONDS), "Should receive lobby update");
        LobbyUpdatePayload lobby = lobbyRef.get();
        assertNotNull(lobby);
        assertTrue(lobby.players().contains("Alice"));
        client.close();
    }

    @Test
    void shouldStartGameAndReceiveGameState() throws Exception {
        AtomicReference<GameStatePayload> stateRef = new AtomicReference<>();
        CountDownLatch gameLatch = new CountDownLatch(1);

        NetworkGameClient client1 = new NetworkGameClient(new NetworkGameClient.Listener() {
            @Override
            public void onGameStarted(GameStatePayload state) {
                stateRef.set(state);
                gameLatch.countDown();
            }
        });
        NetworkGameClient client2 = new NetworkGameClient(new NetworkGameClient.Listener() {
        });

        // Both connect and join
        client1.connect("localhost", port).join();
        client2.connect("localhost", port).join();

        client1.send(com.monopolydeal.network.protocol.Message.of(
                com.monopolydeal.network.protocol.MessageType.JOIN_GAME,
                new com.monopolydeal.network.protocol.JoinGamePayload("Alice")));
        client2.send(com.monopolydeal.network.protocol.Message.of(
                com.monopolydeal.network.protocol.MessageType.JOIN_GAME,
                new com.monopolydeal.network.protocol.JoinGamePayload("Bob")));

        // Give server a moment to process both joins
        Thread.sleep(200);

        // Alice starts the game
        client1.send(com.monopolydeal.network.protocol.Message.of(
                com.monopolydeal.network.protocol.MessageType.ACTION_REQUEST,
                new com.monopolydeal.network.protocol.ActionRequestPayload(
                        "START_GAME", null, null, null, null, null,
                        null, null, null, null, null, null, null, null)));

        assertTrue(gameLatch.await(5, TimeUnit.SECONDS), "Should receive GAME_STARTED");
        GameStatePayload state = stateRef.get();
        assertNotNull(state);
        assertEquals("Alice", state.yourPlayerName());
        assertEquals(5, state.yourHand().size(), "Initial hand should have 5 cards");

        client1.close();
        client2.close();
    }

    @Test
    void shouldReceiveFilteredStatePerClient() throws Exception {
        AtomicReference<GameStatePayload> aliceStateRef = new AtomicReference<>();
        AtomicReference<GameStatePayload> bobStateRef = new AtomicReference<>();
        CountDownLatch aliceLatch = new CountDownLatch(1);
        CountDownLatch bobLatch = new CountDownLatch(1);

        NetworkGameClient alice = new NetworkGameClient(new NetworkGameClient.Listener() {
            @Override
            public void onGameStarted(GameStatePayload state) {
                aliceStateRef.set(state);
                aliceLatch.countDown();
            }
        });
        NetworkGameClient bob = new NetworkGameClient(new NetworkGameClient.Listener() {
            @Override
            public void onGameStarted(GameStatePayload state) {
                bobStateRef.set(state);
                bobLatch.countDown();
            }
        });

        alice.connect("localhost", port).join();
        bob.connect("localhost", port).join();

        alice.send(com.monopolydeal.network.protocol.Message.of(
                com.monopolydeal.network.protocol.MessageType.JOIN_GAME,
                new com.monopolydeal.network.protocol.JoinGamePayload("Alice")));
        bob.send(com.monopolydeal.network.protocol.Message.of(
                com.monopolydeal.network.protocol.MessageType.JOIN_GAME,
                new com.monopolydeal.network.protocol.JoinGamePayload("Bob")));

        Thread.sleep(200);

        alice.send(com.monopolydeal.network.protocol.Message.of(
                com.monopolydeal.network.protocol.MessageType.ACTION_REQUEST,
                new com.monopolydeal.network.protocol.ActionRequestPayload(
                        "START_GAME", null, null, null, null, null,
                        null, null, null, null, null, null, null, null)));

        assertTrue(aliceLatch.await(5, TimeUnit.SECONDS));
        assertTrue(bobLatch.await(5, TimeUnit.SECONDS));

        // Alice sees her own hand
        assertEquals("Alice", aliceStateRef.get().yourPlayerName());
        assertEquals(5, aliceStateRef.get().yourHand().size());
        // Bob sees his own hand
        assertEquals("Bob", bobStateRef.get().yourPlayerName());
        assertEquals(5, bobStateRef.get().yourHand().size());
        // Each sees the other as opponent
        assertEquals(1, aliceStateRef.get().opponents().size());
        assertEquals("Bob", aliceStateRef.get().opponents().get(0).name());
        assertEquals(1, bobStateRef.get().opponents().size());
        assertEquals("Alice", bobStateRef.get().opponents().get(0).name());

        alice.close();
        bob.close();
    }

    @Test
    void shouldConnectViaControllerAndJoinLobby() throws Exception {
        CountDownLatch lobbyLatch = new CountDownLatch(1);

        NetworkGameController controller = new NetworkGameController();
        controller.getClientState().addChangeListener(() -> {
            if (controller.getClientState().getLobbyState() != null) {
                lobbyLatch.countDown();
            }
        });

        CompletableFuture<Void> connected = controller.connect("localhost", port);
        connected.join();
        controller.joinGame("Charlie");

        assertTrue(lobbyLatch.await(3, TimeUnit.SECONDS));
        LobbyUpdatePayload lobby = controller.getClientState().getLobbyState();
        assertNotNull(lobby);
        assertTrue(lobby.players().contains("Charlie"));
        controller.disconnect();
    }

    private static int findFreePort() {
        try (java.net.ServerSocket socket = new java.net.ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (Exception e) {
            return 18080;
        }
    }
}
