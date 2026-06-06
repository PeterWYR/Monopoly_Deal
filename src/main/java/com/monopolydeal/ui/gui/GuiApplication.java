package com.monopolydeal.ui.gui;

import com.monopolydeal.controller.GameController;
import javafx.application.Application;

import java.util.Objects;

/**
 * Thin launcher that wires a chosen {@link GameController} into the JavaFX app and starts it.
 * It exists so callers can pass a controller (JavaFX's {@code Application.launch} can't take args).
 */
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
