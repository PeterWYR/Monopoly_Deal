package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.value.PropertyColor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Ellipse;

final class GuiStyles {
    private static final String ACTION_BUTTON_BASE = """
            -fx-background-color: rgba(255,255,255,0.12);
            -fx-text-fill: #f7e7b2;
            -fx-border-color: rgba(255,255,255,0.24);
            -fx-min-width: 104;
            -fx-min-height: 40;
            -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 3, 0, 0, 1);
            """;
    private static final String ACTION_BUTTON_HOVER = """
            -fx-background-color: rgba(255,255,255,0.20);
            -fx-text-fill: #f7e7b2;
            -fx-border-color: rgba(255,255,255,0.24);
            -fx-min-width: 104;
            -fx-min-height: 40;
            -fx-translate-y: -2;
            -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 6, 0, 0, 3);
            """;
    private static final String ACTION_BUTTON_SUGGESTED = """
            -fx-background-color: #ffd54f;
            -fx-text-fill: #1b5e20;
            -fx-border-color: #ffe082;
            -fx-min-width: 104;
            -fx-min-height: 40;
            -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 3, 0, 0, 1);
            """;
    private static final String ACTION_BUTTON_SUGGESTED_HOVER = """
            -fx-background-color: #ffca28;
            -fx-text-fill: #1b5e20;
            -fx-border-color: #ffe082;
            -fx-min-width: 104;
            -fx-min-height: 40;
            -fx-translate-y: -2;
            -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 6, 0, 0, 3);
            """;
    private static final String ACTION_BUTTON_DISABLED = """
            -fx-opacity: 0.4;
            -fx-background-color: #cfd8dc;
            -fx-text-fill: #78909c;
            -fx-border-color: rgba(255,255,255,0.24);
            -fx-min-width: 104;
            -fx-min-height: 40;
            """;

    private GuiStyles() {
    }

    static void applyRoot(Region root) {
        root.setStyle("""
                -fx-font-family: "Avenir Next", "Inter", "SF Pro Display", Arial, sans-serif;
                -fx-background-color: linear-gradient(to bottom right, #12372f, #1b4c3d 46%, #e8d8a8);
                """);
    }

    static void applyHeader(HBox header) {
        header.setStyle("""
                -fx-background-color: rgba(10,31,28,0.92);
                -fx-border-color: rgba(255,255,255,0.10);
                -fx-border-width: 0 0 1 0;
                -fx-padding: 18 24 14 24;
                """);
    }

    static void applyHeaderTitle(Label label) {
        label.setStyle("-fx-font-size: 28; -fx-font-weight: 900; -fx-text-fill: white;");
    }

    static void applyStatusPill(Label label) {
        label.setStyle("""
                -fx-padding: 7 12;
                -fx-background-color: rgba(255,255,255,0.12);
                -fx-background-radius: 999;
                -fx-text-fill: #f3ead0;
                -fx-font-size: 12;
                -fx-font-weight: 700;
                """);
    }

    static void applyCurrentPlayerPanel(Region panel) {
        panel.setStyle("""
                -fx-background-color: linear-gradient(to bottom, #ffffff, #f7fbf8);
                -fx-border-color: transparent #e0e0e0 transparent #d71f32;
                -fx-border-width: 0 1 0 5;
                -fx-padding: 24;
                -fx-effect: dropshadow(three-pass-box, rgba(20,54,48,0.12), 14, 0, 5, 0);
                """);
    }
    static void applyCurrentPlayerScrollPane(ScrollPane scrollPane) {
        scrollPane.setStyle("""
                -fx-background: transparent;
                -fx-background-color: transparent;
                -fx-padding: 0;
                """);
    }


    static void applyOpponentsPanel(Region panel) {
        panel.setStyle("""
                -fx-background-color: transparent;
                -fx-padding: 22 34 0 34;
                """);
    }

    static void applyOpponentCard(Region card) {
        card.setStyle("""
                -fx-background-color:
                    linear-gradient(to bottom, rgba(6,34,27,0.86), rgba(4,22,18,0.76));
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-border-color: rgba(246,225,176,0.34);
                -fx-effect:
                    dropshadow(three-pass-box, rgba(0,0,0,0.42), 20, 0, 0, 8),
                    innershadow(three-pass-box, rgba(255,255,255,0.10), 12, 0, 0, 1);
                -fx-padding: 14;
                """);
    }

