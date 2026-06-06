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

import java.net.URL;

/**
 * Central place for the app's visual theme: shared JavaFX CSS snippets, fonts, colours and small
 * helpers that style buttons, labels and panels. Keeping styling here gives the whole UI a
 * consistent look and keeps inline style strings out of the layout/logic classes.
 */
final class GuiStyles {
    private static final String FONT_STACK =
            "\"SF Pro Display\", \"Avenir Next\", \"Inter\", \"Helvetica Neue\", Arial, sans-serif";
    private static final String BACKGROUND_IMAGE_URL = resolveBackgroundImageUrl();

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
        if (BACKGROUND_IMAGE_URL != null) {
            root.setStyle("""
                    -fx-font-family: %s;
                    -fx-background-color: #081b16;
                    -fx-background-image: url('%s');
                    -fx-background-size: cover;
                    -fx-background-position: center center;
                    -fx-background-repeat: no-repeat;
                    """.formatted(FONT_STACK, BACKGROUND_IMAGE_URL));
            return;
        }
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

    static void applyBoardArea(Region area) {
        area.setStyle("""
                
                        radial-gradient(center 50% 0%, radius 80%, rgba(255,239,196,0.06), transparent),
                                    linear-gradient(to bottom, rgba(6,22,18,0.55), rgba(4,16,12,0.45));
                                -fx-padding: 18 22 18 22;
                """);
    }

    static void applyBoardScrollPane(ScrollPane scrollPane) {
        scrollPane.setStyle("""
                        -fx-background: transparent;
                -fx-background-color: transparent;
                -fx-padding: 0;
                """);
    }

    static void applyPlayerBlock(Region block, boolean self, boolean active) {
        String borderColor = active
                ? "rgba(255,213,74,0.85)"
                : self ? "rgba(255,217,140,0.45)" : "rgba(255,217,140,0.18)";
        String borderWidth = active ? "2.5" : "1.2";
        String background = self
                ? "linear-gradient(to bottom, rgba(18,52,42,0.96), rgba(10,32,26,0.92))"
                : "linear-gradient(to bottom, rgba(10,34,28,0.88), rgba(5,20,16,0.82))";
        String glow = active
                ? "dropshadow(gaussian, rgba(255,213,74,0.40), 22, 0, 0, 0),"
                  + " dropshadow(gaussian, rgba(0,0,0,0.55), 22, 0, 0, 9)"
                : "dropshadow(gaussian, rgba(0,0,0,0.50), 18, 0, 0, 8),"
                  + " innershadow(gaussian, rgba(255,230,170,0.10), 12, 0, 0, 1)";
        block.setStyle("""
                -fx-background-color: %s;
                -fx-background-radius: 14;
                -fx-border-radius: 14;
                -fx-border-color: %s;
                -fx-border-width: %s;
                -fx-padding: 16 18;
                -fx-effect: %s;
                """.formatted(background, borderColor, borderWidth, glow));
    }

    static void applyDenominationChip(Region chip, boolean hasCount) {
        String bg = hasCount
                ? "linear-gradient(to bottom, #fff4d0, #f3c969 60%, #d99f2e)"
                : "linear-gradient(to bottom, rgba(255,244,214,0.10), rgba(255,244,214,0.04))";
        String borderColor = hasCount ? "rgba(120,72,16,0.55)" : "rgba(255,217,140,0.18)";
        chip.setStyle("""
                -fx-background-color: %s;
                -fx-background-radius: 999;
                -fx-border-radius: 999;
                -fx-border-color: %s;
                -fx-border-width: 1.2;
                -fx-min-width: 50;
                -fx-min-height: 50;
                -fx-max-width: 50;
                -fx-max-height: 50;
                -fx-alignment: center;
                -fx-effect: %s;
                """.formatted(
                bg,
                borderColor,
                hasCount
                        ? "dropshadow(gaussian, rgba(0,0,0,0.40), 6, 0, 0, 2), innershadow(gaussian, rgba(255,255,255,0.40), 3, 0, 0, 1)"
                        : "none"));
    }

