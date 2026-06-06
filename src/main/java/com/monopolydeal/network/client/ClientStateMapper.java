package com.monopolydeal.network.client;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.Deck;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.state.TurnState;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.network.protocol.CardView;
import com.monopolydeal.network.protocol.GameOverPayload;
import com.monopolydeal.network.protocol.GameStatePayload;
import com.monopolydeal.network.protocol.PlayerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Rebuilds a domain {@link Game} from the server's {@link GameStatePayload} so the existing UI and
 * rendering code can be reused unchanged on the client. It reconstructs each player's bank,
 * properties and improvements from the redacted views, then replays {@code moveToNextPlayer} and
 * the action counter to bring the local Game to the same turn/phase the server reports. The
 * rebuilt game is a read-only mirror for display — the server remains the source of truth.
 */
final class ClientStateMapper {

    private ClientStateMapper() {
    }

    static Game buildGame(GameStatePayload payload, GameOverPayload gameOver) {
        Player you = buildPlayer(payload.yourPlayer(), payload.yourHand());
        List<Player> opponents = new ArrayList<>();
        for (PlayerView opponentView : payload.opponents()) {
            opponents.add(buildPlayer(opponentView, List.of()));
        }

        List<Player> allPlayers = new ArrayList<>();
        allPlayers.add(you);
        allPlayers.addAll(opponents);

        Game game = new Game(allPlayers, new Deck(List.of()));
        GameState gameState = GameState.valueOf(payload.gameState());
        game.setGameState(gameState);
        game.setTurnState(TurnState.valueOf(payload.turnState()));

        if (gameOver != null) {
            Player winner = resolveWinner(allPlayers, gameOver.winnerName());
            if (winner != null) {
                game.finish(winner);
            }
        }

        // Advance to correct current player
        for (int i = 0; i < allPlayers.size(); i++) {
            if (allPlayers.get(i).getName().equals(payload.currentPlayerName())) {
                while (!game.getCurrentPlayer().getName().equals(payload.currentPlayerName())) {
                    game.moveToNextPlayer();
                    game.setTurnState(TurnState.valueOf(payload.turnState()));
                }
                break;
            }
        }

        // Restore actions played
        while (game.getActionsPlayedThisTurn() < payload.actionsPlayed()) {
            game.incrementActionsPlayedThisTurn();
        }

        return game;
    }

    private static Player resolveWinner(List<Player> players, String winnerName) {
        if (winnerName == null) {
            return null;
        }
        for (Player p : players) {
            if (p.getName().equals(winnerName)) {
                return p;
            }
        }
        return null;
    }

    private static Player buildPlayer(PlayerView view, List<CardView> handViews) {
        ClientPlayer player = new ClientPlayer(view.name());

        for (CardView cardView : handViews) {
            player.adaptDraw(ClientCards.toCard(cardView));
        }

        for (CardView cardView : view.bank()) {
            player.adaptReceiveBankPayment(ClientCards.toCard(cardView));
        }

        for (Map.Entry<String, List<CardView>> entry : view.properties().entrySet()) {
            PropertyColor color = PropertyColor.valueOf(entry.getKey());
            for (CardView cardView : entry.getValue()) {
                player.adaptReceivePropertyPayment(ClientCards.toCard(cardView), color);
            }
        }

        for (Map.Entry<String, List<CardView>> entry : view.improvements().entrySet()) {
            PropertyColor color = PropertyColor.valueOf(entry.getKey());
            for (CardView cardView : entry.getValue()) {
                Card card = ClientCards.toCard(cardView);
                if (card instanceof com.monopolydeal.domain.card.ActionCard ac) {
                    player.adaptPlayImprovement(ac, color);
                }
            }
        }

        return player;
    }

    private static final class ClientPlayer extends Player {

        ClientPlayer(String name) {
            super(name);
        }

        void adaptDraw(Card card) {
            super.draw(card);
        }

        void adaptReceiveBankPayment(Card card) {
            super.receiveBankPayment(card);
        }

        void adaptReceivePropertyPayment(Card card, PropertyColor color) {
            super.receivePropertyPayment(card, color);
        }

        void adaptPlayImprovement(com.monopolydeal.domain.card.ActionCard improvement, PropertyColor color) {
            getBoardState().addImprovement(color, improvement);
        }
    }
}