package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.value.PropertyColor;
import javafx.scene.control.Label;

final class GuiStyles {
    static final String FONT_FAMILY = "\"Avenir Next\", \"Inter\", \"SF Pro Display\", Arial, sans-serif";
    static final String ROOT = "-fx-font-family: " + FONT_FAMILY + ";"
            + "-fx-background-color: linear-gradient(to bottom right, #12372f, #1b4c3d 46%, #e8d8a8);";
    static final String START = "-fx-background-color: "
            + "radial-gradient(center 20% 20%, radius 70%, rgba(255,255,255,0.20), transparent), "
            + "linear-gradient(to bottom right, #0f332d, #175242 58%, #e0be68);";
    static final String PANEL = "-fx-background-color: rgba(255,255,255,0.92);"
            + "-fx-border-color: rgba(14,43,37,0.12);";
    static final String CURRENT_PLAYER_PANEL = "-fx-background-color: rgba(255,255,255,0.96);"
            + "-fx-border-color: rgba(244,211,94,0.70); -fx-border-width: 0 3 0 0;";
    static final String CARD_BASE = "-fx-pref-width: 118; -fx-pref-height: 142;"
            + "-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-width: 2;"
            + "-fx-border-color: rgba(8,28,25,0.18);"
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.18), 12, 0.22, 0, 4);";
    static final String MINI_CARD_SIZE = "-fx-pref-width: 86; -fx-pref-height: 104;";

    private GuiStyles() {
    }

    static void applyStatusPill(Label label) {
        label.setStyle("-fx-padding: 7 12; -fx-background-color: rgba(255,255,255,0.12);"
                + "-fx-background-radius: 999; -fx-text-fill: #f3ead0;"
                + "-fx-font-size: 12; -fx-font-weight: 700;");
    }

    static void applyEmptyLabel(Label label) {
        label.setStyle("-fx-text-fill: rgba(36,68,61,0.55); -fx-font-style: italic;");
    }

    static String primaryButton() {
        return "-fx-cursor: hand; -fx-background-radius: 7; -fx-border-radius: 7;"
                + "-fx-font-weight: 900; -fx-background-color: #d71f32; -fx-text-fill: white;";
    }

    static String secondaryButton() {
        return "-fx-cursor: hand; -fx-background-radius: 7; -fx-border-radius: 7;"
                + "-fx-font-weight: 900; -fx-background-color: rgba(255,255,255,0.12);"
                + "-fx-text-fill: white; -fx-border-color: rgba(255,255,255,0.18);";
    }

    static String actionButton() {
        return "-fx-cursor: hand; -fx-background-radius: 7; -fx-border-radius: 7;"
                + "-fx-font-weight: 900; -fx-min-width: 104; -fx-min-height: 38;"
                + "-fx-background-color: #f3d46b; -fx-text-fill: #18362f;";
    }

    static String cardBackground(Card card) {
        return switch (card.getType()) {
            case MONEY -> "-fx-background-color: linear-gradient(to bottom, #e8f5cf, #b4d36f);";
            case PROPERTY -> "-fx-background-color: linear-gradient(to bottom, #f8fbff, #c5dff1);";
            case WILD_PROPERTY -> "-fx-background-color: linear-gradient(to bottom right, #f9e27d, #72c0a2 48%, #5b7dd8);";
            case ACTION -> "-fx-background-color: linear-gradient(to bottom, #ffe4e7, #f4a0aa);";
            case RULE -> "-fx-background-color: linear-gradient(to bottom, #eeeeee, #cccccc);";
        };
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
}
