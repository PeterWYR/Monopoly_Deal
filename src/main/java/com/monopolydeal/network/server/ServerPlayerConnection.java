package com.monopolydeal.network.server;

import com.monopolydeal.network.protocol.Message;
import com.monopolydeal.network.protocol.MessageCodec;
import org.eclipse.jetty.websocket.api.Callback;
import org.eclipse.jetty.websocket.api.Session;

import java.util.Objects;

/**
 * Server-side handle for one connected player: wraps the raw WebSocket {@link Session} and the
 * lobby state attached to it (player name, room, ready flag). Provides a simple {@link #send}
 * that encodes and pushes a {@link Message} to that one client.
 */
public class ServerPlayerConnection {
    private final Session session;
    private String playerName;
    private String gameId;
    private boolean ready;

    public ServerPlayerConnection(Session session) {
        this.session = Objects.requireNonNull(session, "session");
    }

    public Session getSession() {
        return session;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public boolean isReady() {
        return ready;
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }

    public void send(Message message) {
        session.sendText(MessageCodec.encode(message), Callback.NOOP);
    }

    public void close() {
        try {
            session.close();
        } catch (Exception ignored) {
        }
    }
}
