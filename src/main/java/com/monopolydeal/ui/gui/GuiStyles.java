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
    private static final String FONT_STACK =
            "\"SF Pro Display\", \"Avenir Next\", \"Inter\", \"Helvetica Neue\", Arial, sans-serif";

    private static final String ACTION_BUTTON_BASE = """
            -fx-background-color:
                linear-gradient(to bottom, rgba(255,255,255,0.20), rgba(255,255,255,0.06));
            -fx-text-fill: #fbeec0;
            -fx-border-color: rgba(255,230,170,0.32);
            -fx-min-width: 108;
            -fx-min-height: 42;
            -fx-effect:
                dropshadow(gaussian, rgba(0,0,0,0.45), 8, 0, 0, 3),
                innershadow(gaussian, rgba(255,255,255,0.18), 4, 0, 0, 1);
           """;
    private static final String ACTION_BUTTON_HOVER = """
            -fx-background-color:
                linear-gradient(to bottom, rgba(255,255,255,0.32), rgba(255,255,255,0.10));
            -fx-text-fill: #fff4d0;
            -fx-border-color: rgba(255,230,170,0.55);
            -fx-min-width: 108;
            -fx-min-height: 42;
           -fx-translate-y: -2;
            -fx-effect:
                dropshadow(gaussian, rgba(0,0,0,0.5), 14, 0, 0, 6),
                innershadow(gaussian, rgba(255,255,255,0.25), 5, 0, 0, 1);
           """;
    private static final String ACTION_BUTTON_SUGGESTED = """
            -fx-background-color:
                linear-gradient(to bottom, #ffe082, #f0b84a 52%, #d99a2e);
            -fx-text-fill: #1b3a26;
            -fx-border-color: rgba(255,255,255,0.7);
            -fx-min-width: 108;
            -fx-min-height: 42;
            -fx-effect:
                dropshadow(gaussian, rgba(207,143,33,0.55), 14, 0, 0, 4),
                innershadow(gaussian, rgba(255,255,255,0.55), 4, 0, 0, 1);
           """;
    private static final String ACTION_BUTTON_SUGGESTED_HOVER = """
            -fx-background-color:
                linear-gradient(to bottom, #fff0b3, #f5c25b 52%, #e0a534);
            -fx-text-fill: #1b3a26;
            -fx-border-color: rgba(255,255,255,0.85);
            -fx-min-width: 108;
            -fx-min-height: 42;
           -fx-translate-y: -2;
            -fx-effect:
                dropshadow(gaussian, rgba(207,143,33,0.7), 18, 0, 0, 7),
                innershadow(gaussian, rgba(255,255,255,0.65), 5, 0, 0, 1);
           """;
    private static final String ACTION_BUTTON_DISABLED = """
            -fx-opacity: 0.42;
            -fx-background-color: rgba(180,196,191,0.55);
            -fx-text-fill: #7f8d8a;
            -fx-border-color: rgba(255,255,255,0.10);
            -fx-min-width: 108;
            -fx-min-height: 42;
           """;

    private GuiStyles() {
    }

    static void applyRoot(Region root) {
        root.setStyle("""
        -fx-font-family: %s;
        -fx-background-color:
        radial-gradient(center 10%% 0%%, radius 70%%, rgba(255,239,196,0.10), transparent),
        radial-gradient(center 100%% 100%%, radius 80%%, rgba(255,210,120,0.10), transparent),
        linear-gradient(to bottom right, #081b16, #0e3328 46%%, #c9a85e);
        """.formatted(FONT_STACK));
}

static void applyHeader(HBox header) {
header.setStyle("""
        -fx-background-color:
        linear-gradient(to bottom, rgba(8,24,20,0.96), rgba(6,18,16,0.92));
        -fx-border-color: rgba(255,210,120,0.28) transparent rgba(0,0,0,0.55) transparent;
        -fx-border-width: 0 0 1 0;
        -fx-padding: 18 26 14 26;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 18, 0, 0, 6);
        """);
}

static void applyHeaderTitle(Label label) {
 label.setStyle("""
                -fx-font-size: 28;
        -fx-font-weight: 900;
        -fx-text-fill: linear-gradient(to bottom, #fff4d0, #e8c577);
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 6, 0, 0, 2);
        """);
}

