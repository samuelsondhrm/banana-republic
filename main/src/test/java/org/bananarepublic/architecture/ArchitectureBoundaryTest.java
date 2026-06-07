package org.bananarepublic.architecture;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * ArchitectureBoundaryTest represents the Architecture boundary test class.
 */
class ArchitectureBoundaryTest {
    /**
     * The main_source.
     */
    private static final Path MAIN_SOURCE = Path.of("src/main/java");

    /**
     * Core does not import ui.
     *
     * @throws IOException if an error occurs
     */
    @Test
    void coreDoesNotImportUi() throws IOException {
        assertNoMatches("org/bananarepublic/core", List.of("import org.bananarepublic.ui."));
    }

    /**
     * Ui does not mutate core resources directly.
     *
     * @throws IOException if an error occurs
     */
    @Test
    void uiDoesNotMutateCoreResourcesDirectly() throws IOException {
        assertNoMatches("org/bananarepublic/ui",
                List.of(".removeResource(", ".addResource(", ".returnResource(", ".takeResource("));
    }

    /**
     * Api model and game packages are removed from main imports.
     *
     * @throws IOException if an error occurs
     */
    @Test
    void apiModelAndGamePackagesAreRemovedFromMainImports() throws IOException {
        assertNoMatches("org/bananarepublic",
                List.of("org.bananarepublic.api." + "model", "org.bananarepublic.api." + "game"));
    }

    /**
     * View does not depend on core services.
     *
     * @throws IOException if an error occurs
     */
    @Test
    void viewDoesNotDependOnCoreServices() throws IOException {
        assertNoMatches("org/bananarepublic/ui/view", List.of("org.bananarepublic.core.service"));
    }

    /**
     * Assert no matches.
     *
     * @param relativeDirectory the relative directory
     * @param forbidden the forbidden
     * @throws IOException if an error occurs
     */
    private static void assertNoMatches(String relativeDirectory, List<String> forbidden) throws IOException {
        Path root = MAIN_SOURCE.resolve(relativeDirectory);
        try (var files = Files.walk(root)) {
            List<String> violations = files
                    .filter(path -> path.toString().endsWith(".java"))
                    .flatMap(path -> matches(path, forbidden).stream())
                    .toList();
            assertTrue(violations.isEmpty(), () -> String.join(System.lineSeparator(), violations));
        }
    }

    /**
     * Matches.
     *
     * @param path the path
     * @param forbidden the forbidden
     * @return the matches value
     */
    private static List<String> matches(Path path, List<String> forbidden) {
        try {
            String text = Files.readString(path);
            return forbidden.stream()
                    .filter(text::contains)
                    .map(pattern -> path + " contains " + pattern)
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + path, e);
        }
    }
}
