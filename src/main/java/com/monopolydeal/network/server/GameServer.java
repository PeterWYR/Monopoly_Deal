package com.monopolydeal.network.server;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.websocket.server.WebSocketUpgradeHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GameServer {
    private final int port;
    private final Map<String, ServerGameSession> sessions = new ConcurrentHashMap<>();
    private Server server;

    public GameServer(int port) {
        this.port = port;
    }

    public void start() throws Exception {
        server = new Server();
        ServerConnector connector = new ServerConnector(server);
        connector.setPort(port);
        server.addConnector(connector);

        WebSocketUpgradeHandler wsHandler = WebSocketUpgradeHandler.from(server, container -> {
            container.addMapping("/", (upgradeRequest, upgradeResponse, callback) -> {
                String query = upgradeRequest.getHttpURI().getQuery();
                final String roomId = (query == null || query.isBlank()) ? "default" : query;
                ServerGameSession session = sessions.computeIfAbsent(roomId, k -> new ServerGameSession());
                return new GameWebSocket(session, () -> cleanupSession(roomId, session));
            });
        });

        server.setHandler(wsHandler);
        server.start();
        System.out.println("Monopoly Deal server started on port " + port);
        System.out.println("WebSocket endpoint: ws://localhost:" + port + "/");
    }

    private void cleanupSession(String roomId, ServerGameSession session) {
        if (session.playerCount() == 0) {
            session.shutdown();
            sessions.remove(roomId);
            System.out.println("Room '" + roomId + "' cleaned up (no players remaining)");
        }
    }

    public void stop() throws Exception {
        for (ServerGameSession session : sessions.values()) {
            session.shutdown();
        }
        sessions.clear();
        if (server != null) {
            server.stop();
        }
    }

    public int getPort() {
        return port;
    }

    public Server getServer() {
        return server;
    }
}
