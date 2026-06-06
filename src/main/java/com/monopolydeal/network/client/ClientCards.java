package com.monopolydeal.network.client;

import com.monopolydeal.domain.card.AbstractCard;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.RentCard;
import com.monopolydeal.domain.card.WildCard;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.network.protocol.CardView;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Turns the server's flat {@link CardView} DTOs back into real domain {@link Card} objects so the
 * client can reuse the same rendering/validation code as a local game. Each nested Client* subclass
 * overrides {@code getCardId()} to keep the server's original card id (instead of generating a new
 * UUID), which is essential so the client can refer to the exact same card when it sends moves back.
 */
final class ClientCards {

    private ClientCards() {
    }

    static Card toCard(CardView view) {
        CardType type = CardType.valueOf(view.type());
        return switch (type) {
            case PROPERTY -> new ClientPropertyCard(view);
            case WILD_PROPERTY -> new ClientWildCard(view);
            case ACTION -> {
                if (view.actionType() != null
                        && ActionType.valueOf(view.actionType()) == ActionType.RENT
                        && view.supportedColors() != null) {
                    yield new ClientRentCard(view);
                }
                yield new ClientActionCard(view);
            }
            default -> new ClientCard(view);
        };
    }

    private static class ClientCard extends AbstractCard {
        private final String effectiveId;

        ClientCard(CardView view) {
            super(view.name(), CardType.valueOf(view.type()), view.monetaryValue());
            this.effectiveId = view.cardId();
        }

        @Override
        public String getCardId() {
            return effectiveId;
        }
    }

    private static final class ClientActionCard extends ActionCard {
        private final String effectiveId;

        ClientActionCard(CardView view) {
            super(view.name(), view.monetaryValue(), ActionType.valueOf(view.actionType()));
            this.effectiveId = view.cardId();
        }

        @Override
        public String getCardId() {
            return effectiveId;
        }
    }

    private static final class ClientPropertyCard extends PropertyCard {
        private final String effectiveId;

        ClientPropertyCard(CardView view) {
            super(view.name(), view.monetaryValue(),
                    PropertyColor.valueOf(view.propertyColor()));
            this.effectiveId = view.cardId();
        }

        @Override
        public String getCardId() {
            return effectiveId;
        }
    }

    private static final class ClientWildCard extends WildCard {
        private final String effectiveId;

        ClientWildCard(CardView view) {
            super(view.name(), view.monetaryValue(), parseSupportedColors(view.supportedColors()));
            this.effectiveId = view.cardId();
        }

        @Override
        public String getCardId() {
            return effectiveId;
        }
    }

    private static final class ClientRentCard extends RentCard {
        private final String effectiveId;

        ClientRentCard(CardView view) {
            super(view.name(), view.monetaryValue(), parseSupportedColors(view.supportedColors()));
            this.effectiveId = view.cardId();
        }

        @Override
        public String getCardId() {
            return effectiveId;
        }
    }

    private static Set<PropertyColor> parseSupportedColors(List<String> colorNames) {
        if (colorNames == null || colorNames.isEmpty()) {
            return Collections.emptySet();
        }
        EnumSet<PropertyColor> colors = EnumSet.noneOf(PropertyColor.class);
        for (String name : colorNames) {
            colors.add(PropertyColor.valueOf(name));
        }
        return Collections.unmodifiableSet(colors);
    }
}
