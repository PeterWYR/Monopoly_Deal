package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.RentCard;
import com.monopolydeal.domain.player.HumanPlayer;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.service.DeckFactory;
import com.monopolydeal.service.TurnManager;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuiMoveAvailabilityTest {

    @Test
    void shouldOnlyOfferOwnedColorsSupportedBySelectedRentCard() {
        Game game = actionGame();
        Player currentPlayer = game.getCurrentPlayer();
        RentCard rentCard = new RentCard("Red / Yellow Rent", 1,
                Set.of(PropertyColor.RED, PropertyColor.YELLOW));
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        currentPlayer.receivePropertyPayment(new PropertyCard("Fleet Street", 3, PropertyColor.RED),
                PropertyColor.RED);

        assertEquals(List.of(PropertyColor.RED),
                GuiMoveAvailability.chargeableRentColors(currentPlayer, rentCard));
    }

    @Test
    void shouldNotOfferTwoColorRentCardWhenPlayerOwnsNeitherSupportedColor() {
        Game game = actionGame();
        Player currentPlayer = game.getCurrentPlayer();
        RentCard invalidRentCard = new RentCard("Red / Yellow Rent", 1,
                Set.of(PropertyColor.RED, PropertyColor.YELLOW));
        RentCard validRentCard = new RentCard("Dark Blue / Green Rent", 1,
                Set.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        ActionCard doubleRent = new ActionCard("Double The Rent", 1, ActionType.DOUBLE_RENT);
        currentPlayer.draw(invalidRentCard);
        currentPlayer.draw(validRentCard);
        currentPlayer.draw(doubleRent);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);

        assertEquals(List.of(validRentCard), GuiMoveAvailability.chargeableRentCards(game, doubleRent));
    }

    @Test
    void shouldDisableDoubleRentWhenOnlyRentCardHasNoMatchingOwnedColor() {
        Game game = actionGame();
        Player currentPlayer = game.getCurrentPlayer();
        RentCard invalidRentCard = new RentCard("Red / Yellow Rent", 1,
                Set.of(PropertyColor.RED, PropertyColor.YELLOW));
        ActionCard doubleRent = new ActionCard("Double The Rent", 1, ActionType.DOUBLE_RENT);
        currentPlayer.draw(invalidRentCard);
        currentPlayer.draw(doubleRent);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);

        assertFalse(GuiMoveAvailability.controlsFor(game, doubleRent).action());
    }

    @Test
    void shouldOfferEveryEligibleCompleteSetWhenBuildingHouse() {
        Game game = actionGame();
        Player currentPlayer = game.getCurrentPlayer();
        ActionCard house = new ActionCard("House", 3, ActionType.HOUSE);
        currentPlayer.draw(house);
        completeDarkBlue(currentPlayer);
        completeBrown(currentPlayer);
        completeRailroad(currentPlayer);

        assertEquals(List.of(PropertyColor.BROWN, PropertyColor.DARK_BLUE),
                GuiMoveAvailability.buildableImprovementColors(game, house, ActionType.HOUSE));
        assertTrue(GuiMoveAvailability.controlsFor(game, house).action());
    }

    private Game actionGame() {
        Game game = new Game(
                List.of(new HumanPlayer("Alice"), new HumanPlayer("Bob")),
                new DeckFactory().createPlayableDeck());
        TurnManager turnManager = new TurnManager();
        turnManager.startGame(game);
        turnManager.drawForTurn(game);
        for (Card card : game.getCurrentPlayer().getHand()) {
            game.getCurrentPlayer().bank(card);
        }
        return game;
    }

    private void completeDarkBlue(Player player) {
        player.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        player.receivePropertyPayment(new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
    }

    private void completeBrown(Player player) {
        player.receivePropertyPayment(new PropertyCard("Old Kent Road", 1, PropertyColor.BROWN),
                PropertyColor.BROWN);
        player.receivePropertyPayment(new PropertyCard("Whitechapel Road", 1, PropertyColor.BROWN),
                PropertyColor.BROWN);
    }

    private void completeRailroad(Player player) {
        player.receivePropertyPayment(new PropertyCard("King's Cross Station", 2, PropertyColor.RAILROAD),
                PropertyColor.RAILROAD);
        player.receivePropertyPayment(new PropertyCard("Marylebone Station", 2, PropertyColor.RAILROAD),
                PropertyColor.RAILROAD);
        player.receivePropertyPayment(new PropertyCard("Fenchurch St Station", 2, PropertyColor.RAILROAD),
                PropertyColor.RAILROAD);
        player.receivePropertyPayment(new PropertyCard("Liverpool St Station", 2, PropertyColor.RAILROAD),
                PropertyColor.RAILROAD);
    }
}