    static void applyDenominationFace(Label label, boolean hasCount) {
        label.setStyle("""
                -fx-font-size: 11;
                -fx-font-weight: 900;
                -fx-text-fill: %s;
                """.formatted(hasCount ? "#3a2407" : "rgba(255,244,214,0.45)"));
    }

    static void applyDenominationCount(Label label, boolean hasCount) {
        label.setStyle("""
                -fx-font-size: 14;
                -fx-font-weight: 900;
                -fx-text-fill: %s;
                """.formatted(hasCount ? "#1d1106" : "rgba(255,244,214,0.40)"));
    }

    static void applyHandCountPill(Label label) {
        label.setStyle("""
                        -fx-padding: 5 12;
                        -fx-background-radius: 999;
                        -fx-border-radius: 999;
                        -fx-background-color:
                            linear-gradient(to bottom, rgba(255,244,214,0.96), rgba(244,224,170,0.88));
                        -fx-border-color: rgba(120,72,16,0.40);
                        -fx-text-fill: #2a1808;
                        -fx-font-size: 12;
                        -fx-font-weight: 900;
                """);
    }

    static void applyBankTotal(Label label) {
        label.setStyle("""
                -fx-font-size: 26;
                -fx-font-weight: 900;
                -fx-text-fill: #fff4d6;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 4, 0, 0, 1);
                """);
    }

    static void applyBankIcon(Label label) {
        label.setStyle("""
                -fx-font-size: 22;
                """);
    }

    static void applySidebar(Region sidebar) {
        sidebar.setStyle("""
                -fx-background-color:
                    linear-gradient(to bottom, rgba(8,28,22,0.96), rgba(4,16,12,0.92));
                -fx-border-color: transparent rgba(255,217,140,0.22) transparent transparent;
                -fx-border-width: 0 1 0 0;
                -fx-padding: 22 18;
                """);
    }

    static void applySidebarHeading(Label label) {
        label.setStyle("""
                -fx-font-size: 11;
                -fx-font-weight: 900;
                -fx-text-fill: rgba(255,217,140,0.72);
                -fx-padding: 0 0 4 0;
                """);
    }

    static void applyDeckCounter(Region region) {
        region.setStyle("""
                -fx-background-color:
                    linear-gradient(to bottom, #c92e2f, #8a1f1c);
                -fx-background-radius: 10;
                -fx-border-radius: 10;
                -fx-border-color: rgba(255,255,255,0.18);
                -fx-min-width: 72;
                -fx-min-height: 92;
                -fx-alignment: center;
                -fx-effect:
                    dropshadow(gaussian, rgba(0,0,0,0.55), 10, 0, 0, 4),
                    innershadow(gaussian, rgba(255,255,255,0.20), 3, 0, 0, 1);
                """);
    }

    static void applyDiscardCounter(Region region) {
        region.setStyle("""
                -fx-background-color:
                    linear-gradient(to bottom, rgba(255,244,214,0.16), rgba(255,244,214,0.06));
                -fx-background-radius: 10;
                -fx-border-radius: 10;
                -fx-border-color: rgba(255,217,140,0.32);
                -fx-border-width: 1.5;
                -fx-border-style: dashed;
                -fx-min-width: 72;
                -fx-min-height: 92;
                -fx-alignment: center;
                """);
    }

    static void applyCounterValue(Label label) {
        label.setStyle("""
                -fx-font-size: 26;
                -fx-font-weight: 900;
                -fx-text-fill: #fff4d6;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 4, 0, 0, 1);
                """);
    }

    static void applyCounterLabel(Label label) {
        label.setStyle("""
                -fx-font-size: 10;
                -fx-font-weight: 900;
                -fx-text-fill: rgba(255,244,214,0.74);
                -fx-padding: 4 0 0 0;
                """)
        ;
    }