static void applyStatusPill(Label label) {
label.setStyle("""
        -fx-padding: 7 14;
        -fx-background-color:
        linear-gradient(to bottom, rgba(255,255,255,0.16), rgba(255,255,255,0.06));
        -fx-background-radius: 999;
        -fx-border-radius: 999;
        -fx-border-color: rgba(255,230,170,0.28);
        -fx-text-fill: #fbeec0;
        -fx-font-size: 12;
        -fx-font-weight: 700;
        -fx-effect: innershadow(gaussian, rgba(255,255,255,0.18), 3, 0, 0, 1);
        """);
}

static void applyCurrentPlayerPanel(Region panel) {
panel.setStyle("""
        -fx-background-color:
        linear-gradient(to bottom, #ffffff, #f7f4eb);
        -fx-border-color: rgba(255,206,118,0.7) rgba(0,0,0,0.10) rgba(0,0,0,0.08) #c4302b;
        -fx-border-width: 1 1 1 5;
        -fx-padding: 24;
        -fx-effect:
        dropshadow(gaussian, rgba(8,28,22,0.40), 22, 0, 6, 0),
                innershadow(gaussian, rgba(255,255,255,0.7), 6, 0, 0, 1);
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
        linear-gradient(to bottom, rgba(10,42,32,0.92), rgba(5,22,18,0.84));
        -fx-background-radius: 12;
        -fx-border-radius: 12;
        -fx-border-color: rgba(255,217,140,0.40);
        -fx-border-width: 1;
        -fx-effect:
        dropshadow(gaussian, rgba(0,0,0,0.55), 24, 0, 0, 10),
                innershadow(gaussian, rgba(255,230,170,0.14), 14, 0, 0, 1);
        -fx-padding: 16;
        """);
}

static void applyEventPanel(Region panel) {
panel.setStyle("""
        -fx-background-color:
        linear-gradient(to bottom, #ffffff, #f6f4ed);
        -fx-border-color: rgba(0,0,0,0.10) transparent transparent rgba(0,0,0,0.10);
        -fx-border-width: 0 0 0 1;
        -fx-padding: 24;
        -fx-effect: dropshadow(gaussian, rgba(8,28,22,0.30), 18, 0, -4, 0);
        """);
}

static void applyEventItem(Label label) {
label.setStyle("""
                -fx-padding: 10 12;
        -fx-background-color:
        linear-gradient(to bottom, #fbfaf4, #f1ede1);
        -fx-background-radius: 8;
        -fx-border-radius: 8;
        -fx-border-color: rgba(0,0,0,0.06);
        -fx-text-fill: #3d4e49;
        -fx-font-size: 12;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 4, 0, 0, 1);
        """);
}

static void applyHandPanel(Region panel) {
panel.setStyle("""
        -fx-background-color:
        linear-gradient(to bottom, #0c2a23, #050f0c);
        -fx-border-color: rgba(255,217,140,0.32) transparent transparent transparent;
        -fx-border-width: 1 0 0 0;
        -fx-padding: 14 24 24 24;
        -fx-effect: innershadow(gaussian, rgba(0,0,0,0.55), 18, 0, 0, 6);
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
        -fx-padding: 9 12;
        -fx-background-radius: 8;
        -fx-border-radius: 8;
        -fx-background-color:
        linear-gradient(to bottom, rgba(255,229,170,0.16), rgba(255,229,170,0.06));
        -fx-border-color: rgba(255,217,140,0.22);
        -fx-text-fill: #fbeec0;
        -fx-font-size: 12;
        -fx-font-weight: 800;
        """);
}

static void applyTableBackdrop(StackPane table) {
table.setStyle("""
                -fx-background-color:
        radial-gradient(center 50% 52%, radius 75%, rgba(70,160,100,0.45), transparent),
                radial-gradient(center 50% 38%, radius 38%, rgba(255,255,255,0.10), transparent),
                linear-gradient(to bottom right, #04120e, #0b3a2c 48%, #04130f);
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
        radial-gradient(center 48% 40%, radius 70%, #b9783b, #6b3820 56%, #200d07 86%);
        -fx-stroke: rgba(255,228,170,0.42);
        -fx-stroke-width: 3;
        -fx-effect:
        dropshadow(gaussian, rgba(0,0,0,0.7), 38, 0, 0, 16),
                innershadow(gaussian, rgba(255,210,140,0.22), 14, 0, 0, 2);
        """);
}

