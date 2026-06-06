package com.monopolydeal.ui.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * The opening screen where the player picks a mode — local (hotseat) or network (join an online
 * room) — and enters player/connection details before the game table is shown.
 */
final class GuiStartScreen {
    private enum Mode {
        LOCAL("Local", "Play on this computer", "single-player / hotseat on this machine"),
        NETWORK("Network", "Connect to a server", "join an online server room");

        final String label;
        final String summary;
        final String optionText;

        Mode(String label, String summary, String optionText) {
            this.label = label;
            this.summary = summary;
            this.optionText = optionText;
        }

        @Override
        public String toString() {
            return label + " — " + optionText;
        }
    }

    private final VBox hero;
    private final Consumer<List<String>> onStartLocal;
    private final BiConsumer<String, String> onJoinServer;
    private final BiConsumer<Integer, String> onHostServer;
    private Mode mode = Mode.LOCAL;

    private GuiStartScreen(Consumer<List<String>> onStartLocal,
                           BiConsumer<String, String> onJoinServer,
                           BiConsumer<Integer, String> onHostServer) {
        this.onStartLocal = onStartLocal;
        this.onJoinServer = onJoinServer;
        this.onHostServer = onHostServer;
        this.hero = new VBox();
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setPadding(new Insets(72));
        GuiStyles.applyStartScreen(hero);
    }
    static VBox create(Consumer<List<String>> onStartLocal,
                       BiConsumer<String, String> onJoinServer,
                       BiConsumer<Integer, String> onHostServer) {
        GuiStartScreen screen = new GuiStartScreen(onStartLocal, onJoinServer, onHostServer);
        screen.showMenu();
        return screen.hero;
    }

    private void setContent(Region view) {
        hero.getChildren().setAll(view);
    }

    // --- Main menu ---------------------------------------------------------

    private void showMenu() {
        Label badge = new Label("JavaFX Monopoly Deal");
        GuiStyles.applyStartBadge(badge);
        Label title = new Label("Monopoly Deal");
        GuiStyles.applyStartTitle(title);
        Label subtitle = new Label("A polished desktop table for the full core game: properties, rent, deals, payments, reactions, and turn flow.");
        subtitle.setMaxWidth(620);
        GuiStyles.applyStartSubtitle(subtitle);

        HBox highlights = new HBox(12,
                startFeature("3 sets", "Win condition"),
                startFeature("3 actions", "Per turn"),
                startFeature("2-3 players", "Quick setup"));
        highlights.setAlignment(Pos.CENTER_LEFT);

        Label modeChip = new Label("Mode: " + mode.label + " — " + mode.summary);
        GuiStyles.applyStartBadge(modeChip);

        Button startGame = new Button("Start Game");
        GuiStyles.applyPrimaryButton(startGame);
        startGame.setMinHeight(48);
        startGame.setMinWidth(180);
        startGame.setPadding(new Insets(0, 24, 0, 24));
        startGame.setOnAction(event -> {
            if (mode == Mode.NETWORK) {
                showNetworkSetup();
            } else {
                showLocalSetup();
            }
        });

        Button options = new Button("Options");
        GuiStyles.applySecondaryButton(options);
        options.setMinHeight(48);
        options.setMinWidth(140);
        options.setPadding(new Insets(0, 24, 0, 24));
        options.setOnAction(event -> openOptions());

        HBox buttons = new HBox(14, startGame, options);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox panel = new VBox(22, badge, title, subtitle, highlights, modeChip, buttons);
        panel.setMaxWidth(760);
        setContent(panel);
    }

    private void openOptions() {
        ChoiceDialog<Mode> dialog = new ChoiceDialog<>(mode, List.of(Mode.values()));
        GuiStyles.applyDialogPane(dialog.getDialogPane());
        dialog.setTitle("Options");
        dialog.setHeaderText("Game Mode");
        dialog.setContentText("Choose how to play");
        dialog.showAndWait().ifPresent(selected -> {
            mode = selected;
            showMenu();
        });
    }

    // --- Local setup -------------------------------------------------------