    static void applyTurnBadge(Region region, boolean myTurn) {
        String bg = myTurn
                ? "linear-gradient(to bottom, #ffe082, #d99a2e)"
                : "linear-gradient(to bottom, rgba(255,244,214,0.14), rgba(255,244,214,0.06))";
        String text = myTurn ? "#1b3a26" : "#fff4d6";
        String border = myTurn ? "rgba(120,72,16,0.55)" : "rgba(255,217,140,0.28)";
        region.setStyle("""
                -fx-background-color: %s;
                -fx-background-radius: 12;
                -fx-border-radius: 12;
                -fx-border-color: %s;
                -fx-border-width: 1.4;
                -fx-padding: 12 14;
                -fx-effect: %s;
                """.formatted(
                bg, border,
                myTurn
                        ? "dropshadow(gaussian, rgba(217,154,46,0.55), 16, 0, 0, 5)"
                        : "none"));
        region.getProperties().put("turnBadgeTextFill", text);
    }

    static void applyTurnBadgeText(Label label, boolean primary, boolean myTurn) {
        String color = myTurn ? "#1b3a26" : (primary ? "#fff4d6" : "rgba(255,244,214,0.72)");
        label.setStyle("""
                -fx-text-fill: %s;
                -fx-font-size: %s;
                -fx-font-weight: 900;
                """.formatted(color, primary ? "16" : "11"));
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
    static void applyPropertySetTile(Region tile, PropertyColor color, boolean complete, boolean mini) {
        String c = propertyColor(color);
        tile.setStyle("""
                -fx-min-width: %1$s; -fx-pref-width: %1$s; -fx-max-width: %1$s;
                -fx-min-height: %2$s; -fx-pref-height: %2$s;
                -fx-background-radius: 9;
                -fx-border-radius: 9;
                -fx-border-width: %3$s;
                -fx-border-color: %4$s;
                -fx-background-color:
                    linear-gradient(to bottom right, derive(%5$s, 24%%), %5$s 55%%, derive(%5$s, -16%%));
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.40), 8, 0, 0, 3)%6$s;
                -fx-padding: 5 4 5 4;
                -fx-alignment: center;
                """.formatted(
                mini ? "56" : "72",
                mini ? "72" : "94",
                complete ? "2.4" : "1",
                complete ? "#ffd54a" : "rgba(255,255,255,0.28)",
                c,
                complete ? ", dropshadow(gaussian, rgba(255,213,74,0.50), 16, 0, 0, 0)" : ""));
    }

    static void applyTileColorName(Label label, boolean mini) {
        label.setStyle("""
                -fx-text-fill: white;
                -fx-font-size: %s;
                -fx-font-weight: 900;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 3, 0, 0, 1);
                """.formatted(mini ? "9" : "10"));
    }

    static void applyTileCount(Label label, boolean mini) {
        label.setStyle("""
                -fx-text-fill: white;
                -fx-font-size: %s;
                -fx-font-weight: 900;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 3, 0, 0, 1);
                """.formatted(mini ? "15" : "20"));
    }

    static void applyTileBadge(Label label, boolean mini) {
        label.setStyle("-fx-font-size: %s; -fx-text-fill: #fff4d6;".formatted(mini ? "10" : "12"));
    }

    static void applyTableCaption(Label label) {
        label.setStyle("""
                -fx-font-size: 11;
                -fx-font-weight: 900;
                -fx-text-fill: rgba(255,217,140,0.78);
                -fx-padding: 0 0 2 2;
                """);
    }

    static void applyTableDivider(Region region) {
        region.setStyle("""
                -fx-min-height: 1;
                -fx-pref-height: 1;
                -fx-background-color:
                    linear-gradient(to right, transparent, rgba(255,217,140,0.35) 20%, rgba(255,217,140,0.35) 80%, transparent);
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
        if (BACKGROUND_IMAGE_URL != null) {
            // Translucent dark wash over the shared root background image so text stays legible.
            region.setStyle("""
                    -fx-background-color:
                        radial-gradient(center 18% 18%, radius 65%, rgba(255,239,196,0.12), transparent),
                        linear-gradient(to bottom right, rgba(8,26,20,0.82), rgba(14,51,40,0.68) 55%, rgba(60,44,16,0.74));
                    """);
            return;
        }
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

    private static String resolveBackgroundImageUrl() {
        URL resource = GuiStyles.class.getResource("/com/monopolydeal/ui/gui/background.png");
        return resource == null ? null : resource.toExternalForm();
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
                mini ? "62" : "120",
                mini ? "82" : "160",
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