static void applyTableFelt(Ellipse felt) {
felt.setStyle("""
                -fx-fill:
        radial-gradient(center 42% 34%, radius 70%, #45b574, #167a4a 55%, #073d28);
        -fx-stroke: rgba(8,30,22,0.85);
        -fx-stroke-width: 10;
        -fx-effect:
        innershadow(gaussian, rgba(0,0,0,0.55), 28, 0, 0, 6),
                dropshadow(gaussian, rgba(60,180,108,0.22), 24, 0, 0, 0);
        """);
}

static void applyTableHighlight(Ellipse highlight) {
highlight.setStyle("""
        -fx-fill: rgba(255,255,255,0.09);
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
        linear-gradient(to bottom, rgba(8,32,24,0.42), rgba(4,18,14,0.18));
        -fx-background-radius: 12;
        -fx-border-radius: 12;
        -fx-border-color: rgba(255,225,160,0.50);
        -fx-border-width: 2;
        -fx-effect:
        innershadow(gaussian, rgba(0,0,0,0.40), 16, 0, 0, 4),
                dropshadow(gaussian, rgba(0,0,0,0.30), 14, 0, 0, 5);
        """);
}

static void applyTableMarkerTitle(Label label) {
label.setStyle("""
                -fx-font-size: 13;
        -fx-font-weight: 900;
        -fx-text-fill: rgba(255,244,214,0.92);
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 4, 0, 0, 1);
        """);
}

static void applyTableMarkerSubtitle(Label label) {
label.setStyle("""
                -fx-font-size: 10;
        -fx-font-weight: 800;
        -fx-text-fill: rgba(255,244,214,0.60);
        """);
}

static void applyVictoryBroadcast(Region broadcast) {
broadcast.setStyle("""
                -fx-padding: 20 32;
        -fx-background-radius: 12;
        -fx-border-radius: 12;
        -fx-background-color:
        linear-gradient(to bottom, rgba(255,219,98,0.96), rgba(228,64,52,0.94));
        -fx-border-color: rgba(255,244,214,0.92);
        -fx-border-width: 2;
        -fx-effect:
        dropshadow(gaussian, rgba(0,0,0,0.55), 32, 0, 0, 12),
                innershadow(gaussian, rgba(255,255,255,0.38), 18, 0, 0, 1);
        """);
}

static void applyVictoryTitle(Label label) {
label.setStyle("""
                -fx-font-size: 34;
        -fx-font-weight: 900;
        -fx-text-fill: white;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 8, 0, 0, 2);
        """);
}

static void applyVictorySubtitle(Label label) {
label.setStyle("""
                -fx-font-size: 13;
        -fx-font-weight: 900;
        -fx-text-fill: rgba(255,255,255,0.88);
        """);
}

static void applyPrimaryButton(Button button) {
        String normal = """
               -fx-cursor: hand;
                -fx-background-radius: 10;
                -fx-border-radius: 10;
               -fx-font-weight: 900;
                -fx-background-color:
                    linear-gradient(to bottom, #ef5350, #c62828);
               -fx-text-fill: white;
                -fx-border-color: rgba(255,255,255,0.22);
                -fx-effect:
                    dropshadow(gaussian, rgba(190,30,40,0.55), 14, 0, 0, 5),
                    innershadow(gaussian, rgba(255,255,255,0.30), 4, 0, 0, 1);
                """;
        String hover = """
               -fx-cursor: hand;
                -fx-background-radius: 10;
                -fx-border-radius: 10;
               -fx-font-weight: 900;
                -fx-background-color:
                    linear-gradient(to bottom, #ff6b66, #d92e2e);
               -fx-text-fill: white;
        -fx-border-color: rgba(255,255,255,0.35);
        -fx-translate-y: -1;
        -fx-effect:
        dropshadow(gaussian, rgba(190,30,40,0.70), 18, 0, 0, 7),
                innershadow(gaussian, rgba(255,255,255,0.40), 5, 0, 0, 1);
        """;
button.setStyle(normal);
button.setOnMouseEntered(event -> button.setStyle(hover));
button.setOnMouseExited(event -> button.setStyle(normal));
}

