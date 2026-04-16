package com.monopolydeal.ui.cli;

import com.monopolydeal.controller.GameController;

import java.util.List;

public class CliApplication {
    private final GameController gameController;

    public CliApplication(GameController gameController) {
        this.gameController = gameController;
    }

    public void runDemoGame() {
        gameController.startGame(List.of("Player 1", "Player 2"));
    }
}
