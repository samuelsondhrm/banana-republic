package org.bananarepublic.core.card;

import org.bananarepublic.api.plugin.card.CardEffectScope;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;

/**
 * Monopoly card (Monopoli).
 * Choose a resource type and take all copies of that type from other players.
 */
public class MonopolyCard implements DevelopmentCard {
    /**
     * The singleton instance.
     */
    public static final MonopolyCard INSTANCE = new MonopolyCard();

    /**
     * Resource type chosen by the player for the next play of this card, if any.
     * Set by the UI layer before {@code useDevelopmentCard} is invoked.
     */
    private ResourceType chosenType;

    /**
     * Constructs a new MonopolyCard.
     */
    private MonopolyCard() {
    }

    /**
     * Sets the resource type the player chose to monopolize on the next play.
     *
     * @param type the chosen resource type
     */
    public void setChosenType(ResourceType type) {
        this.chosenType = type;
    }

    /**
     * Gets the card name.
     *
     * @return the get card name value
     */
    @Override
    public String getCardName() {
        return "Monopoli";
    }

    /**
     * Gets the description.
     *
     * @return the get description value
     */
    @Override
    public String getDescription() {
        return "Memilih 1 jenis sumber daya, lalu semua pemain lain harus menyerahkan seluruh kartu sumber daya jenis tersebut.";
    }

    /**
     * Apply effect.
     *
     * @param scope  the scope
     * @param target the target
     */
    @Override
    public void applyEffect(CardEffectScope scope, Player target) {
        ResourceType selectedType = this.chosenType;
        this.chosenType = null;

        if (selectedType == null) {
            // No explicit choice (e.g. bot play): pick the type most abundant among
            // all OTHER players.
            int maxFound = -1;
            for (ResourceType type : ResourceType.values()) {
                int currentTotal = 0;
                for (Player p : scope.view().getAllPlayers()) {
                    if (!p.equals(target)) {
                        currentTotal += p.getResourceCount(type);
                    }
                }
                if (currentTotal > maxFound) {
                    maxFound = currentTotal;
                    selectedType = type;
                }
            }
        }

        // Steal all resources of selectedType from other players
        for (Player p : scope.view().getAllPlayers()) {
            if (!p.equals(target)) {
                int count = p.getResourceCount(selectedType);
                if (count > 0) {
                    p.removeResource(selectedType, count);
                    target.addResource(selectedType, count);
                }
            }
        }
    }
}