static void applySecondaryButton(Button button) {
String normal = """
                -fx-cursor: hand;
        -fx-background-radius: 10;
        -fx-border-radius: 10;
        -fx-font-weight: 900;
        -fx-background-color:
        linear-gradient(to bottom, rgba(255,255,255,0.18), rgba(255,255,255,0.06));
        -fx-text-fill: white;
        -fx-border-color: rgba(255,230,170,0.35);
        -fx-effect:
        dropshadow(gaussian, rgba(0,0,0,0.35), 10, 0, 0, 3),
                innershadow(gaussian, rgba(255,255,255,0.22), 4, 0, 0, 1);
        """;
String hover = """
                -fx-cursor: hand;
        -fx-background-radius: 10;
        -fx-border-radius: 10;
        -fx-font-weight: 900;
        -fx-background-color:
        linear-gradient(to bottom, rgba(255,255,255,0.28), rgba(255,255,255,0.10));
        -fx-text-fill: white;
        -fx-border-color: rgba(255,230,170,0.60);
        -fx-translate-y: -1;
        -fx-effect:
        dropshadow(gaussian, rgba(0,0,0,0.45), 14, 0, 0, 5),
                innershadow(gaussian, rgba(255,255,255,0.30), 4, 0, 0, 1);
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
 label.setStyle("-fx-text-fill: rgba(36,68,61,0.50); -fx-font-style: italic;");
}

static void applyOpponentEmptyLabel(Label label) {
label.setStyle("-fx-text-fill: rgba(255,244,214,0.66); -fx-font-style: italic; -fx-font-weight: 800;");
}

static void applySectionTitle(Label label) {
 label.setStyle("""
                -fx-font-size: 12;
        -fx-font-weight: 900;
        -fx-text-fill: #1d3a33;
        -fx-padding: 4 0 4 12;
        -fx-border-color: transparent transparent transparent #c4302b;
        -fx-border-width: 0 0 0 3;
        """);
}

static void applyPropertyChip(Label label, String color) {
label.setStyle("""
        -fx-padding: 7 10;
        -fx-background-radius: 8;
        -fx-text-fill: white;
        -fx-font-size: 10;
        -fx-font-weight: 900;
        -fx-background-color:
        linear-gradient(to bottom, derive(%1$s, 18%%), %1$s 55%%, derive(%1$s, -14%%));
        -fx-border-color: rgba(255,255,255,0.18);
        -fx-border-radius: 8;
        -fx-effect:
        dropshadow(gaussian, rgba(0,0,0,0.25), 5, 0, 0, 2),
                innershadow(gaussian, rgba(255,255,255,0.30), 3, 0, 0, 1);
        """.formatted(color));
}

static void applyImprovementChip(Label label) {
label.setStyle("""
        -fx-padding: 7 10;
        -fx-background-radius: 8;
        -fx-text-fill: #24443d;
        -fx-font-size: 10;
        -fx-font-weight: 900;
        -fx-background-color:
        linear-gradient(to bottom, rgba(20,54,48,0.14), rgba(20,54,48,0.08));
        -fx-border-color: rgba(20,54,48,0.10);
        -fx-border-radius: 8;
        """);
}

static void applySetState(Label label, boolean complete) {
label.setStyle("""
        -fx-padding: 6 10;
        -fx-background-radius: 8;
        -fx-border-radius: 8;
        -fx-font-size: 10;
        -fx-font-weight: 900;
        -fx-background-color: %s;
        -fx-border-color: %s;
        -fx-text-fill: %s;
        """.formatted(
         complete
                 ? "linear-gradient(to bottom, rgba(45,140,90,0.22), rgba(35,122,80,0.14))"
                 : "rgba(20,54,48,0.08)",
         complete ? "rgba(35,122,80,0.40)" : "rgba(20,54,48,0.12)",
         complete ? "#1d6e44" : "#56716a"));
}

static void applyCardAccent(Label label, Card card) {
label.setStyle("""
        -fx-background-radius: 12 12 0 0;
        -fx-min-height: 26;
        -fx-background-color:
        linear-gradient(to bottom, derive(%1$s, 14%%), %1$s 60%%, derive(%1$s, -10%%));
        """.formatted(cardAccent(card)));
}

static void applyCardType(Label label) {
label.setStyle("""
                -fx-font-size: 9;
        -fx-font-weight: 800;
        -fx-text-fill: #607078;
        -fx-padding: 0 0 2 0;
        """);
}

static void applyCardName(Label label, boolean mini) {
label.setStyle("""
                -fx-font-size: %s;
        -fx-font-weight: 900;
        -fx-text-fill: #1f2b30;
        -fx-alignment: center-left;
        """.formatted(mini ? "11" : "13"));
}

static void applyCardValueContainer(Region container) {
container.setStyle("""
        -fx-background-color:
        linear-gradient(to bottom, rgba(0,0,0,0.04), rgba(0,0,0,0.10));
        -fx-background-radius: 15;
        -fx-border-radius: 15;
        -fx-border-color: rgba(0,0,0,0.06);
        -fx-padding: 2 9;
        -fx-alignment: center;
        """);
}

static void applyCardValue(Label label, boolean mini) {
label.setStyle("""
                -fx-font-size: %s;
        -fx-font-weight: 900;
        -fx-text-fill: #b71c1c;
        """.formatted(mini ? "13" : "16"));
}

static void applyCard(StackPane cardView, Card card, boolean mini, boolean interactive, boolean selected) {
String normal = cardStyle(card, mini, selected);
cardView.setStyle(normal);
if (interactive && !selected) {
cardView.setStyle(normal + "-fx-cursor: hand;");
cardView.setOnMouseEntered(event -> cardView.setStyle(cardStyle(card, mini, false) + """
                -fx-cursor: hand;
        -fx-translate-y: -9;
        -fx-effect:
        dropshadow(gaussian, rgba(0,0,0,0.42), 18, 0, 0, 9),
                innershadow(gaussian, rgba(255,255,255,0.45), 4, 0, 0, 1);
        -fx-border-color: rgba(255,225,160,0.7);
        """));
cardView.setOnMouseExited(event -> cardView.setStyle(normal + "-fx-cursor: hand;"));
}
}

static void applyAvatar(Label label) {
label.setStyle("""
                -fx-background-radius: 999;
        -fx-background-color:
        radial-gradient(center 35% 30%, radius 70%, #ff6b6b, #c4302b 60%, #8a1f1c);
        -fx-text-fill: white;
        -fx-font-weight: 900;
        -fx-effect:
        dropshadow(gaussian, rgba(140,30,30,0.55), 8, 0, 0, 2),
                innershadow(gaussian, rgba(255,255,255,0.40), 4, 0, 0, 1);
        """);
}

static void applyPlayerName(Label label) {
label.setStyle("-fx-font-size: 19; -fx-font-weight: 900; -fx-text-fill: #14352f;");
}

static void applyOpponentPlayerName(Label label) {
 label.setStyle("""
                -fx-font-size: 18;
        -fx-font-weight: 900;
        -fx-text-fill: #fff4d6;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 4, 0, 0, 1);
        """);
}

static void applyMetricBox(HBox box) {
box.setStyle("""
        -fx-background-color:
        linear-gradient(to bottom, rgba(20,54,48,0.10), rgba(20,54,48,0.04));
        -fx-background-radius: 8;
        -fx-border-radius: 8;
        -fx-border-color: rgba(20,54,48,0.08);
        -fx-padding: 8 12;
        -fx-min-width: 96;
        """);
}

static void applyOpponentMetricBox(HBox box) {
box.setStyle("""
        -fx-background-color:
        linear-gradient(to bottom, rgba(255,244,214,0.14), rgba(255,244,214,0.06));
        -fx-background-radius: 8;
        -fx-border-radius: 8;
        -fx-border-color: rgba(255,217,140,0.22);
        -fx-padding: 8 11;
        -fx-min-width: 96;
        """);
}

static void applyMetricKey(Label label) {
label.setStyle("-fx-text-fill: #56716a; -fx-font-size: 12; -fx-font-weight: 800;");
}

static void applyOpponentMetricKey(Label label) {
 label.setStyle("-fx-text-fill: rgba(255,244,214,0.74); -fx-font-size: 12; -fx-font-weight: 800;");
}

static void applyMetricValue(Label label) {
label.setStyle("-fx-text-fill: #14352f; -fx-font-size: 14; -fx-font-weight: 900;");
}

static void applyOpponentMetricValue(Label label) {
label.setStyle("-fx-text-fill: #fff4d6; -fx-font-size: 14; -fx-font-weight: 900;");
}

static void applyStartScreen(Region region) {
region.setStyle("""
        -fx-background-color:
        radial-gradient(center 18% 18%, radius 65%, rgba(255,255,255,0.22), transparent),
                radial-gradient(center 90% 95%, radius 60%, rgba(255,200,120,0.18), transparent),
                linear-gradient(to bottom right, #0a2620, #195b48 56%, #d6b365);
        """);
}

static void applyStartBadge(Label label) {
label.setStyle("""
        -fx-padding: 8 14;
        -fx-background-radius: 999;
        -fx-border-radius: 999;
        -fx-background-color:
        linear-gradient(to bottom, rgba(255,255,255,0.22), rgba(255,255,255,0.08));
        -fx-border-color: rgba(255,225,160,0.32);
        -fx-text-fill: #fbeec0;
        -fx-font-size: 12;
        -fx-font-weight: 900;
        """);
}

static void applyStartTitle(Label label) {
 label.setStyle("""
                -fx-font-size: 64;
        -fx-font-weight: 900;
        -fx-text-fill: linear-gradient(to bottom, #ffffff, #f0d896);
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 14, 0, 0, 5);
        """);
}

static void applyStartSubtitle(Label label) {
label.setStyle("-fx-font-size: 18; -fx-text-fill: rgba(255,255,255,0.84);");
}

static void applyFeatureBox(Region box) {
box.setStyle("""
        -fx-background-color:
        linear-gradient(to bottom, rgba(255,255,255,0.16), rgba(255,255,255,0.06));
        -fx-background-radius: 10;
        -fx-border-radius: 10;
        -fx-border-color: rgba(255,225,160,0.28);
        -fx-padding: 14 16;
        -fx-effect:
        dropshadow(gaussian, rgba(0,0,0,0.35), 10, 0, 0, 4),
                innershadow(gaussian, rgba(255,255,255,0.22), 4, 0, 0, 1);
        """);
}

static void applyFeatureValue(Label label) {
label.setStyle("-fx-font-size: 18; -fx-font-weight: 900; -fx-text-fill: white;");
}

static void applyFeatureLabel(Label label) {
 label.setStyle("-fx-font-size: 11; -fx-font-weight: 800; -fx-text-fill: rgba(255,255,255,0.72);");
}

static void applyPlayerField(TextField field) {
field.setStyle("""
        -fx-background-radius: 8;
        -fx-border-radius: 8;
        -fx-border-color: rgba(255,225,160,0.35);
        -fx-background-color:
        linear-gradient(to bottom, rgba(255,255,255,0.18), rgba(255,255,255,0.08));
        -fx-text-fill: white;
        -fx-prompt-text-fill: rgba(255,255,255,0.55);
        -fx-padding: 0 12;
        """);
}

static void applyDialogPane(Region pane) {
 pane.setStyle("-fx-font-family: " + FONT_STACK + ";");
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
        -fx-background-radius: 10;
        -fx-border-radius: 10;
        -fx-border-width: 1;
        -fx-font-weight: 900;
        """.concat(style);
}

private static String cardStyle(Card card, boolean mini, boolean selected) {
String base = """
                -fx-pref-width: %s;
        -fx-pref-height: %s;
        -fx-background-radius: 12;
        -fx-border-radius: 12;
        -fx-border-width: %s;
        -fx-border-color: %s;
        -fx-effect: %s;
        -fx-background-color: %s;
        """.formatted(
mini ? "90" : "120",
mini ? "120" : "160",
         selected ? "3" : "1.2",
         selected ? "#ffd54a" : "rgba(0,0,0,0.18)",
selected
                 ? "dropshadow(gaussian, rgba(255,213,74,0.65), 24, 0, 0, 0), innershadow(gaussian, rgba(255,255,255,0.45), 6, 0, 0, 1)"
                 : "dropshadow(gaussian, rgba(0,0,0,0.28), 10, 0, 0, 4), innershadow(gaussian, rgba(255,255,255,0.35), 3, 0, 0, 1)",
cardBackground(card));
return selected ? base + "-fx-translate-y: -12;" : base;
}

private static String cardBackground(Card card) {
return switch (card.getType()) {
     case MONEY -> "linear-gradient(to bottom, #ecf6ff, #c8e6fb 55%, #a7d3f3)";
     case PROPERTY -> "linear-gradient(to bottom, #ffffff, #f5f3ec)";
     case WILD_PROPERTY -> "linear-gradient(to bottom right, #ffe9b0, #b6dfd6 48%, #c8c8ee)";
     case ACTION -> "linear-gradient(to bottom, #fff3b8, #f3b73a 65%, #d68f12)";
     case RULE -> "linear-gradient(to bottom, #f4f1ea, #d9d4c6)";
};
}
}