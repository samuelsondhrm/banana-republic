package org.bananarepublic.serial.save;

import org.bananarepublic.core.engine.GameEngine;
import org.bananarepublic.serial.json.GameSnapshotJsonWriter;
import org.bananarepublic.serial.json.GameSnapshotLoader;
import org.bananarepublic.serial.snapshot.GameSnapshot;
import org.bananarepublic.serial.snapshot.GameSnapshotCapture;
import org.bananarepublic.serial.snapshot.GameSnapshotRestore;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * High-level save and load API for slot-based persistence.
 */
public final class GameSaveService {

    /**
     * Constructs a new GameSaveService.
     */
    private GameSaveService() {
    }

    /**
     * Saves the game to a numbered slot (atomic write via temp file).
     *
     * @param slotIndex slot 0 .. {@link SavePaths#SLOT_COUNT} - 1
     * @param snapshot  state to write
     * @throws GameSnapshotLoader.SaveLoadException if validation fails
     * @throws IOException                          if the file cannot be written
     */
    public static void saveToSlot(int slotIndex, GameSnapshot snapshot)
            throws GameSnapshotLoader.SaveLoadException, IOException {
        Path target = SavePaths.slotFile(slotIndex);
        writeAtomic(target, GameSnapshotJsonWriter.toJson(snapshot));
    }

    /**
     * Loads a game from a numbered slot.
     *
     * @param slotIndex slot index
     * @return parsed snapshot
     * @throws GameSnapshotLoader.SaveLoadException if parsing fails
     * @throws IOException                          if the file is missing or
     *                                              unreadable
     */
    public static GameSnapshot loadFromSlot(int slotIndex) throws GameSnapshotLoader.SaveLoadException, IOException {
        return GameSnapshotLoader.load(SavePaths.slotFile(slotIndex));
    }

    /**
     * Restores live game state from a slot.
     *
     * @param slotIndex slot index
     * @return restored game engine
     * @throws GameSnapshotLoader.SaveLoadException if parsing fails
     * @throws IOException                          if the file is missing or
     *                                              unreadable
     */
    public static GameEngine loadGameFromSlot(int slotIndex)
            throws GameSnapshotLoader.SaveLoadException, IOException {
        return restore(loadFromSlot(slotIndex));
    }

    /**
     * Restore.
     *
     * @param snapshot the snapshot
     * @return the restore value
     */
    public static GameEngine restore(GameSnapshot snapshot) {
        return GameSnapshotRestore.restore(snapshot);
    }

    /**
     * Returns whether a slot file exists.
     *
     * @param slotIndex slot index
     * @return true if {@code slot_N.json} exists
     */
    public static boolean slotExists(int slotIndex) {
        return Files.exists(SavePaths.slotFile(slotIndex));
    }

    /**
     * Deletes the save file in the specified slot.
     *
     * @param slotIndex slot index
     * @return true if the file was deleted, false otherwise
     * @throws IOException if an I/O error occurs
     */
    public static boolean deleteSlot(int slotIndex) throws IOException {
        return Files.deleteIfExists(SavePaths.slotFile(slotIndex));
    }

    /**
     * Lists existing slot files with metadata.
     *
     * @return slot descriptors for slots that exist on disk
     */
    public static List<SlotInfo> listOccupiedSlots() {
        List<SlotInfo> slots = new ArrayList<>();
        for (int i = 0; i < SavePaths.SLOT_COUNT; i++) {
            Path path = SavePaths.slotFile(i);
            if (Files.exists(path)) {
                slots.add(new SlotInfo(i, path, Optional.empty()));
            }
        }
        return slots;
    }

    /**
     * Captures and saves the current game to a slot.
     *
     * @param slotIndex             slot index
     * @param engine                live game
     * @param phase                 turn phase for the save file
     * @param timerSecondsLeft      timer value
     * @param devCardBoughtThisTurn dev card flag
     * @param robberPhaseComplete   robber flag
     * @throws GameSnapshotLoader.SaveLoadException if validation fails
     * @throws IOException                          if write fails
     */
    public static void saveGameToSlot(
            int slotIndex,
            GameEngine engine,
            GameSnapshot.TurnPhase phase,
            int timerSecondsLeft,
            boolean devCardBoughtThisTurn,
            boolean robberPhaseComplete) throws GameSnapshotLoader.SaveLoadException, IOException {
        GameSnapshot snapshot = GameSnapshotCapture.capture(
                engine, phase, timerSecondsLeft, devCardBoughtThisTurn, robberPhaseComplete);
        saveToSlot(slotIndex, snapshot);
    }

    /**
     * Write atomic.
     *
     * @param target the target
     * @param json the json
     * @throws IOException if an error occurs
     */
    private static void writeAtomic(Path target, String json) throws IOException {
        Files.createDirectories(target.getParent());
        Path temp = target.resolveSibling(target.getFileName().toString() + ".tmp");
        Files.writeString(temp, json, StandardCharsets.UTF_8);
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    /**
     * Describes an occupied save slot.
     *
     * @param index slot index
     * @param path  file path
     * @param label optional display label
     */
    public record SlotInfo(int index, Path path, Optional<String> label) {
    }

}
