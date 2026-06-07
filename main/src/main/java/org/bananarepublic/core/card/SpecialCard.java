package org.bananarepublic.core.card;

import org.bananarepublic.api.plugin.card.CardEffectScope;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;

/**
 * Kartu spesial pencapaian yang diberikan otomatis berdasarkan kondisi
 * dan dapat berpindah tangan antar pemain.
 *
 * Berbeda dari DevelopmentCard yang dibeli dari deck:
 * - SpecialCard diberikan otomatis oleh engine
 * - SpecialCard bisa berpindah ke pemain lain saat ada yang melampaui threshold
 * - SpecialCard bernilai 2 VP masing-masing
 */
public class SpecialCard implements DevelopmentCard {
    /**
     * Type represents the Type enum.
     */
    public enum Type {
        /**
         * The longest_road enum constant.
         */
        LONGEST_ROAD, // Jalan terpanjang, diberikan saat pemain punya > 5 dan connected road
                      // terpanjang
        /**
         * The largest_army enum constant.
         */
        LARGEST_ARMY, // Pasukan terbesar, diberikan saat pemain memindahkan > 3 penjaga dan jumlah
                      // pasukan terbanyak
        /**
         * The victory_point.
         */
        VICTORY_POINT // Kartu poin kemenangan biasa, diberikan saat pemain mainkan kartu ini
    }

    /**
     * The type.
     */
    private final Type type;

    /**
     * Constructs a new SpecialCard.
     *
     * @param type the type
     */
    public SpecialCard(Type type) {
        this.type = type;
    }

    /**
     * Gets the card name.
     *
     * @return the get card name value
     */
    @Override
    public String getCardName() {
        switch (type) {
            case LONGEST_ROAD:
                return "Jalur Terpanjang";
            case LARGEST_ARMY:
                return "Pasukan Terbesar";
            case VICTORY_POINT:
                return "Poin Kemenangan";
            default:
                return "Kartu Spesial";
        }
    }

    /**
     * Gets the description.
     *
     * @return the get description value
     */
    @Override
    public String getDescription() {
        return getCardName() + " memberikan 1 VP kepada pemiliknya.";
    }

    /**
     * Apply effect.
     *
     * @param scope the scope
     * @param target the target
     */
    @Override
    public void applyEffect(CardEffectScope scope, Player target) {
        // Special cards are awarded automatically by the engine; playing them is a
        // no-op.
    }

    /**
     * Gets the type.
     *
     * @return the get type value
     */
    public Type getType() {
        return type;
    }
}
