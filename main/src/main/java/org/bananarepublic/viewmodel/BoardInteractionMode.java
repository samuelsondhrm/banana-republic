package org.bananarepublic.viewmodel;

/**
 * State machine for board interaction modes.
 * Managed by GameViewModel.interactionModeProperty().
 * 
 * State transitions:
 *   IDLE ──[klik buildPipeBtn]──→ PLACING_ROAD
 *   IDLE ──[klik buildPosBtn]───→ PLACING_POST
 *   IDLE ──[klik buildLabBtn]───→ PLACING_LAB
 *   IDLE ──[roll 7 / Knight]────→ MOVING_ROBBER
 *   
 *   Any mode ──[Escape / klik btn lagi]──→ IDLE (cancel)
 *   Any mode ──[valid placement]──────────→ IDLE (action executed)
 */
public enum BoardInteractionMode {
    IDLE,           // Default, tidak ada aksi
    PLACING_ROAD,   // Klik 2 vertex berurutan untuk bangun jalan
    PLACING_POST,   // Klik vertex untuk bangun pos pantau
    PLACING_LAB,    // Klik vertex (yang sudah ada pos) untuk upgrade
    MOVING_ROBBER   // Klik hex untuk pindahkan Nimon Ungu
}
