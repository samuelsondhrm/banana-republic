package org.bananarepublic.architecture;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

class ArchitectureBoundaryTest {
    private static final Path MAIN_SOURCE = Path.of("src/main/java");

    @Test
    void coreDoesNotImportUi() throws IOException {
        assertNoMatches("org/bananarepublic/core", List.of("import org.bananarepublic.ui."));
    }

    @Test
    void uiDoesNotMutateCoreResourcesDirectly() throws IOException {
        assertNoMatches("org/bananarepublic/ui",
                List.of(".removeResource(", ".addResource(", ".returnResource(", ".takeResource("));
    }

    @Test
    void apiModelAndGamePackagesAreRemovedFromMainImports() throws IOException {
        assertNoMatches("org/bananarepublic",
                List.of("org.bananarepublic.api." + "model", "org.bananarepublic.api." + "game"));
    }

    @Test
    void viewDoesNotDependOnCoreServices() throws IOException {
        assertNoMatches("org/bananarepublic/ui/view", List.of("org.bananarepublic.core.service"));
    }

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
