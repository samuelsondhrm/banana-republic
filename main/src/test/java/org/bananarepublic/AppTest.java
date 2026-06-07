package org.bananarepublic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * AppTest represents the App test class.
 */
public class AppTest {
    /**
     * Test app initialization.
     */
    @Test
    void testAppInitialization() {
        App app = new App();
        assertNotNull(app);
    }

    /**
     * Test resource loading.
     */
    @Test
    void testResourceLoading() {
        java.io.InputStream stream = getClass().getResourceAsStream("/assets/water-tile.gif");
        assertNotNull(stream, "water-tile.gif stream should not be null");
        System.out.println("Resource stream loaded successfully in test!");
    }
}
