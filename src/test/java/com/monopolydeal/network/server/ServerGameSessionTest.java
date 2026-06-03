package com.monopolydeal.network.server;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.RentCard;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.TurnState;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.network.protocol.ReactionResponsePayload;
import org.eclipse.jetty.websocket.api.Session;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServerGameSessionTest {

    @Test
    void shouldDiscardRentAndDoubleRentWhenNetworkReactionCancelsDoubleRent() {
        ServerGameSession session = new ServerGameSession(120, 30);
        ServerPlayerConnection aliceConnection = connection("Alice");
        ServerPlayerConnection bobConnection = connection("Bob");
        session.addConnection(aliceConnection);
        session.addConnection(bobConnection);
        session.startGame();

        Game game = session.getGame();
        game.setTurnState(TurnState.ACTION);
        Player alice = game.getCurrentPlayer();
        Player bob = game.getPlayers().get(1);
        RentCard rentCard = new RentCard("Dark Blue / Green Rent", 1,
                Set.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        ActionCard doubleRentCard = new ActionCard("Double The Rent", 1, ActionType.DOUBLE_RENT);
        ActionCard justSayNoCard = new ActionCard("Just Say No", 4, ActionType.JUST_SAY_NO);
        alice.draw(rentCard);
        alice.draw(doubleRentCard);
        alice.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        bob.draw(justSayNoCard);
        long bobJustSayNoCountBefore = countJustSayNoInHand(bob);

        session.handleDoubleRent(aliceConnection, rentCard.getCardId(), doubleRentCard.getCardId(),
                PropertyColor.DARK_BLUE.name(), bob.getName());
        session.handleReactionResponse(bobConnection, new ReactionResponsePayload(true, justSayNoCard.getCardId()));

        assertFalse(alice.getHand().contains(rentCard));
        assertFalse(alice.getHand().contains(doubleRentCard));
        assertEquals(bobJustSayNoCountBefore - 1, countJustSayNoInHand(bob));
        assertTrue(game.getDiscardPile().contains(rentCard));
        assertTrue(game.getDiscardPile().contains(doubleRentCard));
        assertTrue(game.getDiscardPile().stream()
                .anyMatch(card -> card instanceof ActionCard actionCard
                        && actionCard.getActionType() == ActionType.JUST_SAY_NO));
    }

    private static ServerPlayerConnection connection(String playerName) {
        ServerPlayerConnection connection = new ServerPlayerConnection(noopSession());
        connection.setPlayerName(playerName);
        return connection;
    }

    private static Session noopSession() {
        return (Session) Proxy.newProxyInstance(
                Session.class.getClassLoader(),
                new Class<?>[]{Session.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "isOpen" -> true;
                    case "isSecure" -> false;
                    case "getProtocolVersion" -> "13";
                    default -> null;
                });
    }

    private static long countJustSayNoInHand(Player player) {
        return player.getHand().stream()
                .filter(card -> card instanceof ActionCard actionCard
                        && actionCard.getActionType() == ActionType.JUST_SAY_NO)
                .count();
    }
}
