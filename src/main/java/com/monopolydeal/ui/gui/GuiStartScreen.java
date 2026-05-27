package com.monopolydeal.ui.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

final class GuiStartScreen {
    private GuiStartScreen() {
    }

    static VBox create(Consumer<List<String>> onStartLocal,
                       BiConsumer<String, String> onJoinServer) {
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

        // --- Local Game section ---
        Label localLabel = new Label("Local Game");
        localLabel.setStyle("-fx-font-size: 16; -fx-font-weight: 900; -fx-text-fill: #f0c040;");

        TextField playerOne = playerField("Alice");
        TextField playerTwo = playerField("Bob");
        TextField playerThree = playerField("");

        HBox form = new HBox(12, playerOne, playerTwo, playerThree);
        form.setAlignment(Pos.CENTER_LEFT);

        Button startLocal = new Button("Start Local Game");
        GuiStyles.applyPrimaryButton(startLocal);
        startLocal.setMinHeight(44);
        startLocal.setPadding(new Insets(0, 20, 0, 20));
        startLocal.setOnAction(event -> startGame(onStartLocal, playerOne, playerTwo, playerThree));

        HBox highlights = new HBox(12,
                startFeature("3 sets", "Win condition"),
                startFeature("3 actions", "Per turn"),
                startFeature("2-3 players", "Quick setup"));
        highlights.setAlignment(Pos.CENTER_LEFT);

        VBox localSection = new VBox(12, localLabel, highlights, form, startLocal);
        localSection.setPadding(new Insets(0));
        localSection.setMaxWidth(760);

        // --- Network section ---
        Separator sep = new Separator();
        sep.setMaxWidth(760);
        sep.setStyle("-fx-background-color: rgba(255,255,255,0.15);");

        Label networkLabel = new Label("Join Server");
        networkLabel.setStyle("-fx-font-size: 16; -fx-font-weight: 900; -fx-text-fill: #4ecdc4;");

        TextField serverField = new TextField("localhost:8080");
        serverField.setPromptText("Server address (host:port/room)");
        serverField.setPrefWidth(240);
        serverField.setMinHeight(44);
        GuiStyles.applyPlayerField(serverField);

        TextField nameField = playerField("Player");
        nameField.setPromptText("Your name");
        nameField.setPrefWidth(180);

        HBox networkForm = new HBox(12, serverField, nameField);
        networkForm.setAlignment(Pos.CENTER_LEFT);

        Label networkHint = new Label("Enter server address (host:port[/room]) and your name to connect.");
        networkHint.setStyle("-fx-font-size: 13; -fx-text-fill: rgba(255,255,255,0.55);");

        Button connectButton = new Button("Connect & Join");
        GuiStyles.applyPrimaryButton(connectButton);
        connectButton.setMinHeight(44);
        connectButton.setPadding(new Insets(0, 20, 0, 20));
        connectButton.setStyle(connectButton.getStyle()
                + "-fx-background-color: linear-gradient(to bottom, #4ecdc4, #3dbdb5);");
        connectButton.setOnAction(event -> {
            String server = serverField.getText().trim();
            String name = nameField.getText().trim();
            if (server.isEmpty() || name.isEmpty()) {
                GuiDialogs.showError("Please enter both server address and your name.");
                return;
            }
            onJoinServer.accept(server, name);
        });

        VBox networkSection = new VBox(12, networkLabel, networkHint, networkForm, connectButton);
        networkSection.setPadding(new Insets(0));
        networkSection.setMaxWidth(760);

        VBox panel = new VBox(22, badge, title, subtitle,
                localSection, sep, networkSection);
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
