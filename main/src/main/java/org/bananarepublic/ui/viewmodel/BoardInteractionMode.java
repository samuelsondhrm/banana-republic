package org.bananarepublic.ui.viewmodel;

/**
 * State machine for board interaction modes.
 * Managed by GameViewModel.interactionModeProperty().
 * 
 * State transitions:
 * IDLE ──[klik buildPipeBtn]──→ PLACING_ROAD
 * IDLE ──[klik buildPosBtn]───→ PLACING_POST
 * IDLE ──[klik buildLabBtn]───→ PLACING_LAB
 * IDLE ──[roll 7 / Knight]────→ MOVING_ROBBER
 * 
 * Any mode ──[Escape / klik btn lagi]──→ IDLE (cancel)
 * Any mode ──[valid placement]──────────→ IDLE (action executed)
 */
public enum BoardInteractionMode {
    /**
     * The idle enum constant.
     */
    IDLE, // Default, tidak ada aksi
    /**
     * The placing_road enum constant.
     */
    PLACING_ROAD, // Klik 1 edge yang valid untuk bangun jalan
    /**
     * The placing_post enum constant.
     */
    PLACING_POST, // Klik vertex untuk bangun pos pantau
    /**
     * The placing_lab enum constant.
     */
    PLACING_LAB, // Klik vertex (yang sudah ada pos) untuk upgrade
    /**
     * The moving_robber.
     */
    MOVING_ROBBER, // Klik hex untuk pindahkan Nimon Ungu
    /**
     * The placing_road_free (Road Building card).
     */
    PLACING_ROAD_FREE // Klik edge untuk bangun jalan gratis (kartu Pembangunan Jalan)
}
