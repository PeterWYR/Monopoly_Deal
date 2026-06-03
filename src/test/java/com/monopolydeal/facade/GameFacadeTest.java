package com.monopolydeal.facade;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.MoneyCard;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.RentCard;
import com.monopolydeal.domain.card.WildCard;
import com.monopolydeal.domain.card.WildRentCard;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.state.GameState;
import com.monopolydeal.domain.state.TurnState;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.observer.GameEvent;
import com.monopolydeal.observer.GameEventPublisher;
import com.monopolydeal.service.DeckFactory;
import com.monopolydeal.service.TurnManager;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameFacadeTest {

    @Test
    void shouldPlayMoneyCardToBankAndConsumeOneAction() {
        List<GameEvent> events = new ArrayList<>();
        GameFacade facade = facade(events);
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Card money = new MoneyCard("Test Money 2M", 2);
        currentPlayer.draw(money);

        facade.playCardToBank(money);

        assertFalse(currentPlayer.getHand().contains(money));
        assertTrue(currentPlayer.getBank().contains(money));
        assertEquals(1, game.getActionsPlayedThisTurn());
        assertTrue(events.stream().anyMatch(event -> event.type().equals("CARD_BANKED")));
    }

    @Test
    void shouldPlayActionCardToBankAndConsumeOneAction() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Card action = new ActionCard("Pass Go", 1, ActionType.PASS_GO);
        currentPlayer.draw(action);

        facade.playCardToBank(action);

        assertFalse(currentPlayer.getHand().contains(action));
        assertTrue(currentPlayer.getBank().contains(action));
        assertEquals(1, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectPropertyCardToBankWithoutConsumingAction() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Card property = new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE);
        currentPlayer.draw(property);

        assertThrows(IllegalArgumentException.class, () -> facade.playCardToBank(property));

        assertTrue(currentPlayer.getHand().contains(property));
        assertFalse(currentPlayer.getBank().contains(property));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldPlayPropertyCardToMatchingColorAndConsumeOneAction() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Card property = new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE);
        currentPlayer.draw(property);

        facade.playProperty(property, PropertyColor.DARK_BLUE);

        assertFalse(currentPlayer.getHand().contains(property));
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(property));
        assertEquals(1, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldFinishGameWhenCurrentPlayerPlaysThirdCompletePropertySet() {
        List<GameEvent> events = new ArrayList<>();
        GameFacade facade = facade(events);
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        completeTwoSetsAndOneUtility(currentPlayer);
        Card finalUtility = new PropertyCard("Water Works", 2, PropertyColor.UTILITY);
        currentPlayer.draw(finalUtility);

        facade.playProperty(finalUtility, PropertyColor.UTILITY);

        assertEquals(GameState.FINISHED, game.getGameState());
        assertEquals(TurnState.GAME_OVER, game.getTurnState());
        assertEquals(currentPlayer, game.getWinner());
        assertTrue(events.stream().anyMatch(event -> event.type().equals("GAME_FINISHED")));
    }

    @Test
    void shouldRejectActionsAfterGameIsFinished() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        completeTwoSetsAndOneUtility(currentPlayer);
        Card finalUtility = new PropertyCard("Water Works", 2, PropertyColor.UTILITY);
        currentPlayer.draw(finalUtility);
        facade.playProperty(finalUtility, PropertyColor.UTILITY);

        assertThrows(IllegalStateException.class, facade::drawForCurrentPlayer);
        assertThrows(IllegalStateException.class, () -> facade.playCardToBank(new MoneyCard("Money 1M", 1)));
        assertThrows(IllegalStateException.class, facade::endTurn);
    }

    @Test
    void shouldRejectPropertyCardToWrongColorWithoutConsumingAction() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Card property = new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE);
        currentPlayer.draw(property);

        assertThrows(IllegalArgumentException.class, () -> facade.playProperty(property, PropertyColor.GREEN));

        assertTrue(currentPlayer.getHand().contains(property));
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.GREEN).isEmpty());
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldPlayWildPropertyToSupportedColor() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Card wild = new WildCard(
                "Dark Blue / Green Wild",
                4,
                EnumSet.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        currentPlayer.draw(wild);

        facade.playProperty(wild, PropertyColor.GREEN);

        assertFalse(currentPlayer.getHand().contains(wild));
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.GREEN).contains(wild));
        assertEquals(1, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectWildPropertyToUnsupportedColorWithoutConsumingAction() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Card wild = new WildCard(
                "Dark Blue / Green Wild",
                4,
                EnumSet.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        currentPlayer.draw(wild);

        assertThrows(IllegalArgumentException.class, () -> facade.playProperty(wild, PropertyColor.YELLOW));

        assertTrue(currentPlayer.getHand().contains(wild));
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.YELLOW).isEmpty());
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldPlayActionCardThroughResolverAndConsumeOneAction() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard action = new ActionCard("Pass Go", 1, ActionType.PASS_GO);
        currentPlayer.draw(action);
        int handSizeBeforeAction = currentPlayer.getHandSize();
        int deckSizeBeforeAction = game.getDeck().size();

        facade.playActionCard(action);

        assertFalse(currentPlayer.getHand().contains(action));
        assertTrue(game.getDiscardPile().contains(action));
        assertEquals(handSizeBeforeAction + 1, currentPlayer.getHandSize());
        assertEquals(deckSizeBeforeAction - 2, game.getDeck().size());
        assertEquals(1, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldPlayHouseOnCompletePropertySet() {
        List<GameEvent> events = new ArrayList<>();
        GameFacade facade = facade(events);
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard house = new ActionCard("House", 3, ActionType.HOUSE);
        currentPlayer.draw(house);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        currentPlayer.receivePropertyPayment(new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);

        facade.playHouse(house, PropertyColor.DARK_BLUE);

        assertFalse(currentPlayer.getHand().contains(house));
        assertTrue(currentPlayer.getBoardState().getImprovements(PropertyColor.DARK_BLUE).contains(house));
        assertFalse(game.getDiscardPile().contains(house));
        assertEquals(1, game.getActionsPlayedThisTurn());
        assertTrue(events.stream().anyMatch(event -> event.type().equals("HOUSE_PLAYED")));
    }

    @Test
    void shouldRejectHouseOnIncompletePropertySetWithoutConsumingAction() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard house = new ActionCard("House", 3, ActionType.HOUSE);
        currentPlayer.draw(house);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);

        assertThrows(IllegalArgumentException.class, () -> facade.playHouse(house, PropertyColor.DARK_BLUE));

        assertTrue(currentPlayer.getHand().contains(house));
        assertTrue(currentPlayer.getBoardState().getImprovements(PropertyColor.DARK_BLUE).isEmpty());
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectHouseOnCompleteRailroadOrUtilitySetWithoutConsumingAction() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard railroadHouse = new ActionCard("House", 3, ActionType.HOUSE);
        ActionCard utilityHouse = new ActionCard("House", 3, ActionType.HOUSE);
        currentPlayer.draw(railroadHouse);
        currentPlayer.draw(utilityHouse);
        currentPlayer.receivePropertyPayment(new PropertyCard("King's Cross Station", 2, PropertyColor.RAILROAD),
                PropertyColor.RAILROAD);
        currentPlayer.receivePropertyPayment(new PropertyCard("Marylebone Station", 2, PropertyColor.RAILROAD),
                PropertyColor.RAILROAD);
        currentPlayer.receivePropertyPayment(new PropertyCard("Fenchurch St Station", 2, PropertyColor.RAILROAD),
                PropertyColor.RAILROAD);
        currentPlayer.receivePropertyPayment(new PropertyCard("Liverpool St Station", 2, PropertyColor.RAILROAD),
                PropertyColor.RAILROAD);
        currentPlayer.receivePropertyPayment(new PropertyCard("Electric Company", 2, PropertyColor.UTILITY),
                PropertyColor.UTILITY);
        currentPlayer.receivePropertyPayment(new PropertyCard("Water Works", 2, PropertyColor.UTILITY),
                PropertyColor.UTILITY);

        assertThrows(IllegalArgumentException.class, () -> facade.playHouse(railroadHouse, PropertyColor.RAILROAD));
        assertThrows(IllegalArgumentException.class, () -> facade.playHouse(utilityHouse, PropertyColor.UTILITY));

        assertTrue(currentPlayer.getHand().contains(railroadHouse));
        assertTrue(currentPlayer.getHand().contains(utilityHouse));
        assertTrue(currentPlayer.getBoardState().getImprovements(PropertyColor.RAILROAD).isEmpty());
        assertTrue(currentPlayer.getBoardState().getImprovements(PropertyColor.UTILITY).isEmpty());
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldPlayHotelOnlyAfterHouse() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard house = new ActionCard("House", 3, ActionType.HOUSE);
        ActionCard hotel = new ActionCard("Hotel", 4, ActionType.HOTEL);
        currentPlayer.draw(house);
        currentPlayer.draw(hotel);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        currentPlayer.receivePropertyPayment(new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);

        facade.playHouse(house, PropertyColor.DARK_BLUE);
        facade.playHotel(hotel, PropertyColor.DARK_BLUE);

        assertTrue(currentPlayer.getBoardState().getImprovements(PropertyColor.DARK_BLUE).contains(house));
        assertTrue(currentPlayer.getBoardState().getImprovements(PropertyColor.DARK_BLUE).contains(hotel));
        assertEquals(2, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectHotelWithoutHouseWithoutConsumingAction() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard hotel = new ActionCard("Hotel", 4, ActionType.HOTEL);
        currentPlayer.draw(hotel);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        currentPlayer.receivePropertyPayment(new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);

        assertThrows(IllegalArgumentException.class, () -> facade.playHotel(hotel, PropertyColor.DARK_BLUE));

        assertTrue(currentPlayer.getHand().contains(hotel));
        assertTrue(currentPlayer.getBoardState().getImprovements(PropertyColor.DARK_BLUE).isEmpty());
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectHouseAndHotelThroughUntargetedActionMethod() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard house = new ActionCard("House", 3, ActionType.HOUSE);
        currentPlayer.draw(house);

        assertThrows(IllegalArgumentException.class, () -> facade.playActionCard(house));

        assertTrue(currentPlayer.getHand().contains(house));
        assertFalse(game.getDiscardPile().contains(house));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldPlayDebtCollectorAndTransferPaymentFromTarget() {
        List<GameEvent> events = new ArrayList<>();
        GameFacade facade = facade(events);
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard debtCollector = new ActionCard("Debt Collector", 3, ActionType.DEBT_COLLECTOR);
        Card payment = new MoneyCard("Money 5M", 5);
        currentPlayer.draw(debtCollector);
        target.draw(payment);
        target.bank(payment);

        facade.playDebtCollector(debtCollector, target, List.of(payment));

        assertFalse(currentPlayer.getHand().contains(debtCollector));
        assertTrue(game.getDiscardPile().contains(debtCollector));
        assertFalse(target.getBank().contains(payment));
        assertTrue(currentPlayer.getBank().contains(payment));
        assertEquals(1, game.getActionsPlayedThisTurn());
        assertTrue(events.stream().anyMatch(event -> event.type().equals("DEBT_COLLECTED")));
    }

    @Test
    void shouldRejectDebtCollectorThroughUntargetedActionMethod() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard debtCollector = new ActionCard("Debt Collector", 3, ActionType.DEBT_COLLECTOR);
        currentPlayer.draw(debtCollector);

        assertThrows(IllegalArgumentException.class, () -> facade.playActionCard(debtCollector));

        assertTrue(currentPlayer.getHand().contains(debtCollector));
        assertFalse(game.getDiscardPile().contains(debtCollector));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectDebtCollectorWhenPaymentCardsDoNotCoverDebtWithoutChangingState() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard debtCollector = new ActionCard("Debt Collector", 3, ActionType.DEBT_COLLECTOR);
        Card one = new MoneyCard("Money 1M", 1);
        Card five = new MoneyCard("Money 5M", 5);
        currentPlayer.draw(debtCollector);
        target.draw(one);
        target.bank(one);
        target.draw(five);
        target.bank(five);

        assertThrows(IllegalArgumentException.class,
                () -> facade.playDebtCollector(debtCollector, target, List.of(one)));

        assertTrue(currentPlayer.getHand().contains(debtCollector));
        assertFalse(game.getDiscardPile().contains(debtCollector));
        assertTrue(target.getBank().contains(one));
        assertTrue(target.getBank().contains(five));
        assertFalse(currentPlayer.getBank().contains(one));
        assertFalse(currentPlayer.getBank().contains(five));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldCancelDebtCollectorWithJustSayNo() {
        List<GameEvent> events = new ArrayList<>();
        GameFacade facade = facade(events);
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard debtCollector = new ActionCard("Debt Collector", 3, ActionType.DEBT_COLLECTOR);
        ActionCard justSayNo = new ActionCard("Just Say No", 4, ActionType.JUST_SAY_NO);
        Card payment = new MoneyCard("Money 5M", 5);
        currentPlayer.draw(debtCollector);
        target.draw(justSayNo);
        target.draw(payment);
        target.bank(payment);

        facade.playJustSayNo(debtCollector, target, justSayNo);

        assertFalse(currentPlayer.getHand().contains(debtCollector));
        assertFalse(target.getHand().contains(justSayNo));
        assertTrue(game.getDiscardPile().contains(debtCollector));
        assertTrue(game.getDiscardPile().contains(justSayNo));
        assertTrue(target.getBank().contains(payment));
        assertFalse(currentPlayer.getBank().contains(payment));
        assertEquals(1, game.getActionsPlayedThisTurn());
        assertTrue(events.stream().anyMatch(event -> event.type().equals("JUST_SAY_NO_PLAYED")));
    }

    @Test
    void shouldRejectJustSayNoThroughUntargetedActionMethod() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard justSayNo = new ActionCard("Just Say No", 4, ActionType.JUST_SAY_NO);
        currentPlayer.draw(justSayNo);

        assertThrows(IllegalArgumentException.class, () -> facade.playActionCard(justSayNo));

        assertTrue(currentPlayer.getHand().contains(justSayNo));
        assertFalse(game.getDiscardPile().contains(justSayNo));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectJustSayNoWhenResponderDoesNotHaveCardWithoutChangingState() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard debtCollector = new ActionCard("Debt Collector", 3, ActionType.DEBT_COLLECTOR);
        ActionCard justSayNo = new ActionCard("Just Say No", 4, ActionType.JUST_SAY_NO);
        currentPlayer.draw(debtCollector);

        assertThrows(IllegalArgumentException.class, () -> facade.playJustSayNo(debtCollector, target, justSayNo));

        assertTrue(currentPlayer.getHand().contains(debtCollector));
        assertFalse(game.getDiscardPile().contains(debtCollector));
        assertFalse(game.getDiscardPile().contains(justSayNo));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }


    @Test
    void shouldPlaySlyDealAndStealPropertyFromTarget() {
        List<GameEvent> events = new ArrayList<>();
        GameFacade facade = facade(events);
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard slyDeal = new ActionCard("Sly Deal", 3, ActionType.SLY_DEAL);
        Card property = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        currentPlayer.draw(slyDeal);
        target.draw(property);
        target.playProperty(property, PropertyColor.DARK_BLUE);

        facade.playSlyDeal(slyDeal, target, property, PropertyColor.DARK_BLUE);

        assertFalse(currentPlayer.getHand().contains(slyDeal));
        assertTrue(game.getDiscardPile().contains(slyDeal));
        assertTrue(target.getBoardState().getProperties(PropertyColor.DARK_BLUE).isEmpty());
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(property));
        assertEquals(1, game.getActionsPlayedThisTurn());
        assertTrue(events.stream().anyMatch(event -> event.type().equals("SLY_DEAL_PLAYED")));
    }

    @Test
    void shouldRejectSlyDealThroughUntargetedActionMethod() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard slyDeal = new ActionCard("Sly Deal", 3, ActionType.SLY_DEAL);
        currentPlayer.draw(slyDeal);

        assertThrows(IllegalArgumentException.class, () -> facade.playActionCard(slyDeal));

        assertTrue(currentPlayer.getHand().contains(slyDeal));
        assertFalse(game.getDiscardPile().contains(slyDeal));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectSlyDealFromCompleteSetWithoutChangingState() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard slyDeal = new ActionCard("Sly Deal", 3, ActionType.SLY_DEAL);
        Card first = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        Card second = new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE);
        currentPlayer.draw(slyDeal);
        target.draw(first);
        target.playProperty(first, PropertyColor.DARK_BLUE);
        target.draw(second);
        target.playProperty(second, PropertyColor.DARK_BLUE);

        assertThrows(IllegalArgumentException.class,
                () -> facade.playSlyDeal(slyDeal, target, first, PropertyColor.DARK_BLUE));

        assertTrue(currentPlayer.getHand().contains(slyDeal));
        assertFalse(game.getDiscardPile().contains(slyDeal));
        assertTrue(target.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(first));
        assertTrue(target.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(second));
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.DARK_BLUE).isEmpty());
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectSlyDealToUnsupportedPropertyColorWithoutChangingState() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard slyDeal = new ActionCard("Sly Deal", 3, ActionType.SLY_DEAL);
        Card property = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        currentPlayer.draw(slyDeal);
        target.draw(property);
        target.playProperty(property, PropertyColor.DARK_BLUE);

        assertThrows(IllegalArgumentException.class,
                () -> facade.playSlyDeal(slyDeal, target, property, PropertyColor.GREEN));

        assertTrue(currentPlayer.getHand().contains(slyDeal));
        assertTrue(target.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(property));
        assertFalse(currentPlayer.getBoardState().getProperties(PropertyColor.GREEN).contains(property));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldFinishGameWhenSlyDealStealsThirdCompleteSetProperty() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        completeTwoSetsAndOneUtility(currentPlayer);
        ActionCard slyDeal = new ActionCard("Sly Deal", 3, ActionType.SLY_DEAL);
        Card finalUtility = new PropertyCard("Water Works", 2, PropertyColor.UTILITY);
        currentPlayer.draw(slyDeal);
        target.draw(finalUtility);
        target.playProperty(finalUtility, PropertyColor.UTILITY);

        facade.playSlyDeal(slyDeal, target, finalUtility, PropertyColor.UTILITY);

        assertEquals(GameState.FINISHED, game.getGameState());
        assertEquals(TurnState.GAME_OVER, game.getTurnState());
        assertEquals(currentPlayer, game.getWinner());
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.UTILITY).contains(finalUtility));
    }
    @Test
    void shouldPlayForcedDealAndExchangePropertiesWithTarget() {
        List<GameEvent> events = new ArrayList<>();
        GameFacade facade = facade(events);
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard forcedDeal = new ActionCard("Forced Deal", 3, ActionType.FORCED_DEAL);
        Card currentProperty = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        Card targetProperty = new PropertyCard("Pacific Avenue", 4, PropertyColor.GREEN);
        currentPlayer.draw(forcedDeal);
        currentPlayer.draw(currentProperty);
        currentPlayer.playProperty(currentProperty, PropertyColor.DARK_BLUE);
        target.draw(targetProperty);
        target.playProperty(targetProperty, PropertyColor.GREEN);

        facade.playForcedDeal(forcedDeal, target,
                currentProperty, PropertyColor.DARK_BLUE,
                targetProperty, PropertyColor.GREEN);

        assertFalse(currentPlayer.getHand().contains(forcedDeal));
        assertTrue(game.getDiscardPile().contains(forcedDeal));
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.GREEN).contains(targetProperty));
        assertTrue(target.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(currentProperty));
        assertEquals(1, game.getActionsPlayedThisTurn());
        assertTrue(events.stream().anyMatch(event -> event.type().equals("FORCED_DEAL_PLAYED")));
    }

    @Test
    void shouldRejectForcedDealThroughUntargetedActionMethod() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard forcedDeal = new ActionCard("Forced Deal", 3, ActionType.FORCED_DEAL);
        currentPlayer.draw(forcedDeal);

        assertThrows(IllegalArgumentException.class, () -> facade.playActionCard(forcedDeal));

        assertTrue(currentPlayer.getHand().contains(forcedDeal));
        assertFalse(game.getDiscardPile().contains(forcedDeal));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectForcedDealFromCompleteSetWithoutChangingState() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard forcedDeal = new ActionCard("Forced Deal", 3, ActionType.FORCED_DEAL);
        Card currentFirst = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        Card currentSecond = new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE);
        Card targetProperty = new PropertyCard("Pacific Avenue", 4, PropertyColor.GREEN);
        currentPlayer.draw(forcedDeal);
        currentPlayer.draw(currentFirst);
        currentPlayer.playProperty(currentFirst, PropertyColor.DARK_BLUE);
        currentPlayer.draw(currentSecond);
        currentPlayer.playProperty(currentSecond, PropertyColor.DARK_BLUE);
        target.draw(targetProperty);
        target.playProperty(targetProperty, PropertyColor.GREEN);

        assertThrows(IllegalArgumentException.class,
                () -> facade.playForcedDeal(forcedDeal, target,
                        currentFirst, PropertyColor.DARK_BLUE,
                        targetProperty, PropertyColor.GREEN));

        assertTrue(currentPlayer.getHand().contains(forcedDeal));
        assertFalse(game.getDiscardPile().contains(forcedDeal));
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(currentFirst));
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(currentSecond));
        assertTrue(target.getBoardState().getProperties(PropertyColor.GREEN).contains(targetProperty));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectForcedDealToUnsupportedPropertyColorWithoutChangingState() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard forcedDeal = new ActionCard("Forced Deal", 3, ActionType.FORCED_DEAL);
        Card currentProperty = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        Card targetProperty = new PropertyCard("Pacific Avenue", 4, PropertyColor.GREEN);
        currentPlayer.draw(forcedDeal);
        currentPlayer.draw(currentProperty);
        currentPlayer.playProperty(currentProperty, PropertyColor.DARK_BLUE);
        target.draw(targetProperty);
        target.playProperty(targetProperty, PropertyColor.GREEN);

        assertThrows(IllegalArgumentException.class,
                () -> facade.playForcedDeal(forcedDeal, target,
                        currentProperty, PropertyColor.GREEN,
                        targetProperty, PropertyColor.GREEN));

        assertTrue(currentPlayer.getHand().contains(forcedDeal));
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(currentProperty));
        assertTrue(target.getBoardState().getProperties(PropertyColor.GREEN).contains(targetProperty));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldFinishGameWhenForcedDealReceivesThirdCompleteSetProperty() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        completeTwoSetsAndOneUtility(currentPlayer);
        ActionCard forcedDeal = new ActionCard("Forced Deal", 3, ActionType.FORCED_DEAL);
        Card offeredProperty = new PropertyCard("Pacific Avenue", 4, PropertyColor.GREEN);
        Card finalUtility = new PropertyCard("Water Works", 2, PropertyColor.UTILITY);
        currentPlayer.draw(forcedDeal);
        currentPlayer.draw(offeredProperty);
        currentPlayer.playProperty(offeredProperty, PropertyColor.GREEN);
        target.draw(finalUtility);
        target.playProperty(finalUtility, PropertyColor.UTILITY);

        facade.playForcedDeal(forcedDeal, target,
                offeredProperty, PropertyColor.GREEN,
                finalUtility, PropertyColor.UTILITY);

        assertEquals(GameState.FINISHED, game.getGameState());
        assertEquals(TurnState.GAME_OVER, game.getTurnState());
        assertEquals(currentPlayer, game.getWinner());
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.UTILITY).contains(finalUtility));
    }

    @Test
    void shouldPlayDealBreakerAndTakeCompleteSetWithImprovements() {
        List<GameEvent> events = new ArrayList<>();
        GameFacade facade = facade(events);
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard dealBreaker = new ActionCard("Deal Breaker", 5, ActionType.DEAL_BREAKER);
        Card first = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        Card second = new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE);
        ActionCard house = new ActionCard("House", 3, ActionType.HOUSE);
        ActionCard hotel = new ActionCard("Hotel", 4, ActionType.HOTEL);
        currentPlayer.draw(dealBreaker);
        target.draw(first);
        target.playProperty(first, PropertyColor.DARK_BLUE);
        target.draw(second);
        target.playProperty(second, PropertyColor.DARK_BLUE);
        target.getBoardState().addImprovement(PropertyColor.DARK_BLUE, house);
        target.getBoardState().addImprovement(PropertyColor.DARK_BLUE, hotel);

        facade.playDealBreaker(dealBreaker, target, PropertyColor.DARK_BLUE);

        assertFalse(currentPlayer.getHand().contains(dealBreaker));
        assertTrue(game.getDiscardPile().contains(dealBreaker));
        assertTrue(target.getBoardState().getProperties(PropertyColor.DARK_BLUE).isEmpty());
        assertTrue(target.getBoardState().getImprovements(PropertyColor.DARK_BLUE).isEmpty());
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(first));
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(second));
        assertTrue(currentPlayer.getBoardState().getImprovements(PropertyColor.DARK_BLUE).contains(house));
        assertTrue(currentPlayer.getBoardState().getImprovements(PropertyColor.DARK_BLUE).contains(hotel));
        assertEquals(1, game.getActionsPlayedThisTurn());
        assertTrue(events.stream().anyMatch(event -> event.type().equals("DEAL_BREAKER_PLAYED")));
    }

    @Test
    void shouldRejectDealBreakerThroughUntargetedActionMethod() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard dealBreaker = new ActionCard("Deal Breaker", 5, ActionType.DEAL_BREAKER);
        currentPlayer.draw(dealBreaker);

        assertThrows(IllegalArgumentException.class, () -> facade.playActionCard(dealBreaker));

        assertTrue(currentPlayer.getHand().contains(dealBreaker));
        assertFalse(game.getDiscardPile().contains(dealBreaker));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectDealBreakerForIncompleteSetWithoutChangingState() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard dealBreaker = new ActionCard("Deal Breaker", 5, ActionType.DEAL_BREAKER);
        Card property = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        currentPlayer.draw(dealBreaker);
        target.draw(property);
        target.playProperty(property, PropertyColor.DARK_BLUE);

        assertThrows(IllegalArgumentException.class,
                () -> facade.playDealBreaker(dealBreaker, target, PropertyColor.DARK_BLUE));

        assertTrue(currentPlayer.getHand().contains(dealBreaker));
        assertFalse(game.getDiscardPile().contains(dealBreaker));
        assertTrue(target.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(property));
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.DARK_BLUE).isEmpty());
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldFinishGameWhenDealBreakerTakesThirdCompleteSet() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        completeTwoSetsAndOneUtility(currentPlayer);
        ActionCard dealBreaker = new ActionCard("Deal Breaker", 5, ActionType.DEAL_BREAKER);
        Card first = new PropertyCard("Electric Company", 2, PropertyColor.UTILITY);
        Card second = new PropertyCard("Water Works", 2, PropertyColor.UTILITY);
        currentPlayer.draw(dealBreaker);
        target.draw(first);
        target.playProperty(first, PropertyColor.UTILITY);
        target.draw(second);
        target.playProperty(second, PropertyColor.UTILITY);

        facade.playDealBreaker(dealBreaker, target, PropertyColor.UTILITY);

        assertEquals(GameState.FINISHED, game.getGameState());
        assertEquals(TurnState.GAME_OVER, game.getTurnState());
        assertEquals(currentPlayer, game.getWinner());
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.UTILITY).contains(first));
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.UTILITY).contains(second));
    }


    @Test
    void shouldPlayRentAndCollectCalculatedPaymentFromTarget() {
        List<GameEvent> events = new ArrayList<>();
        GameFacade facade = facade(events);
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        RentCard rentCard = new RentCard("Dark Blue / Green Rent", 1,
                Set.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        Card payment = new MoneyCard("Money 5M", 5);
        currentPlayer.draw(rentCard);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        target.draw(payment);
        target.bank(payment);

        facade.playRent(rentCard, PropertyColor.DARK_BLUE, target, List.of(payment));

        assertFalse(currentPlayer.getHand().contains(rentCard));
        assertTrue(game.getDiscardPile().contains(rentCard));
        assertFalse(target.getBank().contains(payment));
        assertTrue(currentPlayer.getBank().contains(payment));
        assertEquals(1, game.getActionsPlayedThisTurn());
        assertTrue(events.stream().anyMatch(event -> event.type().equals("RENT_COLLECTED")));
    }

    @Test
    void shouldIncludeHouseAndHotelBonusWhenCollectingRent() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        RentCard rentCard = new RentCard("Dark Blue / Green Rent", 1,
                Set.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        ActionCard house = new ActionCard("House", 3, ActionType.HOUSE);
        ActionCard hotel = new ActionCard("Hotel", 4, ActionType.HOTEL);
        Card ten = new MoneyCard("Money 10M", 10);
        Card five = new MoneyCard("Money 5M", 5);
        currentPlayer.draw(rentCard);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        currentPlayer.receivePropertyPayment(new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        currentPlayer.getBoardState().addImprovement(PropertyColor.DARK_BLUE, house);
        currentPlayer.getBoardState().addImprovement(PropertyColor.DARK_BLUE, hotel);
        target.draw(ten);
        target.bank(ten);
        target.draw(five);
        target.bank(five);

        facade.playRent(rentCard, PropertyColor.DARK_BLUE, target, List.of(ten, five));

        assertTrue(currentPlayer.getBank().contains(ten));
        assertTrue(currentPlayer.getBank().contains(five));
        assertTrue(target.getBank().isEmpty());
        assertEquals(1, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldPlayDoubleRentAndCollectTwiceCalculatedRent() {
        List<GameEvent> events = new ArrayList<>();
        GameFacade facade = facade(events);
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        RentCard rentCard = new RentCard("Dark Blue / Green Rent", 1,
                Set.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        ActionCard doubleRent = new ActionCard("Double The Rent", 1, ActionType.DOUBLE_RENT);
        Card five = new MoneyCard("Money 5M", 5);
        Card one = new MoneyCard("Money 1M", 1);
        currentPlayer.draw(rentCard);
        currentPlayer.draw(doubleRent);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        target.draw(five);
        target.bank(five);
        target.draw(one);
        target.bank(one);

        facade.playDoubleRent(rentCard, doubleRent, PropertyColor.DARK_BLUE, target, List.of(five, one));

        assertFalse(currentPlayer.getHand().contains(rentCard));
        assertFalse(currentPlayer.getHand().contains(doubleRent));
        assertTrue(game.getDiscardPile().contains(rentCard));
        assertTrue(game.getDiscardPile().contains(doubleRent));
        assertTrue(currentPlayer.getBank().contains(five));
        assertTrue(currentPlayer.getBank().contains(one));
        assertTrue(target.getBank().isEmpty());
        assertEquals(2, game.getActionsPlayedThisTurn());
        assertTrue(events.stream().anyMatch(event -> event.type().equals("DOUBLE_RENT_COLLECTED")));
    }

    @Test
    void shouldCancelDoubleRentWithJustSayNoAndConsumeTwoActions() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        RentCard rentCard = new RentCard("Dark Blue / Green Rent", 1,
                Set.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        ActionCard doubleRent = new ActionCard("Double The Rent", 1, ActionType.DOUBLE_RENT);
        ActionCard justSayNo = new ActionCard("Just Say No", 4, ActionType.JUST_SAY_NO);
        Card payment = new MoneyCard("Money 10M", 10);
        currentPlayer.draw(rentCard);
        currentPlayer.draw(doubleRent);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        target.draw(justSayNo);
        target.draw(payment);
        target.bank(payment);

        facade.playDoubleRentWithJustSayNo(rentCard, doubleRent, target, justSayNo);

        assertFalse(currentPlayer.getHand().contains(rentCard));
        assertFalse(currentPlayer.getHand().contains(doubleRent));
        assertFalse(target.getHand().contains(justSayNo));
        assertTrue(game.getDiscardPile().contains(rentCard));
        assertTrue(game.getDiscardPile().contains(doubleRent));
        assertTrue(game.getDiscardPile().contains(justSayNo));
        assertTrue(target.getBank().contains(payment));
        assertFalse(currentPlayer.getBank().contains(payment));
        assertEquals(2, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectDoubleRentThroughUntargetedActionMethod() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard doubleRent = new ActionCard("Double The Rent", 1, ActionType.DOUBLE_RENT);
        currentPlayer.draw(doubleRent);

        assertThrows(IllegalArgumentException.class, () -> facade.playActionCard(doubleRent));

        assertTrue(currentPlayer.getHand().contains(doubleRent));
        assertFalse(game.getDiscardPile().contains(doubleRent));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectDoubleRentWhenFewerThanTwoActionsRemainWithoutChangingState() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        Card first = new MoneyCard("Money 1M", 1);
        Card second = new MoneyCard("Money 2M", 2);
        RentCard rentCard = new RentCard("Dark Blue / Green Rent", 1,
                Set.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        ActionCard doubleRent = new ActionCard("Double The Rent", 1, ActionType.DOUBLE_RENT);
        Card payment = new MoneyCard("Money 10M", 10);
        currentPlayer.draw(first);
        currentPlayer.draw(second);
        currentPlayer.draw(rentCard);
        currentPlayer.draw(doubleRent);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        target.draw(payment);
        target.bank(payment);
        facade.playCardToBank(first);
        facade.playCardToBank(second);

        assertThrows(IllegalStateException.class,
                () -> facade.playDoubleRent(rentCard, doubleRent, PropertyColor.DARK_BLUE, target, List.of(payment)));

        assertTrue(currentPlayer.getHand().contains(rentCard));
        assertTrue(currentPlayer.getHand().contains(doubleRent));
        assertFalse(game.getDiscardPile().contains(rentCard));
        assertFalse(game.getDiscardPile().contains(doubleRent));
        assertTrue(target.getBank().contains(payment));
        assertFalse(currentPlayer.getBank().contains(payment));
        assertEquals(2, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldPlayWildRentForAnyOwnedColor() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        WildRentCard rentCard = new WildRentCard("Wild Rent", 3);
        Card payment = new MoneyCard("Money 2M", 2);
        currentPlayer.draw(rentCard);
        currentPlayer.receivePropertyPayment(new PropertyCard("Electric Company", 2, PropertyColor.UTILITY),
                PropertyColor.UTILITY);
        target.draw(payment);
        target.bank(payment);

        facade.playRent(rentCard, PropertyColor.UTILITY, target, List.of(payment));

        assertTrue(currentPlayer.getBank().contains(payment));
        assertTrue(game.getDiscardPile().contains(rentCard));
        assertEquals(1, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectRentThroughUntargetedActionMethod() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        RentCard rentCard = new RentCard("Dark Blue / Green Rent", 1,
                Set.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        currentPlayer.draw(rentCard);

        assertThrows(IllegalArgumentException.class, () -> facade.playActionCard(rentCard));

        assertTrue(currentPlayer.getHand().contains(rentCard));
        assertFalse(game.getDiscardPile().contains(rentCard));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectRentForUnsupportedColorWithoutChangingState() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        RentCard rentCard = new RentCard("Dark Blue / Green Rent", 1,
                Set.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        Card payment = new MoneyCard("Money 5M", 5);
        currentPlayer.draw(rentCard);
        currentPlayer.receivePropertyPayment(new PropertyCard("Kentucky Avenue", 3, PropertyColor.RED),
                PropertyColor.RED);
        target.draw(payment);
        target.bank(payment);

        assertThrows(IllegalArgumentException.class,
                () -> facade.playRent(rentCard, PropertyColor.RED, target, List.of(payment)));

        assertTrue(currentPlayer.getHand().contains(rentCard));
        assertFalse(game.getDiscardPile().contains(rentCard));
        assertTrue(target.getBank().contains(payment));
        assertFalse(currentPlayer.getBank().contains(payment));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldFinishGameWhenRentTransfersThirdCompleteSetProperty() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        completeTwoSetsAndOneUtility(currentPlayer);
        RentCard rentCard = new RentCard("Railroad / Utility Rent", 1,
                Set.of(PropertyColor.RAILROAD, PropertyColor.UTILITY));
        Card finalUtility = new PropertyCard("Water Works", 2, PropertyColor.UTILITY);
        currentPlayer.draw(rentCard);
        target.draw(finalUtility);
        target.playProperty(finalUtility, PropertyColor.UTILITY);

        facade.playRent(rentCard, PropertyColor.UTILITY, target, List.of(finalUtility));

        assertEquals(GameState.FINISHED, game.getGameState());
        assertEquals(TurnState.GAME_OVER, game.getTurnState());
        assertEquals(currentPlayer, game.getWinner());
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.UTILITY).contains(finalUtility));
    }

    @Test
    void shouldFinishGameWhenDebtCollectorTransfersThirdCompleteSetProperty() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        completeTwoSetsAndOneUtility(currentPlayer);
        ActionCard debtCollector = new ActionCard("Debt Collector", 3, ActionType.DEBT_COLLECTOR);
        Card finalUtility = new PropertyCard("Water Works", 2, PropertyColor.UTILITY);
        currentPlayer.draw(debtCollector);
        target.draw(finalUtility);
        target.playProperty(finalUtility, PropertyColor.UTILITY);

        facade.playDebtCollector(debtCollector, target, List.of(finalUtility));

        assertEquals(GameState.FINISHED, game.getGameState());
        assertEquals(TurnState.GAME_OVER, game.getTurnState());
        assertEquals(currentPlayer, game.getWinner());
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.UTILITY).contains(finalUtility));
    }

    @Test
    void shouldPlayBirthdayAndCollectPaymentFromEveryOtherPlayer() {
        List<GameEvent> events = new ArrayList<>();
        GameFacade facade = facade(events);
        Game game = startActionTurn(facade, List.of("Alice", "Bob", "Cara"));
        Player currentPlayer = game.getCurrentPlayer();
        Player bob = game.getPlayers().get(1);
        Player cara = game.getPlayers().get(2);
        ActionCard birthday = new ActionCard("It's My Birthday", 2, ActionType.BIRTHDAY);
        Card bobPayment = new MoneyCard("Money 2M", 2);
        Card caraPayment = new MoneyCard("Money 5M", 5);
        currentPlayer.draw(birthday);
        bob.draw(bobPayment);
        bob.bank(bobPayment);
        cara.draw(caraPayment);
        cara.bank(caraPayment);

        facade.playBirthday(birthday, Map.of(
                bob, List.of(bobPayment),
                cara, List.of(caraPayment)));

        assertFalse(currentPlayer.getHand().contains(birthday));
        assertTrue(game.getDiscardPile().contains(birthday));
        assertTrue(currentPlayer.getBank().contains(bobPayment));
        assertTrue(currentPlayer.getBank().contains(caraPayment));
        assertTrue(bob.getBank().isEmpty());
        assertTrue(cara.getBank().isEmpty());
        assertEquals(1, game.getActionsPlayedThisTurn());
        assertTrue(events.stream().anyMatch(event -> event.type().equals("BIRTHDAY_COLLECTED")));
    }

    @Test
    void shouldRejectBirthdayThroughUntargetedActionMethod() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard birthday = new ActionCard("It's My Birthday", 2, ActionType.BIRTHDAY);
        currentPlayer.draw(birthday);

        assertThrows(IllegalArgumentException.class, () -> facade.playActionCard(birthday));

        assertTrue(currentPlayer.getHand().contains(birthday));
        assertFalse(game.getDiscardPile().contains(birthday));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldRejectBirthdayWithMissingPaymentWithoutChangingAnyPlayerState() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade, List.of("Alice", "Bob", "Cara"));
        Player currentPlayer = game.getCurrentPlayer();
        Player bob = game.getPlayers().get(1);
        Player cara = game.getPlayers().get(2);
        ActionCard birthday = new ActionCard("It's My Birthday", 2, ActionType.BIRTHDAY);
        Card bobPayment = new MoneyCard("Money 2M", 2);
        Card caraPayment = new MoneyCard("Money 2M", 2);
        currentPlayer.draw(birthday);
        bob.draw(bobPayment);
        bob.bank(bobPayment);
        cara.draw(caraPayment);
        cara.bank(caraPayment);

        assertThrows(IllegalArgumentException.class,
                () -> facade.playBirthday(birthday, Map.of(bob, List.of(bobPayment))));

        assertTrue(currentPlayer.getHand().contains(birthday));
        assertFalse(game.getDiscardPile().contains(birthday));
        assertTrue(bob.getBank().contains(bobPayment));
        assertTrue(cara.getBank().contains(caraPayment));
        assertFalse(currentPlayer.getBank().contains(bobPayment));
        assertFalse(currentPlayer.getBank().contains(caraPayment));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldAllowBirthdayEmptyPaymentFromPlayerWithNoTableCards() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade, List.of("Alice", "Bob", "Cara"));
        Player currentPlayer = game.getCurrentPlayer();
        Player bob = game.getPlayers().get(1);
        Player cara = game.getPlayers().get(2);
        ActionCard birthday = new ActionCard("It's My Birthday", 2, ActionType.BIRTHDAY);
        Card bobPayment = new MoneyCard("Money 2M", 2);
        currentPlayer.draw(birthday);
        bob.draw(bobPayment);
        bob.bank(bobPayment);

        facade.playBirthday(birthday, Map.of(
                bob, List.of(bobPayment),
                cara, List.of()));

        assertTrue(currentPlayer.getBank().contains(bobPayment));
        assertTrue(cara.getBank().isEmpty());
        assertEquals(1, game.getActionsPlayedThisTurn());
    }

    @Test
    void shouldMoveToDiscardPhaseAfterThreeFacadeActions() {
        GameFacade facade = facade();
        Game game = startActionTurn(facade);
        Player currentPlayer = game.getCurrentPlayer();
        Card first = new MoneyCard("Test Money 1M", 1);
        Card second = new MoneyCard("Test Money 2M", 2);
        Card third = new MoneyCard("Test Money 3M", 3);
        currentPlayer.draw(first);
        currentPlayer.draw(second);
        currentPlayer.draw(third);

        facade.playCardToBank(first);
        facade.playCardToBank(second);
        facade.playCardToBank(third);

        assertEquals(3, game.getActionsPlayedThisTurn());
        assertEquals(TurnState.DISCARD, game.getTurnState());
    }

    @Test
    void shouldRejectPlayingBeforeDrawPhaseCompletes() {
        GameFacade facade = facade();
        Game game = facade.startNewGame(List.of("Alice", "Bob"));
        Card money = new MoneyCard("Test Money 2M", 2);
        game.getCurrentPlayer().draw(money);

        assertThrows(IllegalStateException.class, () -> facade.playCardToBank(money));

        assertTrue(game.getCurrentPlayer().getHand().contains(money));
        assertEquals(0, game.getActionsPlayedThisTurn());
    }

    private GameFacade facade() {
        return facade(new ArrayList<>());
    }

    private GameFacade facade(List<GameEvent> events) {
        GameEventPublisher publisher = new GameEventPublisher();
        publisher.subscribe(events::add);
        return new GameFacade(new DeckFactory(), new TurnManager(), publisher);
    }

    private Game startActionTurn(GameFacade facade) {
        return startActionTurn(facade, List.of("Alice", "Bob"));
    }

    private Game startActionTurn(GameFacade facade, List<String> playerNames) {
        Game game = facade.startNewGame(playerNames);
        facade.drawForCurrentPlayer();
        return game;
    }

    private void completeTwoSetsAndOneUtility(Player player) {
        player.receivePropertyPayment(new PropertyCard("Mediterranean Avenue", 1, PropertyColor.BROWN),
                PropertyColor.BROWN);
        player.receivePropertyPayment(new PropertyCard("Baltic Avenue", 1, PropertyColor.BROWN),
                PropertyColor.BROWN);
        player.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        player.receivePropertyPayment(new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        player.receivePropertyPayment(new PropertyCard("Electric Company", 2, PropertyColor.UTILITY),
                PropertyColor.UTILITY);
    }
}
