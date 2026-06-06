package com.monopolydeal.network.client;

import com.monopolydeal.network.protocol.CardView;
import com.monopolydeal.network.protocol.GameOverPayload;
import com.monopolydeal.network.protocol.GameStatePayload;
import com.monopolydeal.network.protocol.LobbyUpdatePayload;
import com.monopolydeal.network.protocol.PlayerView;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Holds the latest snapshot the client has received from the server (lobby, game state, game over)
 * and notifies registered listeners whenever it changes, so the UI can re-render. Fields are
 * {@code volatile} because network callbacks and the UI thread access them concurrently. This is a
 * passive cache — it never changes the game itself, only reflects what the server last sent.
 */
public class ClientGameState {

    private volatile String myPlayerName;
    private volatile GameStatePayload currentState;
    private volatile LobbyUpdatePayload lobbyState;
    private volatile GameOverPayload gameOver;
    private final List<Runnable> changeListeners = new CopyOnWriteArrayList<>();

    public void onLobbyUpdate(LobbyUpdatePayload lobby) {
        this.lobbyState = lobby;
        fireChange();
    }

    public void onGameStarted(GameStatePayload state) {
        this.myPlayerName = state.yourPlayerName();
        this.currentState = state;
        fireChange();
    }

    public void onGameStateUpdate(GameStatePayload state) {
        this.currentState = state;
        fireChange();
    }

    public void onGameOver(GameOverPayload gameOver) {
        this.gameOver = gameOver;
        fireChange();
    }

    public void addChangeListener(Runnable listener) {
        changeListeners.add(listener);
    }

    private void fireChange() {
        for (Runnable listener : changeListeners) {
            try {
                listener.run();
            } catch (Exception ignored) {
            }
        }
    }

    public String getMyPlayerName() {
        return myPlayerName;
    }

    public GameStatePayload getCurrentState() {
        return currentState;
    }

    public LobbyUpdatePayload getLobbyState() {
        return lobbyState;
    }

    public GameOverPayload getGameOver() {
        return gameOver;
    }

    public boolean isInGame() {
        return currentState != null && gameOver == null;
    }

    public CardView findCard(String cardId) {
        if (currentState == null) return null;
        for (CardView c : currentState.yourHand()) {
            if (c.cardId().equals(cardId)) return c;
        }
        if (currentState.yourBank() != null) {
            for (CardView c : currentState.yourBank()) {
                if (c.cardId().equals(cardId)) return c;
            }
        }
        return null;
    }

    public PlayerView findPlayer(String name) {
        if (currentState == null) return null;
        if (currentState.yourPlayer() != null && currentState.yourPlayer().name().equals(name)) {
            return currentState.yourPlayer();
        }
        for (PlayerView p : currentState.opponents()) {
            if (p.name().equals(name)) return p;
        }
        return null;
    }

    public List<PlayerView> getAllPlayers() {
        if (currentState == null) return List.of();
        var list = new java.util.ArrayList<PlayerView>();
        list.add(currentState.yourPlayer());
        list.addAll(currentState.opponents());
        return list;
    }

    public List<String> getLobbyPlayerNames() {
        if (lobbyState == null) return List.of();
        return lobbyState.players();
    }

    public Map<String, Boolean> getLobbyReadyStatus() {
        if (lobbyState == null) return Map.of();
        return lobbyState.readyStatus();
    }
}
