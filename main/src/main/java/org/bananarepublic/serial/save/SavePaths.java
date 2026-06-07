package org.bananarepublic.serial.save;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Resolves where save files are stored on disk.
 * <p>
 * Production layout: {@code $HOME/.bananarepublic/saves/slot_N.json}.
 * Override with system property {@value #SAVES_DIR_PROPERTY} for tests or CI.
 * Falls back to repository {@code saves/} when the user directory cannot be
 * created.
 * </p>
 */
public final class SavePaths {

    /** System property to force a saves directory (absolute path). */
    public static final String SAVES_DIR_PROPERTY = "bananarepublic.saves.dir";

    /** Application folder under the user home directory. */
    public static final String APP_DIR_NAME = ".bananarepublic";

    /** Saves subdirectory name. */
    public static final String SAVES_DIR_NAME = "saves";

    /**
     * Number of manual save slots exposed in the UI (0 .. {@value #SLOT_COUNT} -
     * 1).
     */
    public static final int SLOT_COUNT = 5;

    /** Demo / bundled example file name (repository {@code saves/} only). */
    public static final String DEFAULT_EXAMPLE_FILE = "example-game-v1.json";

    /**
     * Constructs a new SavePaths.
     */
    private SavePaths() {
    }

    /**
     * Primary saves directory for the running application.
     *
     * @return existing or newly created user saves path, or repo {@code saves/}
     *         fallback
     */
    public static Path resolveSavesDirectory() {
        String override = System.getProperty(SAVES_DIR_PROPERTY);
        if (override != null && !override.isBlank()) {
            Path dir = Path.of(override).toAbsolutePath().normalize();
            ensureDirectory(dir);
            return dir;
        }

        Path userDir = Path.of(System.getProperty("user.home"), APP_DIR_NAME, SAVES_DIR_NAME)
                .toAbsolutePath()
                .normalize();
        if (ensureDirectory(userDir)) {
            return userDir;
        }

        return resolveRepositorySavesDirectory();
    }

    /**
     * Path for a numbered save slot file.
     *
     * @param slotIndex slot index from 0 to {@link #SLOT_COUNT} - 1
     * @return path to {@code slot_<n>.json}
     */
    public static Path slotFile(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= SLOT_COUNT) {
            throw new IllegalArgumentException("slotIndex must be 0.." + (SLOT_COUNT - 1));
        }
        return resolveSavesDirectory().resolve("slot_" + slotIndex + ".json");
    }

    /**
     * Resolves a file name inside {@link #resolveSavesDirectory()}.
     *
     * @param fileName file name only (no path segments)
     * @return resolved path
     */
    public static Path resolveFile(String fileName) {
        if (fileName.contains("/") || fileName.contains("\\")) {
            throw new IllegalArgumentException("fileName must not contain path separators");
        }
        return resolveSavesDirectory().resolve(fileName);
    }

    /**
     * Repository {@code saves/} folder for demos and development (not used when
     * user dir works).
     *
     * @return path to {@code saves} under repo or module root
     */
    public static Path resolveRepositorySavesDirectory() {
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
     * Path to the bundled example save in the repository.
     *
     * @return path to {@value #DEFAULT_EXAMPLE_FILE}
     */
    public static Path defaultExampleFile() {
        return resolveRepositorySavesDirectory().resolve(DEFAULT_EXAMPLE_FILE);
    }

    /**
     * Ensure directory.
     *
     * @param dir the dir
     * @return the ensure directory value
     */
    private static boolean ensureDirectory(Path dir) {
        try {
            Files.createDirectories(dir);
            return Files.isDirectory(dir);
        } catch (IOException e) {
            return false;
        }
    }
}
