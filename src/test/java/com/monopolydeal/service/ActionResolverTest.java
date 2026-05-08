package com.monopolydeal.service;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Deck;
import com.monopolydeal.domain.card.MoneyCard;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.RentCard;
import com.monopolydeal.domain.player.HumanPlayer;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActionResolverTest {

    @Test
    void shouldDrawTwoCardsWhenResolvingPassGo() {
        ActionCard passGo = new ActionCard("Pass Go", 1, ActionType.PASS_GO);
        Game game = gameWithDeck(List.of(
                new MoneyCard("Money 1M", 1),
                new MoneyCard("Money 2M", 2),
                new MoneyCard("Money 3M", 3)));
        Player currentPlayer = game.getCurrentPlayer();

        new ActionResolver().resolve(game, passGo);

        assertEquals(2, currentPlayer.getHandSize());
        assertEquals(1, game.getDeck().size());
        assertTrue(game.getDiscardPile().contains(passGo));
    }

    @Test
    void shouldDrawOnlyAvailableCardsWhenPassGoDeckHasFewerThanTwoCards() {
        ActionCard passGo = new ActionCard("Pass Go", 1, ActionType.PASS_GO);
        Game game = gameWithDeck(List.of(new MoneyCard("Money 1M", 1)));
        Player currentPlayer = game.getCurrentPlayer();

        new ActionResolver().resolve(game, passGo);

        assertEquals(1, currentPlayer.getHandSize());
        assertEquals(0, game.getDeck().size());
        assertTrue(game.getDiscardPile().contains(passGo));
    }

    @Test
    void shouldCollectFiveFromTargetWhenResolvingDebtCollector() {
        ActionCard debtCollector = new ActionCard("Debt Collector", 3, ActionType.DEBT_COLLECTOR);
        Game game = gameWithDeck(List.of());
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        MoneyCard payment = new MoneyCard("Money 5M", 5);
        target.draw(payment);
        target.bank(payment);

        new ActionResolver().resolveDebtCollector(game, debtCollector, target, List.of(payment));

        assertTrue(currentPlayer.getBank().contains(payment));
        assertTrue(target.getBank().isEmpty());
        assertTrue(game.getDiscardPile().contains(debtCollector));
    }

    @Test
    void shouldStealNonCompleteSetPropertyWhenResolvingSlyDeal() {
        ActionCard slyDeal = new ActionCard("Sly Deal", 3, ActionType.SLY_DEAL);
        Game game = gameWithDeck(List.of());
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        PropertyCard property = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        target.draw(property);
        target.playProperty(property, PropertyColor.DARK_BLUE);

        new ActionResolver().resolveSlyDeal(game, slyDeal, target, property, PropertyColor.DARK_BLUE);

        assertTrue(target.getBoardState().getProperties(PropertyColor.DARK_BLUE).isEmpty());
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(property));
        assertTrue(game.getDiscardPile().contains(slyDeal));
    }

    @Test
    void shouldRejectSlyDealFromCompletePropertySet() {
        ActionCard slyDeal = new ActionCard("Sly Deal", 3, ActionType.SLY_DEAL);
        Game game = gameWithDeck(List.of());
        Player target = game.getPlayers().get(1);
        PropertyCard first = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        PropertyCard second = new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE);
        target.draw(first);
        target.playProperty(first, PropertyColor.DARK_BLUE);
        target.draw(second);
        target.playProperty(second, PropertyColor.DARK_BLUE);

        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> new ActionResolver().resolveSlyDeal(game, slyDeal, target, first, PropertyColor.DARK_BLUE));
    }
    @Test
    void shouldExchangeNonCompleteSetPropertiesWhenResolvingForcedDeal() {
        ActionCard forcedDeal = new ActionCard("Forced Deal", 3, ActionType.FORCED_DEAL);
        Game game = gameWithDeck(List.of());
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        PropertyCard currentProperty = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        PropertyCard targetProperty = new PropertyCard("Pacific Avenue", 4, PropertyColor.GREEN);
        currentPlayer.draw(currentProperty);
        currentPlayer.playProperty(currentProperty, PropertyColor.DARK_BLUE);
        target.draw(targetProperty);
        target.playProperty(targetProperty, PropertyColor.GREEN);

        new ActionResolver().resolveForcedDeal(game, forcedDeal, target,
                currentProperty, PropertyColor.DARK_BLUE,
                targetProperty, PropertyColor.GREEN);

        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.GREEN).contains(targetProperty));
        assertTrue(target.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(currentProperty));
        assertTrue(game.getDiscardPile().contains(forcedDeal));
    }

    @Test
    void shouldRejectForcedDealFromCompletePropertySet() {
        ActionCard forcedDeal = new ActionCard("Forced Deal", 3, ActionType.FORCED_DEAL);
        Game game = gameWithDeck(List.of());
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        PropertyCard currentFirst = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        PropertyCard currentSecond = new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE);
        PropertyCard targetProperty = new PropertyCard("Pacific Avenue", 4, PropertyColor.GREEN);
        currentPlayer.draw(currentFirst);
        currentPlayer.playProperty(currentFirst, PropertyColor.DARK_BLUE);
        currentPlayer.draw(currentSecond);
        currentPlayer.playProperty(currentSecond, PropertyColor.DARK_BLUE);
        target.draw(targetProperty);
        target.playProperty(targetProperty, PropertyColor.GREEN);

        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> new ActionResolver().resolveForcedDeal(game, forcedDeal, target,
                        currentFirst, PropertyColor.DARK_BLUE,
                        targetProperty, PropertyColor.GREEN));
    }

    @Test
    void shouldTakeCompleteSetWhenResolvingDealBreaker() {
        ActionCard dealBreaker = new ActionCard("Deal Breaker", 5, ActionType.DEAL_BREAKER);
        Game game = gameWithDeck(List.of());
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        PropertyCard first = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        PropertyCard second = new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE);
        ActionCard house = new ActionCard("House", 3, ActionType.HOUSE);
        target.draw(first);
        target.playProperty(first, PropertyColor.DARK_BLUE);
        target.draw(second);
        target.playProperty(second, PropertyColor.DARK_BLUE);
        target.getBoardState().addImprovement(PropertyColor.DARK_BLUE, house);

        new ActionResolver().resolveDealBreaker(game, dealBreaker, target, PropertyColor.DARK_BLUE);

        assertTrue(target.getBoardState().getProperties(PropertyColor.DARK_BLUE).isEmpty());
        assertTrue(target.getBoardState().getImprovements(PropertyColor.DARK_BLUE).isEmpty());
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(first));
        assertTrue(currentPlayer.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(second));
        assertTrue(currentPlayer.getBoardState().getImprovements(PropertyColor.DARK_BLUE).contains(house));
        assertTrue(game.getDiscardPile().contains(dealBreaker));
    }

    @Test
    void shouldRejectDealBreakerForIncompleteSet() {
        ActionCard dealBreaker = new ActionCard("Deal Breaker", 5, ActionType.DEAL_BREAKER);
        Game game = gameWithDeck(List.of());
        Player target = game.getPlayers().get(1);
        PropertyCard property = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        target.draw(property);
        target.playProperty(property, PropertyColor.DARK_BLUE);

        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> new ActionResolver().resolveDealBreaker(game, dealBreaker, target, PropertyColor.DARK_BLUE));
    }


    @Test
    void shouldCollectRentFromTargetForSelectedColor() {
        RentCard rentCard = new RentCard("Dark Blue / Green Rent", 1,
                Set.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        Game game = gameWithDeck(List.of());
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        MoneyCard payment = new MoneyCard("Money 5M", 5);
        currentPlayer.receivePropertyPayment(new com.monopolydeal.domain.card.PropertyCard(
                "Park Place", 4, PropertyColor.DARK_BLUE), PropertyColor.DARK_BLUE);
        target.draw(payment);
        target.bank(payment);

        new ActionResolver().resolveRent(game, rentCard, PropertyColor.DARK_BLUE, target, List.of(payment));

        assertTrue(currentPlayer.getBank().contains(payment));
        assertTrue(target.getBank().isEmpty());
        assertTrue(game.getDiscardPile().contains(rentCard));
    }

    @Test
    void shouldCollectDoubleRentFromTarget() {
        RentCard rentCard = new RentCard("Dark Blue / Green Rent", 1,
                Set.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        ActionCard doubleRent = new ActionCard("Double The Rent", 1, ActionType.DOUBLE_RENT);
        Game game = gameWithDeck(List.of());
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        MoneyCard five = new MoneyCard("Money 5M", 5);
        MoneyCard one = new MoneyCard("Money 1M", 1);
        currentPlayer.receivePropertyPayment(new com.monopolydeal.domain.card.PropertyCard(
                "Park Place", 4, PropertyColor.DARK_BLUE), PropertyColor.DARK_BLUE);
        target.draw(five);
        target.bank(five);
        target.draw(one);
        target.bank(one);

        new ActionResolver().resolveDoubleRent(game, rentCard, doubleRent,
                PropertyColor.DARK_BLUE, target, List.of(five, one));

        assertTrue(currentPlayer.getBank().contains(five));
        assertTrue(currentPlayer.getBank().contains(one));
        assertTrue(target.getBank().isEmpty());
        assertTrue(game.getDiscardPile().contains(rentCard));
        assertTrue(game.getDiscardPile().contains(doubleRent));
    }

    @Test
    void shouldCollectTwoFromEveryOtherPlayerWhenResolvingBirthday() {
        ActionCard birthday = new ActionCard("It's My Birthday", 2, ActionType.BIRTHDAY);
        Game game = gameWithPlayers(List.of(new HumanPlayer("Alice"), new HumanPlayer("Bob"), new HumanPlayer("Cara")));
        Player currentPlayer = game.getCurrentPlayer();
        Player bob = game.getPlayers().get(1);
        Player cara = game.getPlayers().get(2);
        MoneyCard bobPayment = new MoneyCard("Money 2M", 2);
        MoneyCard caraPayment = new MoneyCard("Money 2M", 2);
        bob.draw(bobPayment);
        bob.bank(bobPayment);
        cara.draw(caraPayment);
        cara.bank(caraPayment);

        new ActionResolver().resolveBirthday(game, birthday, Map.of(
                bob, List.of(bobPayment),
                cara, List.of(caraPayment)));

        assertTrue(currentPlayer.getBank().contains(bobPayment));
        assertTrue(currentPlayer.getBank().contains(caraPayment));
        assertTrue(bob.getBank().isEmpty());
        assertTrue(cara.getBank().isEmpty());
        assertTrue(game.getDiscardPile().contains(birthday));
    }

    private Game gameWithDeck(List<com.monopolydeal.domain.card.Card> cards) {
        return new Game(List.of(new HumanPlayer("Alice"), new HumanPlayer("Bob")), new Deck(cards));
    }

    private Game gameWithPlayers(List<Player> players) {
        return new Game(players, new Deck(List.of()));
    }
}
