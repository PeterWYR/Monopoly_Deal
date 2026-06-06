package com.monopolydeal.controller;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.List;
import java.util.Map;

/**
 * The boundary the UI talks to, listing every move a player can make. This abstraction lets the
 * same UI run in two modes: {@link LocalGameController} drives the game in-process, while the
 * network client provides a remote implementation that sends the same calls to a server. The UI
 * depends only on this interface, never on which one is behind it.
 */
public interface GameController {
    Game startGame(List<String> playerNames);

    Game getGame();

    void drawForCurrentPlayer();

    void playCardToBank(Card card);

    void playProperty(Card card, PropertyColor color);

    void playActionCard(ActionCard actionCard);

    void playHouse(ActionCard houseCard, PropertyColor color);

    void playHotel(ActionCard hotelCard, PropertyColor color);

    void playDebtCollector(ActionCard actionCard, Player target, List<Card> paymentCards);

    void playSlyDeal(ActionCard actionCard, Player target, Card stolenProperty, PropertyColor destinationColor);

    void playForcedDeal(ActionCard actionCard, Player target,
                        Card currentPlayerProperty, PropertyColor targetDestinationColor,
                        Card targetProperty, PropertyColor currentPlayerDestinationColor);

    void playDealBreaker(ActionCard actionCard, Player target, PropertyColor color);

    void playJustSayNo(ActionCard canceledActionCard, Player responder, ActionCard justSayNoCard);

    void playDoubleRentWithJustSayNo(ActionCard rentCard, ActionCard doubleRentCard,
                                     Player responder, ActionCard justSayNoCard);

    void playRent(ActionCard rentCard, PropertyColor color, Player target, List<Card> paymentCards);

    void playDoubleRent(ActionCard rentCard, ActionCard doubleRentCard,
                        PropertyColor color, Player target, List<Card> paymentCards);

    void playBirthday(ActionCard actionCard, Map<Player, List<Card>> paymentsByPlayer);

    void endTurn();

    void discardCard(Card card);
}
