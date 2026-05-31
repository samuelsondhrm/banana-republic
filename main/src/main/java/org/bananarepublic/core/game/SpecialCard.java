package org.bananarepublic.core.game;

/**
 * Kartu spesial pencapaian yang diberikan otomatis berdasarkan kondisi
 * dan dapat berpindah tangan antar pemain.
 *
 * Berbeda dari DevelopmentCard yang dibeli dari deck:
 * - SpecialCard diberikan otomatis oleh engine
 * - SpecialCard bisa berpindah ke pemain lain saat ada yang melampaui threshold
 * - SpecialCard bernilai 2 VP masing-masing
 */
public enum SpecialCard {
    JALUR_TERPANJANG,  // Jalan terpanjang — diberikan saat pemain punya ≥5 connected roads
    PASUKAN_TERBESAR   // Pasukan terbesar — diberikan saat pemain mainkan ≥3 Penjaga (Knight)
}