    static void applyEventPanel(Region panel) {
        panel.setStyle("""
                -fx-background-color: #ffffff;
                -fx-border-color: #e0e0e0;
                -fx-border-width: 0 0 0 1;
                -fx-padding: 24;
                """);
    }

    static void applyEventItem(Label label) {
        label.setStyle("""
                -fx-padding: 10 12;
                -fx-background-color: #f9f9f9;
                -fx-background-radius: 8;
                -fx-border-color: #eceff1;
                -fx-text-fill: #455a64;
                -fx-font-size: 12;
                """);
    }

    static void applyHandPanel(Region panel) {
        panel.setStyle("""
                -fx-background-color: linear-gradient(to bottom, #0d2b24, #071814);
                -fx-border-color: rgba(245,217,145,0.22);
                -fx-border-width: 1 0 0 0;
                -fx-padding: 12 24 24 24;
                """);
    }
    static void applyHandScrollPane(ScrollPane scrollPane) {
        scrollPane.setStyle("""
                -fx-background: transparent;
                -fx-background-color: transparent;
                -fx-padding: 0;
                """);
    }


    static void applyHandHint(Label label) {
        label.setStyle("""
                -fx-padding: 8 10;
                -fx-background-radius: 7;
                -fx-background-color: rgba(246,229,181,0.11);
                -fx-text-fill: #f3ead0;
                -fx-font-size: 12;
                -fx-font-weight: 800;
                """);
    }

    static void applyTableBackdrop(StackPane table) {
        table.setStyle("""
                -fx-background-color:
                    radial-gradient(center 50% 52%, radius 72%, rgba(56,145,89,0.48), transparent),
                    radial-gradient(center 50% 45%, radius 35%, rgba(255,255,255,0.10), transparent),
                    linear-gradient(to bottom right, #071713, #0d3c2f 48%, #061814);
                """);
    }

    static void applyTableScrollPane(ScrollPane scrollPane) {
        scrollPane.setStyle("""
                -fx-background: transparent;
                -fx-background-color: transparent;
                -fx-padding: 0;
                """);
    }

    static void applyTableRail(Ellipse rail) {
        rail.setStyle("""
                -fx-fill:
                    radial-gradient(center 48% 43%, radius 68%, #a46b35, #5a301b 58%, #21100a 86%);
                -fx-stroke: rgba(255,222,158,0.34);
                -fx-stroke-width: 3;
                -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.62), 30, 0, 0, 12);
                """);
    }

    static void applyTableFelt(Ellipse felt) {
        felt.setStyle("""
                -fx-fill:
                    radial-gradient(center 42% 36%, radius 67%, #37a162, #147246 55%, #073c28);
                -fx-stroke: rgba(10,38,28,0.75);
                -fx-stroke-width: 10;
                -fx-effect:
                    innershadow(three-pass-box, rgba(0,0,0,0.46), 22, 0, 0, 4),
                    dropshadow(three-pass-box, rgba(49,164,96,0.20), 18, 0, 0, 0);
                """);
    }

    static void applyTableHighlight(Ellipse highlight) {
        highlight.setStyle("""
                -fx-fill: rgba(255,255,255,0.08);
                """);
    }

    static void applyTableMarkers(HBox markers) {
        markers.setStyle("-fx-padding: 120 0 0 0;");
    }

    static void applyTableMarker(Region marker) {
        marker.setStyle("""
                -fx-min-width: 118;
                -fx-min-height: 164;
                -fx-background-color:
                    linear-gradient(to bottom, rgba(5,29,21,0.35), rgba(5,29,21,0.13));
                -fx-background-radius: 10;
                -fx-border-radius: 10;
                -fx-border-color: rgba(245,225,176,0.44);
                -fx-border-width: 2;
                -fx-effect:
                    innershadow(three-pass-box, rgba(0,0,0,0.34), 14, 0, 0, 3),
                    dropshadow(three-pass-box, rgba(0,0,0,0.20), 12, 0, 0, 4);
                """);
    }

    static void applyTableMarkerTitle(Label label) {
        label.setStyle("""
                -fx-font-size: 13;
                -fx-font-weight: 900;
                -fx-text-fill: rgba(255,244,214,0.88);
                """);
    }

