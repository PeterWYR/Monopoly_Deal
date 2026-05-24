package com.monopolydeal.controller;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.facade.GameFacade;

import java.util.List;
import java.util.Map;

public class GameController {
    private final GameFacade gameFacade;

    public GameController(GameFacade gameFacade) {
        this.gameFacade = gameFacade;
    }

    public Game startGame(List<String> playerNames) {
        return gameFacade.startNewGame(playerNames);
    }

    public Game getGame() {
        return gameFacade.getGame();
    }

    public void drawForCurrentPlayer() {
        gameFacade.drawForCurrentPlayer();
    }

    public void playCardToBank(Card card) {
        gameFacade.playCardToBank(card);
    }

    public void playProperty(Card card, PropertyColor color) {
        gameFacade.playProperty(card, color);
    }

    public void playActionCard(ActionCard actionCard) {
        gameFacade.playActionCard(actionCard);
    }

    public void playHouse(ActionCard houseCard, PropertyColor color) {
        gameFacade.playHouse(houseCard, color);
    }

    public void playHotel(ActionCard hotelCard, PropertyColor color) {
        gameFacade.playHotel(hotelCard, color);
    }

    public void playDebtCollector(ActionCard actionCard, Player target, List<Card> paymentCards) {
        gameFacade.playDebtCollector(actionCard, target, paymentCards);
    }

    public void playSlyDeal(ActionCard actionCard, Player target, Card stolenProperty, PropertyColor destinationColor) {
        gameFacade.playSlyDeal(actionCard, target, stolenProperty, destinationColor);
    }
    public void playForcedDeal(ActionCard actionCard, Player target,
                               Card currentPlayerProperty, PropertyColor targetDestinationColor,
                               Card targetProperty, PropertyColor currentPlayerDestinationColor) {
        gameFacade.playForcedDeal(actionCard, target,
                currentPlayerProperty, targetDestinationColor,
                targetProperty, currentPlayerDestinationColor);
    }

    public void playDealBreaker(ActionCard actionCard, Player target, PropertyColor color) {
        gameFacade.playDealBreaker(actionCard, target, color);
    }

    public void playJustSayNo(ActionCard canceledActionCard, Player responder, ActionCard justSayNoCard) {
        gameFacade.playJustSayNo(canceledActionCard, responder, justSayNoCard);
    }

    public void playDoubleRentWithJustSayNo(ActionCard rentCard, ActionCard doubleRentCard,
                                            Player responder, ActionCard justSayNoCard) {
        gameFacade.playDoubleRentWithJustSayNo(rentCard, doubleRentCard, responder, justSayNoCard);
    }

    public void playRent(ActionCard rentCard, PropertyColor color, Player target, List<Card> paymentCards) {
        gameFacade.playRent(rentCard, color, target, paymentCards);
    }

    public void playDoubleRent(ActionCard rentCard, ActionCard doubleRentCard,
                               PropertyColor color, Player target, List<Card> paymentCards) {
        gameFacade.playDoubleRent(rentCard, doubleRentCard, color, target, paymentCards);
    }

    public void playBirthday(ActionCard actionCard, Map<Player, List<Card>> paymentsByPlayer) {
        gameFacade.playBirthday(actionCard, paymentsByPlayer);
    }

    public void endTurn() {
        gameFacade.endTurn();
    }

    public void discardCard(Card card) {
        gameFacade.discardCard(card);
    }
}
