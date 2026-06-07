package org.bananarepublic.serial.json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.bananarepublic.serial.save.SavePaths;
import org.bananarepublic.serial.snapshot.GameSnapshot;

/**
 * Entry point for loading {@link GameSnapshot} instances from JSON on disk.
 */
public final class GameSnapshotLoader {

    /**
     * Utility class; use static methods only.
     */
    private GameSnapshotLoader() {
    }

    /**
     * Reads UTF-8 JSON from {@code path} and parses it into a {@link GameSnapshot}.
     *
     * @param path absolute or relative path to a {@code .json} save file
     * @return parsed immutable snapshot
     * @throws SaveLoadException if the file is missing, JSON is invalid, or schema
     *                           checks fail
     * @throws IOException       if the file cannot be read
     */
    public static GameSnapshot load(Path path) throws SaveLoadException, IOException {
        if (!Files.exists(path)) {
            throw new SaveLoadException("Save file not found: " + path);
        }
        String json = Files.readString(path, StandardCharsets.UTF_8);
        return GameSnapshotJsonMapper.fromJson(json);
    }

    /**
     * Loads {@code fileName} from {@link SavePaths#resolveSavesDirectory()}.
     *
     * @param fileName file name only (e.g. {@link SavePaths#DEFAULT_EXAMPLE_FILE})
     * @return parsed snapshot
     * @throws SaveLoadException if parsing fails
     * @throws IOException       if the file cannot be read
     */
    public static GameSnapshot loadFromSavesDirectory(String fileName) throws SaveLoadException, IOException {
        return load(SavePaths.resolveFile(fileName));
    }

    /**
     * Loads the bundled demo save from the repository {@code saves/} folder.
     *
     * @return parsed example snapshot
     * @throws SaveLoadException if parsing fails
     * @throws IOException       if the file cannot be read
     */
    public static GameSnapshot loadDefaultExample() throws SaveLoadException, IOException {
        return load(SavePaths.defaultExampleFile());
    }

    /**
     * Parses JSON already held in memory (no file I/O).
     *
     * @param json raw JSON text of a v1 save file
     * @return parsed snapshot
     * @throws SaveLoadException if JSON or schema validation fails
     */
    public static GameSnapshot loadFromJsonString(String json) throws SaveLoadException {
        return GameSnapshotJsonMapper.fromJson(json);
    }

    /**
     * Resolves the directory that stores save files.
     *
     * @return path to the saves directory
     * @deprecated use {@link SavePaths#resolveSavesDirectory()}
     */
    @Deprecated
    public static Path resolveSavesDirectory() {
        return SavePaths.resolveSavesDirectory();
    }

    /**
     * Resolves a save file path by file name.
     *
     * @param fileName the save file name
     * @return path to the save file
     * @deprecated use {@link SavePaths#resolveFile(String)}
     */
    @Deprecated
    public static Path resolveSaveFile(String fileName) {
        return SavePaths.resolveFile(fileName);
    }

    /**
     *
     * @deprecated use {@link SavePaths#DEFAULT_EXAMPLE_FILE}
     */
    @Deprecated
    public static final String DEFAULT_EXAMPLE_FILE = SavePaths.DEFAULT_EXAMPLE_FILE;

    /**
     * @deprecated use {@link SavePaths#SAVES_DIR_NAME}
     */
    @Deprecated
    public static final String SAVES_DIR_NAME = SavePaths.SAVES_DIR_NAME;

    /**
     * Checked exception for load/parse failures (invalid JSON, bad version, missing
     * fields).
     */
    public static class SaveLoadException extends Exception {

        /**
         * Constructs a new SaveLoadException.
         *
         * @param message the message
         */
        public SaveLoadException(String message) {
            super(message);
        }

        /**
         * Constructs a new SaveLoadException.
         *
         * @param message the message
         * @param cause   the cause
         */
        public SaveLoadException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Smoke test: load the repository example save and print a short summary.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        try {
            GameSnapshot snapshot = loadDefaultExample();
            System.out.println("Loaded save v" + snapshot.version() + " @ " + snapshot.timestamp());
            System.out.println("Players: " + snapshot.players().size());
            System.out.println("Tiles: " + snapshot.mapConfig().tiles().size());
            System.out.println(
                    "Active: " + snapshot.players().get(snapshot.turn().currentPlayerIndex()).name());
        } catch (Exception e) {
            System.err.println("Load failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