    static void applyTableMarkerSubtitle(Label label) {
        label.setStyle("""
                -fx-font-size: 10;
                -fx-font-weight: 800;
                -fx-text-fill: rgba(255,244,214,0.58);
                """);
    }

    static void applyPrimaryButton(Button button) {
        button.setStyle("""
                -fx-cursor: hand;
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-font-weight: 900;
                -fx-background-color: #e53935;
                -fx-text-fill: white;
                -fx-effect: dropshadow(three-pass-box, rgba(229,57,53,0.3), 5, 0, 0, 2);
                """);
        button.setOnMouseEntered(event -> button.setStyle("""
                -fx-cursor: hand;
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-font-weight: 900;
                -fx-background-color: #f44336;
                -fx-text-fill: white;
                -fx-scale-x: 1.05;
                -fx-scale-y: 1.05;
                -fx-effect: dropshadow(three-pass-box, rgba(229,57,53,0.3), 5, 0, 0, 2);
                """));
        button.setOnMouseExited(event -> applyPrimaryButton(button));
    }

    static void applySecondaryButton(Button button) {
        String normal = """
                -fx-cursor: hand;
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-font-weight: 900;
                -fx-background-color: rgba(255,255,255,0.15);
                -fx-text-fill: white;
                -fx-border-color: rgba(255,255,255,0.3);
                """;
        String hover = """
                -fx-cursor: hand;
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-font-weight: 900;
                -fx-background-color: rgba(255,255,255,0.25);
                -fx-text-fill: white;
                -fx-border-color: rgba(255,255,255,0.5);
                """;
        button.setStyle(normal);
        button.setOnMouseEntered(event -> button.setStyle(hover));
        button.setOnMouseExited(event -> button.setStyle(normal));
    }

    static void applyActionButton(Button button) {
        button.setStyle(buttonShell(ACTION_BUTTON_BASE));
        button.hoverProperty().addListener((observable, oldValue, newValue) -> updateActionButton(button));
        button.disabledProperty().addListener((observable, oldValue, newValue) -> updateActionButton(button));
    }

    static void setSuggestedAction(Button button, boolean suggested) {
        button.getProperties().put("suggestedAction", suggested);
        updateActionButton(button);
    }

    static void applyEmptyLabel(Label label) {
        label.setStyle("-fx-text-fill: rgba(36,68,61,0.55); -fx-font-style: italic;");
    }

    static void applyOpponentEmptyLabel(Label label) {
        label.setStyle("-fx-text-fill: rgba(255,244,214,0.66); -fx-font-style: italic; -fx-font-weight: 800;");
    }

    static void applySectionTitle(Label label) {
        label.setStyle("-fx-font-size: 13; -fx-font-weight: 900; -fx-text-fill: #24443d;");
    }

    static void applyPropertyChip(Label label, String color) {
        label.setStyle("""
                -fx-padding: 7 9;
                -fx-background-radius: 7;
                -fx-text-fill: white;
                -fx-font-size: 10;
                -fx-font-weight: 900;
                -fx-background-color: %s;
                """.formatted(color));
    }

    static void applyImprovementChip(Label label) {
        label.setStyle("""
                -fx-padding: 7 9;
                -fx-background-radius: 7;
                -fx-text-fill: #24443d;
                -fx-font-size: 10;
                -fx-font-weight: 900;
                -fx-background-color: rgba(20,54,48,0.10);
                """);
    }

    static void applySetState(Label label, boolean complete) {
        label.setStyle("""
                -fx-padding: 6 8;
                -fx-background-radius: 7;
                -fx-font-size: 10;
                -fx-font-weight: 900;
                -fx-background-color: %s;
                -fx-text-fill: %s;
                """.formatted(
                complete ? "rgba(35,122,80,0.15)" : "rgba(20,54,48,0.08)",
                complete ? "#237a50" : "#56716a"));
    }

    static void applyCardAccent(Label label, Card card) {
        label.setStyle("""
                -fx-background-radius: 10 10 0 0;
                -fx-min-height: 24;
                -fx-background-color: %s;
                """.formatted(cardAccent(card)));
    }

    static void applyCardType(Label label) {
        label.setStyle("""
                -fx-font-size: 9;
                -fx-font-weight: 800;
                -fx-text-fill: #546e7a;
                -fx-padding: 0 0 2 0;
                """);
    }

