package com.monopolydeal.ui.gui;

import com.monopolydeal.controller.GameController;
import javafx.application.Application;

import java.util.Objects;

public class GuiApplication {
    private final GameController gameController;

    public GuiApplication(GameController gameController) {
        this.gameController = Objects.requireNonNull(gameController, "gameController");
    }

    public void launch() {
        MonopolyDealFxApplication.setGameController(gameController);
        Application.launch(MonopolyDealFxApplication.class);
    }
}
