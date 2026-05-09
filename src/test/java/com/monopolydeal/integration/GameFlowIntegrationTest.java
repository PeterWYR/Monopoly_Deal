package com.monopolydeal.integration;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.MoneyCard;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.RentCard;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.state.TurnState;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.facade.GameFacade;
import com.monopolydeal.observer.GameEvent;
import com.monopolydeal.observer.GameEventPublisher;
import com.monopolydeal.service.DeckFactory;
import com.monopolydeal.service.TurnManager;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameFlowIntegrationTest {

    @Test
    void shouldPlayIntegratedEngineFlowThroughVictory() {
        List<GameEvent> events = new ArrayList<>();
        GameFacade facade = facade(events);
        Game game = facade.startNewGame(List.of("Alice", "Bob"));
        Player alice = game.getPlayers().getFirst();
        Player bob = game.getPlayers().get(1);

        facade.drawForCurrentPlayer();
        clearHandToBank(alice);

        Card mediterranean = new PropertyCard("Mediterranean Avenue", 1, PropertyColor.BROWN);
        Card baltic = new PropertyCard("Baltic Avenue", 1, PropertyColor.BROWN);
        ActionCard passGo = new ActionCard("Pass Go", 1, ActionType.PASS_GO);
        alice.draw(mediterranean);
        alice.draw(baltic);
        alice.draw(passGo);

        facade.playProperty(mediterranean, PropertyColor.BROWN);
        facade.playProperty(baltic, PropertyColor.BROWN);
        facade.playActionCard(passGo);

        assertEquals(1, alice.getBoardState().countCompleteSets());
        assertEquals(TurnState.DISCARD, game.getTurnState());

        discardDownToSeven(facade, alice);
        facade.endTurn();
        assertEquals(bob, game.getCurrentPlayer());

        facade.drawForCurrentPlayer();
        clearHandToBank(bob);

        Card parkPlace = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        Card boardwalk = new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE);
        ActionCard justSayNo = new ActionCard("Just Say No", 4, ActionType.JUST_SAY_NO);
        bob.draw(parkPlace);
        bob.draw(boardwalk);
        bob.draw(justSayNo);

        facade.playProperty(parkPlace, PropertyColor.DARK_BLUE);
        facade.playProperty(boardwalk, PropertyColor.DARK_BLUE);
        facade.playCardToBank(justSayNo);

        assertEquals(1, bob.getBoardState().countCompleteSets());
        assertEquals(TurnState.DISCARD, game.getTurnState());

        discardDownToSeven(facade, bob);
        facade.endTurn();
        assertEquals(alice, game.getCurrentPlayer());

        facade.drawForCurrentPlayer();
        clearHandToBank(alice);

        RentCard rent = new RentCard("Light Blue / Brown Rent", 1,
                Set.of(PropertyColor.LIGHT_BLUE, PropertyColor.BROWN));
        ActionCard slyDeal = new ActionCard("Sly Deal", 3, ActionType.SLY_DEAL);
        ActionCard dealBreaker = new ActionCard("Deal Breaker", 5, ActionType.DEAL_BREAKER);
        Card bobPayment = new MoneyCard("Money 5M", 5);
        Card electricCompany = new PropertyCard("Electric Company", 2, PropertyColor.UTILITY);
        Card waterWorks = new PropertyCard("Water Works", 2, PropertyColor.UTILITY);
        alice.draw(rent);
        alice.draw(slyDeal);
        alice.draw(dealBreaker);
        bob.receiveBankPayment(bobPayment);
        alice.receivePropertyPayment(electricCompany, PropertyColor.UTILITY);
        bob.receivePropertyPayment(waterWorks, PropertyColor.UTILITY);

        facade.playRent(rent, PropertyColor.BROWN, bob, List.of(bobPayment));
        facade.playSlyDeal(slyDeal, bob, waterWorks, PropertyColor.UTILITY);
        facade.playDealBreaker(dealBreaker, bob, PropertyColor.DARK_BLUE);

        assertTrue(alice.getBank().contains(bobPayment));
        assertTrue(alice.getBoardState().getProperties(PropertyColor.UTILITY).contains(electricCompany));
        assertTrue(alice.getBoardState().getProperties(PropertyColor.UTILITY).contains(waterWorks));
        assertTrue(alice.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(parkPlace));
        assertTrue(alice.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(boardwalk));
        assertTrue(bob.getBoardState().getProperties(PropertyColor.DARK_BLUE).isEmpty());
        assertEquals(GameState.FINISHED, game.getGameState());
        assertEquals(TurnState.GAME_OVER, game.getTurnState());
        assertEquals(alice, game.getWinner());
        assertTrue(events.stream().anyMatch(event -> event.type().equals("GAME_FINISHED")));
        assertFalse(game.getDiscardPile().isEmpty());
    }

    private GameFacade facade(List<GameEvent> events) {
        GameEventPublisher publisher = new GameEventPublisher();
        publisher.subscribe(events::add);
        return new GameFacade(new DeckFactory(), new TurnManager(), publisher);
    }

    private void clearHandToBank(Player player) {
        player.getHand().forEach(player::bank);
    }

    private void discardDownToSeven(GameFacade facade, Player player) {
        while (player.getHandSize() > 7) {
            facade.getGame().setTurnState(TurnState.DISCARD);
            facade.getGame().getDiscardPile().addLast(player.removeFromHand(player.getHand().getFirst()));
        }
    }
}