    static void applyCardName(Label label, boolean mini) {
        label.setStyle("""
                -fx-font-size: %s;
                -fx-font-weight: 900;
                -fx-text-fill: #263238;
                -fx-alignment: center-left;
                """.formatted(mini ? "11" : "13"));
    }

    static void applyCardValueContainer(Region container) {
        container.setStyle("""
                -fx-background-color: rgba(0,0,0,0.05);
                -fx-background-radius: 15;
                -fx-padding: 2 8;
                -fx-alignment: center;
                """);
    }

    static void applyCardValue(Label label, boolean mini) {
        label.setStyle("""
                -fx-font-size: %s;
                -fx-font-weight: 900;
                -fx-text-fill: #c62828;
                """.formatted(mini ? "13" : "16"));
    }

    static void applyCard(StackPane cardView, Card card, boolean mini, boolean interactive, boolean selected) {
        String normal = cardStyle(card, mini, selected);
        cardView.setStyle(normal);
        if (interactive && !selected) {
            cardView.setStyle(normal + "-fx-cursor: hand;");
            cardView.setOnMouseEntered(event -> cardView.setStyle(cardStyle(card, mini, false) + """
                    -fx-cursor: hand;
                    -fx-translate-y: -8;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 12, 0, 0, 6);
                    -fx-border-color: rgba(255,255,255,0.4);
                    """));
            cardView.setOnMouseExited(event -> cardView.setStyle(normal + "-fx-cursor: hand;"));
        }
    }

    static void applyAvatar(Label label) {
        label.setStyle("""
                -fx-background-radius: 999;
                -fx-background-color: #d71f32;
                -fx-text-fill: white;
                -fx-font-weight: 900;
                """);
    }

    static void applyPlayerName(Label label) {
        label.setStyle("-fx-font-size: 19; -fx-font-weight: 900; -fx-text-fill: #14352f;");
    }

    static void applyOpponentPlayerName(Label label) {
        label.setStyle("-fx-font-size: 18; -fx-font-weight: 900; -fx-text-fill: #fff4d6;");
    }

    static void applyMetricBox(HBox box) {
        box.setStyle("""
                -fx-background-color: rgba(20,54,48,0.08);
                -fx-background-radius: 7;
                -fx-padding: 8 10;
                -fx-min-width: 96;
                """);
    }

    static void applyOpponentMetricBox(HBox box) {
        box.setStyle("""
                -fx-background-color: rgba(255,244,214,0.12);
                -fx-background-radius: 7;
                -fx-border-radius: 7;
                -fx-border-color: rgba(255,244,214,0.12);
                -fx-padding: 7 9;
                -fx-min-width: 96;
                """);
    }

    static void applyMetricKey(Label label) {
        label.setStyle("-fx-text-fill: #56716a; -fx-font-size: 12; -fx-font-weight: 800;");
    }

    static void applyOpponentMetricKey(Label label) {
        label.setStyle("-fx-text-fill: rgba(255,244,214,0.70); -fx-font-size: 12; -fx-font-weight: 800;");
    }

    static void applyMetricValue(Label label) {
        label.setStyle("-fx-text-fill: #14352f; -fx-font-size: 14; -fx-font-weight: 900;");
    }

    static void applyOpponentMetricValue(Label label) {
        label.setStyle("-fx-text-fill: #fff4d6; -fx-font-size: 14; -fx-font-weight: 900;");
    }

    static void applyStartScreen(Region region) {
        region.setStyle("""
                -fx-background-color: radial-gradient(center 20% 20%, radius 70%, rgba(255,255,255,0.20), transparent), linear-gradient(to bottom right, #0f332d, #175242 58%, #e0be68);
                """);
    }

    static void applyStartBadge(Label label) {
        label.setStyle("""
                -fx-padding: 8 12;
                -fx-background-radius: 999;
                -fx-background-color: rgba(255,255,255,0.16);
                -fx-text-fill: #f7e7b2;
                -fx-font-size: 12;
                -fx-font-weight: 900;
                """);
    }

    static void applyStartTitle(Label label) {
        label.setStyle("-fx-font-size: 64; -fx-font-weight: 900; -fx-text-fill: white;");
    }

