package com.monopolydeal.controller;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.facade.GameFacade;

import java.util.List;
import java.util.Map;

/**
 * Single-machine implementation of {@link GameController}: every call is forwarded straight to
 * the in-process {@link GameFacade}. Used for local (hot-seat) play; the networked mode swaps in
 * a different implementation that sends the same calls to a server instead.
 */
public class LocalGameController implements GameController {
    private final GameFacade gameFacade;

    public LocalGameController(GameFacade gameFacade) {
        this.gameFacade = gameFacade;
    }

    @Override
    public Game startGame(List<String> playerNames) {
        return gameFacade.startNewGame(playerNames);
    }

    @Override
    public Game getGame() {
        return gameFacade.getGame();
    }

    @Override
    public void drawForCurrentPlayer() {
        gameFacade.drawForCurrentPlayer();
    }

    @Override
    public void playCardToBank(Card card) {
        gameFacade.playCardToBank(card);
    }

    @Override
    public void playProperty(Card card, PropertyColor color) {
        gameFacade.playProperty(card, color);
    }

    @Override
    public void playActionCard(ActionCard actionCard) {
        gameFacade.playActionCard(actionCard);
    }

    @Override
    public void playHouse(ActionCard houseCard, PropertyColor color) {
        gameFacade.playHouse(houseCard, color);
    }

    @Override
    public void playHotel(ActionCard hotelCard, PropertyColor color) {
        gameFacade.playHotel(hotelCard, color);
    }

    @Override
    public void playDebtCollector(ActionCard actionCard, Player target, List<Card> paymentCards) {
        gameFacade.playDebtCollector(actionCard, target, paymentCards);
    }

    @Override
    public void playSlyDeal(ActionCard actionCard, Player target, Card stolenProperty, PropertyColor destinationColor) {
        gameFacade.playSlyDeal(actionCard, target, stolenProperty, destinationColor);
    }

    @Override
    public void playForcedDeal(ActionCard actionCard, Player target,
                               Card currentPlayerProperty, PropertyColor targetDestinationColor,
                               Card targetProperty, PropertyColor currentPlayerDestinationColor) {
        gameFacade.playForcedDeal(actionCard, target,
                currentPlayerProperty, targetDestinationColor,
                targetProperty, currentPlayerDestinationColor);
    }

    @Override
    public void playDealBreaker(ActionCard actionCard, Player target, PropertyColor color) {
        gameFacade.playDealBreaker(actionCard, target, color);
    }

    @Override
    public void playJustSayNo(ActionCard canceledActionCard, Player responder, ActionCard justSayNoCard) {
        gameFacade.playJustSayNo(canceledActionCard, responder, justSayNoCard);
    }

    @Override
    public void playDoubleRentWithJustSayNo(ActionCard rentCard, ActionCard doubleRentCard,
                                            Player responder, ActionCard justSayNoCard) {
        gameFacade.playDoubleRentWithJustSayNo(rentCard, doubleRentCard, responder, justSayNoCard);
    }

    @Override
    public void playRent(ActionCard rentCard, PropertyColor color, Player target, List<Card> paymentCards) {
        gameFacade.playRent(rentCard, color, target, paymentCards);
    }

    @Override
    public void playDoubleRent(ActionCard rentCard, ActionCard doubleRentCard,
                               PropertyColor color, Player target, List<Card> paymentCards) {
        gameFacade.playDoubleRent(rentCard, doubleRentCard, color, target, paymentCards);
    }

    @Override
    public void playBirthday(ActionCard actionCard, Map<Player, List<Card>> paymentsByPlayer) {
        gameFacade.playBirthday(actionCard, paymentsByPlayer);
    }

    @Override
    public void endTurn() {
        gameFacade.endTurn();
    }

    @Override
    public void discardCard(Card card) {
        gameFacade.discardCard(card);
    }
}
