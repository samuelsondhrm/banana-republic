package org.bananarepublic.data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Entry point for loading {@link GameSnapshot} instances from JSON on disk.
 * <p>
 * Resolves the repository {@value #SAVES_DIR_NAME} folder relative to the
 * process
 * working directory (repo root or {@code main/} module directory).
 * </p>
 */
public final class GameSnapshotLoader {

    /** Default demo save under {@value #SAVES_DIR_NAME}. */
    public static final String DEFAULT_EXAMPLE_FILE = "example-game-v1.json";

    /** Directory name for save files at the repo root. */
    public static final String SAVES_DIR_NAME = "saves";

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
     * Loads {@code fileName} from {@link #resolveSavesDirectory()}.
     *
     * @param fileName file name only (e.g. {@value #DEFAULT_EXAMPLE_FILE})
     * @return parsed snapshot
     * @throws SaveLoadException if parsing fails
     * @throws IOException       if the file cannot be read
     * @see #resolveSaveFile(String)
     */
    public static GameSnapshot loadFromSavesDirectory(String fileName) throws SaveLoadException, IOException {
        return load(resolveSaveFile(fileName));
    }

    /**
     * Loads the bundled demo save {@value #DEFAULT_EXAMPLE_FILE}.
     *
     * @return parsed example snapshot
     * @throws SaveLoadException if parsing fails
     * @throws IOException       if the file cannot be read
     */
    public static GameSnapshot loadDefaultExample() throws SaveLoadException, IOException {
        return loadFromSavesDirectory(DEFAULT_EXAMPLE_FILE);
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
     * Locates the {@value #SAVES_DIR_NAME} directory for demo and local testing.
     * <p>
     * Checks {@code ./saves} first, then {@code ../saves} when running from the
     * {@code main/} Maven module directory.
     * </p>
     *
     * @return path to the saves directory (may not exist yet)
     */
    public static Path resolveSavesDirectory() {
        Path cwd = Path.of("").toAbsolutePath().normalize();
        Path direct = cwd.resolve(SAVES_DIR_NAME);
        if (Files.isDirectory(direct)) {
            return direct;
        }
        Path parent = cwd.getParent();
        if (parent != null) {
            Path nested = parent.resolve(SAVES_DIR_NAME);
            if (Files.isDirectory(nested)) {
                return nested;
            }
        }
        return direct;
    }

    /**
     * Resolves {@code saves/<fileName>} using {@link #resolveSavesDirectory()}.
     *
     * @param fileName save file name
     * @return full path to the save file
     */
    public static Path resolveSaveFile(String fileName) {
        return resolveSavesDirectory().resolve(fileName);
    }

    /**
     * Checked exception for load/parse failures (invalid JSON, bad version, missing
     * fields).
     */
    public static class SaveLoadException extends Exception {

        /**
         * @param message human-readable error description
         */
        public SaveLoadException(String message) {
            super(message);
        }

        /**
         * @param message human-readable error description
         * @param cause   underlying parse or I/O exception
         */
        public SaveLoadException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Smoke test: load {@value #DEFAULT_EXAMPLE_FILE} and print a short summary.
     * <p>
     * Run from repo root:
     * {@code mvn -f main compile exec:java -Dexec.mainClass=org.bananarepublic.data.GameSnapshotLoader}
     * </p>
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
