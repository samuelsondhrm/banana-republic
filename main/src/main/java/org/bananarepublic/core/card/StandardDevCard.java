package org.bananarepublic.core.card;

import org.bananarepublic.api.plugin.card.CardEffectScope;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;

/**
 * Built-in development cards stored in the deck and player hands.
 */
public enum StandardDevCard implements DevelopmentCard {
    KNIGHT("Knight", "Move Purple Nimon and steal a resource."),
    PROGRESS("Progress", "Placeholder progress card."),
    VICTORY_POINT("Victory Point", "Hidden victory point.");

    private final String cardName;
    private final String description;

    StandardDevCard(String cardName, String description) {
        this.cardName = cardName;
        this.description = description;
    }

    @Override
    public String getCardName() {
        return cardName;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public void applyEffect(CardEffectScope scope, Player target) {
        // Card-specific effects are handled by the game engine when played.
    }

    /**
     * Parses a save-file card id (supports legacy aliases).
     *
     * @param id card id from JSON
     * @return matching standard card, or null if unknown
     */
    public static StandardDevCard fromSaveId(String id) {
        if (id == null) {
            return null;
        }
        return switch (id) {
            case "KNIGHT", "PENJAGA" -> KNIGHT;
            case "PROGRESS" -> PROGRESS;
            case "VICTORY_POINT", "PRESTASI" -> VICTORY_POINT;
            default -> {
                try {
                    yield valueOf(id);
                } catch (IllegalArgumentException e) {
                    yield null;
                }
            }
        };
    }

    /**
     * Stable id written to save files.
     *
     * @return save id string
     */
    public String toSaveId() {
        return name();
    }
}