    private void showLocalSetup() {
        Label heading = new Label("Local Game");
        GuiStyles.applyStartTitle(heading);
        Label subtitle = new Label("Add 2-3 players sharing this computer, then start the table.");
        subtitle.setMaxWidth(620);
        GuiStyles.applyStartSubtitle(subtitle);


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

        VBox panel = new VBox(22, backRow(), heading, subtitle, form, startLocal);
        panel.setMaxWidth(760);
        setContent(panel);
    }
    // --- Network setup -----------------------------------------------------

    private void showNetworkSetup() {
        Label heading = new Label("Network Game");
        GuiStyles.applyStartTitle(heading);
        Label subtitle = new Label("Host a room on this computer for friends to join, or join an existing room.");
        subtitle.setMaxWidth(620);
        GuiStyles.applyStartSubtitle(subtitle);

        VBox panel = new VBox(22, backRow(), heading, subtitle,
                buildHostSection(), networkSeparator(), buildJoinSection());
        panel.setMaxWidth(760);
        setContent(panel);
    }

    private VBox buildHostSection() {
        Label label = new Label("Host a Room");
        label.setStyle("-fx-font-size: 16; -fx-font-weight: 900; -fx-text-fill: #f0c040;");

        Label hint = new Label("Start a server on this computer. Your connection address will be shown so others can join.");
        hint.setMaxWidth(620);
        hint.setStyle("-fx-font-size: 13; -fx-text-fill: rgba(255,255,255,0.55);");

        TextField portField = new TextField("8080");
        portField.setPromptText("Port");
        portField.setPrefWidth(120);
        portField.setMinHeight(44);
        GuiStyles.applyPlayerField(portField);

        TextField nameField = playerField("Host");
        nameField.setPromptText("Your name");
        nameField.setPrefWidth(180);

        HBox form = new HBox(12, portField, nameField);
        form.setAlignment(Pos.CENTER_LEFT);

        Button hostButton = new Button("Host Room");
        GuiStyles.applyPrimaryButton(hostButton);
        hostButton.setMinHeight(44);
        hostButton.setPadding(new Insets(0, 20, 0, 20));
        hostButton.setOnAction(event -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                GuiDialogs.showError("Please enter your name.");
                return;
            }
            int port;
            try {
                port = Integer.parseInt(portField.getText().trim());
            } catch (NumberFormatException e) {
                GuiDialogs.showError("Invalid port number.");
                return;
            }
            if (port < 1 || port > 65535) {
                GuiDialogs.showError("Port must be between 1 and 65535.");
                return;
            }
            onHostServer.accept(port, name);
        });

        return new VBox(12, label, hint, form, hostButton);
    }

    private VBox buildJoinSection() {
        Label label = new Label("Join a Room");
        label.setStyle("-fx-font-size: 16; -fx-font-weight: 900; -fx-text-fill: #4ecdc4;");

        TextField serverField = new TextField("localhost:8080");
        serverField.setPromptText("Server address (host:port/room)");
        serverField.setPrefWidth(240);
        serverField.setMinHeight(44);
        GuiStyles.applyPlayerField(serverField);

        TextField nameField = playerField("Player");
        nameField.setPromptText("Your name");
        nameField.setPrefWidth(180);

        HBox form = new HBox(12, serverField, nameField);
        form.setAlignment(Pos.CENTER_LEFT);


        Label hint = new Label("Enter server address (host:port[/room]) and your name to connect.");
        hint.setStyle("-fx-font-size: 13; -fx-text-fill: rgba(255,255,255,0.55);");

        Button connectButton = new Button("Join Room");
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

        return new VBox(12, label, hint, form, connectButton);
    }

    private Separator networkSeparator() {
        Separator sep = new Separator();
        sep.setMaxWidth(620);
        sep.setStyle("-fx-background-color: rgba(255,255,255,0.15);");
        return sep;
    }

    private HBox backRow() {
        Button back = new Button("← Back");
        GuiStyles.applySecondaryButton(back);
        back.setOnAction(event -> showMenu());
        HBox row = new HBox(back);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void startGame(Consumer<List<String>> onStartGame, TextField... playerFields) {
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
