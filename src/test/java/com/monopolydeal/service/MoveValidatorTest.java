package com.monopolydeal.service;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.MoneyCard;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.RentCard;
import com.monopolydeal.domain.card.WildCard;
import com.monopolydeal.domain.player.HumanPlayer;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoveValidatorTest {

    private final MoveValidator validator = new MoveValidator();

    @Test
    void shouldValidateBasicCardPlayRules() {
        Game game = actionGame();
        Player currentPlayer = game.getCurrentPlayer();
        Card money = new MoneyCard("Money 2M", 2);
        Card property = new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE);
        Card wild = new WildCard("Dark Blue / Green Wild", 4,
                EnumSet.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        currentPlayer.draw(money);
        currentPlayer.draw(property);
        currentPlayer.draw(wild);

        assertTrue(validator.canPlayCardToBank(game, money));
        assertFalse(validator.canPlayCardToBank(game, property));
        assertTrue(validator.canPlayProperty(game, property, PropertyColor.DARK_BLUE));
        assertFalse(validator.canPlayProperty(game, property, PropertyColor.GREEN));
        assertTrue(validator.canPlayProperty(game, wild, PropertyColor.GREEN));
        assertFalse(validator.canPlayProperty(game, wild, PropertyColor.YELLOW));
    }

    @Test
    void shouldValidateHouseAndHotelRules() {
        Game game = actionGame();
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard house = new ActionCard("House", 3, ActionType.HOUSE);
        ActionCard hotel = new ActionCard("Hotel", 4, ActionType.HOTEL);
        currentPlayer.draw(house);
        currentPlayer.draw(hotel);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);

        assertFalse(validator.canPlayHouse(game, house, PropertyColor.DARK_BLUE));

        currentPlayer.receivePropertyPayment(new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        assertTrue(validator.canPlayHouse(game, house, PropertyColor.DARK_BLUE));
        assertFalse(validator.canPlayHotel(game, hotel, PropertyColor.DARK_BLUE));

        currentPlayer.getBoardState().addImprovement(PropertyColor.DARK_BLUE, house);
        assertTrue(validator.canPlayHotel(game, hotel, PropertyColor.DARK_BLUE));
    }

    @Test
    void shouldRejectHouseOnCompleteRailroadOrUtilitySets() {
        Game game = actionGame();
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard house = new ActionCard("House", 3, ActionType.HOUSE);
        currentPlayer.draw(house);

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

        assertFalse(validator.canPlayHouse(game, house, PropertyColor.RAILROAD));
        assertFalse(validator.canPlayHouse(game, house, PropertyColor.UTILITY));
    }

    @Test
    void shouldValidateRentAndDoubleRentRules() {
        Game game = actionGame();
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        RentCard rent = new RentCard("Dark Blue / Green Rent", 1,
                Set.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        ActionCard doubleRent = new ActionCard("Double The Rent", 1, ActionType.DOUBLE_RENT);
        currentPlayer.draw(rent);
        currentPlayer.draw(doubleRent);

        assertFalse(validator.canPlayRent(game, rent, PropertyColor.DARK_BLUE, target));

        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        assertTrue(validator.canPlayRent(game, rent, PropertyColor.DARK_BLUE, target));
        assertFalse(validator.canPlayRent(game, rent, PropertyColor.RED, target));
        assertTrue(validator.canPlayDoubleRent(game, rent, doubleRent, PropertyColor.DARK_BLUE, target));

        game.incrementActionsPlayedThisTurn();
        game.incrementActionsPlayedThisTurn();
        assertFalse(validator.canPlayDoubleRent(game, rent, doubleRent, PropertyColor.DARK_BLUE, target));
    }

    @Test
    void shouldValidateSlyDealAndForcedDealRules() {
        Game game = actionGame();
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard slyDeal = new ActionCard("Sly Deal", 3, ActionType.SLY_DEAL);
        ActionCard forcedDeal = new ActionCard("Forced Deal", 3, ActionType.FORCED_DEAL);
        Card currentProperty = new PropertyCard("Pacific Avenue", 4, PropertyColor.GREEN);
        Card targetProperty = new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE);
        currentPlayer.draw(slyDeal);
        currentPlayer.draw(forcedDeal);
        currentPlayer.draw(currentProperty);
        currentPlayer.playProperty(currentProperty, PropertyColor.GREEN);
        target.draw(targetProperty);
        target.playProperty(targetProperty, PropertyColor.DARK_BLUE);

        assertTrue(validator.canPlaySlyDeal(game, slyDeal, target, targetProperty, PropertyColor.DARK_BLUE));
        assertTrue(validator.canPlayForcedDeal(game, forcedDeal, target,
                currentProperty, PropertyColor.GREEN,
                targetProperty, PropertyColor.DARK_BLUE));

        target.receivePropertyPayment(new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        assertFalse(validator.canPlaySlyDeal(game, slyDeal, target, targetProperty, PropertyColor.DARK_BLUE));
        assertFalse(validator.canPlayForcedDeal(game, forcedDeal, target,
                currentProperty, PropertyColor.GREEN,
                targetProperty, PropertyColor.DARK_BLUE));
    }

    @Test
    void shouldValidateDealBreakerAndJustSayNoRules() {
        Game game = actionGame();
        Player currentPlayer = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        ActionCard dealBreaker = new ActionCard("Deal Breaker", 5, ActionType.DEAL_BREAKER);
        ActionCard justSayNo = new ActionCard("Just Say No", 4, ActionType.JUST_SAY_NO);
        currentPlayer.draw(dealBreaker);
        target.draw(justSayNo);
        target.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);

        assertFalse(validator.canPlayDealBreaker(game, dealBreaker, target, PropertyColor.DARK_BLUE));
        assertTrue(validator.canPlayJustSayNo(game, dealBreaker, target, justSayNo));

        target.receivePropertyPayment(new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        assertTrue(validator.canPlayDealBreaker(game, dealBreaker, target, PropertyColor.DARK_BLUE));
        assertFalse(validator.canPlayJustSayNo(game,
                new ActionCard("Pass Go", 1, ActionType.PASS_GO), target, justSayNo));
    }

    private Game actionGame() {
        Game game = new Game(
                List.of(new HumanPlayer("Alice"), new HumanPlayer("Bob")),
                new DeckFactory().createPlayableDeck());
        new TurnManager().startGame(game);
        new TurnManager().drawForTurn(game);
        game.getCurrentPlayer().getHand().forEach(game.getCurrentPlayer()::bank);
        return game;
    }
}