    static void applyStartSubtitle(Label label) {
        label.setStyle("-fx-font-size: 18; -fx-text-fill: rgba(255,255,255,0.82);");
    }

    static void applyFeatureBox(Region box) {
        box.setStyle("""
                -fx-background-color: rgba(255,255,255,0.12);
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-border-color: rgba(255,255,255,0.18);
                -fx-padding: 12 14;
                """);
    }

    static void applyFeatureValue(Label label) {
        label.setStyle("-fx-font-size: 18; -fx-font-weight: 900; -fx-text-fill: white;");
    }

    static void applyFeatureLabel(Label label) {
        label.setStyle("-fx-font-size: 11; -fx-font-weight: 800; -fx-text-fill: rgba(255,255,255,0.68);");
    }

    static void applyPlayerField(TextField field) {
        field.setStyle("""
                -fx-background-radius: 7;
                -fx-border-radius: 7;
                -fx-border-color: rgba(255,255,255,0.32);
                -fx-background-color: rgba(255,255,255,0.14);
                -fx-text-fill: white;
                """);
    }

    static void applyDialogPane(Region pane) {
        pane.setStyle("-fx-font-family: \"Avenir Next\", \"Inter\", \"SF Pro Display\", Arial, sans-serif;");
    }

    static String cardAccent(Card card) {
        return switch (card.getType()) {
            case MONEY -> "#6f9d35";
            case PROPERTY -> "#3578a8";
            case WILD_PROPERTY -> "#6b5fd6";
            case ACTION -> "#d71f32";
            case RULE -> "#777777";
        };
    }

    static String propertyColor(PropertyColor color) {
        return switch (color) {
            case BROWN -> "#7a4a27";
            case LIGHT_BLUE -> "#6bbce8";
            case PINK -> "#d94c94";
            case ORANGE -> "#e97722";
            case RED -> "#c92e2f";
            case YELLOW -> "#d3a91b";
            case GREEN -> "#237a50";
            case DARK_BLUE -> "#1d3f90";
            case RAILROAD -> "#3c4246";
            case UTILITY -> "#698979";
        };
    }

    private static void updateActionButton(Button button) {
        if (button.isDisabled()) {
            button.setStyle(buttonShell(ACTION_BUTTON_DISABLED));
            return;
        }
        boolean suggested = Boolean.TRUE.equals(button.getProperties().get("suggestedAction"));
        if (suggested) {
            button.setStyle(buttonShell(button.isHover() ? ACTION_BUTTON_SUGGESTED_HOVER : ACTION_BUTTON_SUGGESTED));
        } else {
            button.setStyle(buttonShell(button.isHover() ? ACTION_BUTTON_HOVER : ACTION_BUTTON_BASE));
        }
    }

    private static String buttonShell(String style) {
        return """
                -fx-cursor: hand;
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-font-weight: 900;
                """.concat(style);
    }

    private static String cardStyle(Card card, boolean mini, boolean selected) {
        String base = """
                -fx-pref-width: %s;
                -fx-pref-height: %s;
                -fx-background-radius: 10;
                -fx-border-radius: 10;
                -fx-border-width: %s;
                -fx-border-color: %s;
                -fx-effect: %s;
                -fx-background-color: %s;
                """.formatted(
                mini ? "90" : "120",
                mini ? "120" : "160",
                selected ? "3" : "1.5",
                selected ? "#ffd700" : "rgba(0,0,0,0.15)",
                selected
                        ? "dropshadow(three-pass-box, rgba(255,215,0,0.6), 20, 0, 0, 0)"
                        : "dropshadow(three-pass-box, rgba(0,0,0,0.2), 8, 0, 0, 3)",
                cardBackground(card));
        return selected ? base + "-fx-translate-y: -12;" : base;
    }

    private static String cardBackground(Card card) {
        return switch (card.getType()) {
            case MONEY -> "linear-gradient(to bottom, #e1f5fe, #b3e5fc)";
            case PROPERTY -> "linear-gradient(to bottom, #ffffff, #f5f5f5)";
            case WILD_PROPERTY -> "linear-gradient(to bottom right, #ffecb3, #b2dfdb 48%, #c5cae9)";
            case ACTION -> "linear-gradient(to bottom, #fff9c4, #fbc02d)";
            case RULE -> "linear-gradient(to bottom, #f5f5f5, #e0e0e0)";
        };
    }
}