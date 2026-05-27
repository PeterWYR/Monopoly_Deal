package com.monopolydeal.ui.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

final class GuiStartScreen {
    private GuiStartScreen() {
    }

    static VBox create(Consumer<List<String>> onStartGame) {
        VBox hero = new VBox(24);
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setPadding(new Insets(72));
        GuiStyles.applyStartScreen(hero);

        Label badge = new Label("JavaFX Monopoly Deal");
        GuiStyles.applyStartBadge(badge);
        Label title = new Label("Monopoly Deal");
        GuiStyles.applyStartTitle(title);
        Label subtitle = new Label("A polished desktop table for the full core game: properties, rent, deals, payments, reactions, and turn flow.");
        subtitle.setMaxWidth(620);
        GuiStyles.applyStartSubtitle(subtitle);

        TextField playerOne = playerField("Alice");
        TextField playerTwo = playerField("Bob");
        TextField playerThree = playerField("");

        HBox form = new HBox(12, playerOne, playerTwo, playerThree);
        form.setAlignment(Pos.CENTER_LEFT);

        HBox highlights = new HBox(12,
                startFeature("3 sets", "Win condition"),
                startFeature("3 actions", "Per turn"),
                startFeature("2-3 players", "Quick setup"));
        highlights.setAlignment(Pos.CENTER_LEFT);

        Button start = new Button("Start Game");
        GuiStyles.applyPrimaryButton(start);
        start.setMinHeight(48);
        start.setPadding(new Insets(0, 24, 0, 24));
        start.setOnAction(event -> startGame(onStartGame, playerOne, playerTwo, playerThree));

        Label setupLabel = new Label("Players");
        setupLabel.setStyle("-fx-font-size: 13; -fx-font-weight: 900; -fx-text-fill: rgba(255,255,255,0.72);");

        VBox panel = new VBox(18, badge, title, subtitle, highlights, setupLabel, form, start);
        panel.setMaxWidth(760);
        hero.getChildren().add(panel);
        return hero;
    }

    private static void startGame(Consumer<List<String>> onStartGame, TextField... playerFields) {
        List<String> names = new ArrayList<>();
        for (TextField playerField : playerFields) {
            addName(names, playerField);
        }
        if (names.size() < 2) {
            GuiDialogs.showError("Game requires at least two players.");
            return;
        }
        onStartGame.accept(names);
    }

    private static VBox startFeature(String value, String label) {
        Label valueLabel = new Label(value);
        GuiStyles.applyFeatureValue(valueLabel);
        Label labelText = new Label(label);
        GuiStyles.applyFeatureLabel(labelText);
        VBox box = new VBox(3, valueLabel, labelText);
        GuiStyles.applyFeatureBox(box);
        box.setMinWidth(128);
        return box;
    }

    private static TextField playerField(String text) {
        TextField field = new TextField(text);
        field.setPromptText("Player name");
        field.setPrefWidth(190);
        field.setMinHeight(44);
        GuiStyles.applyPlayerField(field);
        return field;
    }

    private static void addName(List<String> names, TextField field) {
        String value = field.getText();
        if (value != null && !value.isBlank()) {
            names.add(value.trim());
        }
    }
}
