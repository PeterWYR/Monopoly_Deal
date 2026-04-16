package com.monopolydeal.controller;

import com.monopolydeal.domain.Game;
import com.monopolydeal.facade.GameFacade;

import java.util.List;

public class GameController {
    private final GameFacade gameFacade;

    public GameController(GameFacade gameFacade) {
        this.gameFacade = gameFacade;
    }

    public Game startGame(List<String> playerNames) {
        return gameFacade.startNewGame(playerNames);
    }

    public void drawForCurrentPlayer() {
        gameFacade.drawForCurrentPlayer();
    }

    public void endTurn() {
        gameFacade.endTurn();
    }
}
