package org.bananarepublic.core.card;

import org.bananarepublic.api.plugin.card.CardEffectScope;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;

/**
 * Built-in development cards stored in the deck and player hands.
 */
public enum StandardDevCard implements DevelopmentCard {
    /**
     * The knight enum constant.
     */
    KNIGHT("Knight", "Move Purple Nimon and steal a resource."),
    /**
     * The progress enum constant.
     */
    PROGRESS("Progress", "Placeholder progress card."),
    /**
     * Victory_point.
     *
     * @return the victory_point value
     */
    VICTORY_POINT("Victory Point", "Hidden victory point.");

    /**
     * The card name.
     */
    private final String cardName;
    /**
     * The description.
     */
    private final String description;

    /**
     * Constructs a new StandardDevCard.
     *
     * @param cardName the card name
     * @param description the description
     */
    StandardDevCard(String cardName, String description) {
        this.cardName = cardName;
        this.description = description;
    }

    /**
     * Gets the card name.
     *
     * @return the get card name value
     */
    @Override
    public String getCardName() {
        return cardName;
    }

    /**
     * Gets the description.
     *
     * @return the get description value
     */
    @Override
    public String getDescription() {
        return description;
    }

    /**
     * Apply effect.
     *
     * @param scope the scope
     * @param target the target
     */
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
