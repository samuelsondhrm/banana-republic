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
    public static final MonopolyCard INSTANCE = new MonopolyCard();

    private MonopolyCard() {
    }

    @Override
    public String getCardName() {
        return "Monopoli";
    }

    @Override
    public String getDescription() {
        return "Memilih 1 jenis sumber daya, lalu semua pemain lain harus menyerahkan seluruh kartu sumber daya jenis tersebut.";
    }

    @Override
    public void applyEffect(CardEffectScope scope, Player target) {
        // Find which resource type is most abundant among all OTHER players
        ResourceType selectedType = ResourceType.WOOD;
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
