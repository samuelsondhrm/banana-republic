package org.bananarepublic.core.game;

/**
 * Represents a "Kartu Temuan".
 */
public enum DevelopmentCard {
    PENJAGA("Knight", "a Knight"),
    PROGRESS("Innovation", "an Innovation"),
    PRESTASI("Victory Point", "a Victory Point");

    // below cards should be under prestasi
    /**
     * JALUR_TERPANJANG("Longest Road", "The Longest Road"),
     * PASUKAN_TERBESAR("Army", "The Largest Army");
     **/

    private final String name;
    private final String description;

    private DevelopmentCard(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String toFancyString() {
        return this.description;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
