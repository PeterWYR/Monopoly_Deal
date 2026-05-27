package com.monopolydeal.app;

import com.monopolydeal.controller.LocalGameController;
import com.monopolydeal.facade.GameFacade;
import com.monopolydeal.observer.GameEventPublisher;
import com.monopolydeal.service.DeckFactory;
import com.monopolydeal.service.TurnManager;
import com.monopolydeal.ui.gui.GuiApplication;

public class Main {
    public static void main(String[] args) {
        GameEventPublisher eventPublisher = new GameEventPublisher();
        eventPublisher.subscribe(event -> System.out.println(event.message()));

        GameFacade gameFacade = new GameFacade(new DeckFactory(), new TurnManager(), eventPublisher);
        LocalGameController gameController = new LocalGameController(gameFacade);
        new GuiApplication(gameController).launch();
    }
}
