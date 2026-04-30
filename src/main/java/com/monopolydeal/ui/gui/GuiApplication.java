package com.monopolydeal.ui.gui;

import com.monopolydeal.controller.GameController;

public class GuiApplication {
    private final GameController gameController;

    public GuiApplication(GameController gameController) {
        this.gameController = gameController;
    }

    public void launch() {
        if (gameController == null) {
            throw new IllegalArgumentException("Game controller is required");
        }
        throw new UnsupportedOperationException("GUI will be implemented after the core game engine is stable");
    }
}
