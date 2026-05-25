package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.value.PropertyColor;
import javafx.scene.control.Label;

final class GuiStyles {
    private GuiStyles() {
    }

    static void applyStatusPill(Label label) {
        label.getStyleClass().add("status-pill");
    }

    static void applyEmptyLabel(Label label) {
        label.setStyle("-fx-text-fill: rgba(36,68,61,0.55); -fx-font-style: italic;");
    }

    static String cardClass(Card card) {
        return switch (card.getType()) {
            case MONEY -> "card-money";
            case PROPERTY -> "card-property";
            case WILD_PROPERTY -> "card-wild-property";
            case ACTION -> "card-action";
            case RULE -> "card-rule";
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
