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

    @Test
    void testGameViewFxmlLoad() {
        try {
            javafx.application.Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // Already started
        }
        
        // Initialize AppSession with a dummy gvm
        java.util.List<org.bananarepublic.core.setup.DefaultGameSetup.PlayerConfig> configs = new java.util.ArrayList<>();
        configs.add(new org.bananarepublic.core.setup.DefaultGameSetup.PlayerConfig(0, "Kebin", "#C0392B", "Human"));
        configs.add(new org.bananarepublic.core.setup.DefaultGameSetup.PlayerConfig(1, "Gro", "#2980B9", "Human"));
        configs.add(new org.bananarepublic.core.setup.DefaultGameSetup.PlayerConfig(2, "Stewart", "#E67E22", "Human"));
        org.bananarepublic.core.engine.GameEngine engine = org.bananarepublic.core.engine.GameEngineFactory
                .create(new org.bananarepublic.core.setup.DefaultGameSetup(configs, 42L));
        org.bananarepublic.ui.viewmodel.GameViewModel gameVM = new org.bananarepublic.ui.viewmodel.GameViewModel(engine);
        org.bananarepublic.app.AppSession.getInstance().setGameViewModel(gameVM);

        final Throwable[] error = new Throwable[1];
        java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
        javafx.application.Platform.runLater(() -> {
            try {
                javafx.fxml.FXMLLoader.load(getClass().getResource("/fxml/GameView.fxml"));
            } catch (Throwable t) {
                error[0] = t;
            } finally {
                latch.countDown();
            }
        });
        
        try {
            latch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        if (error[0] != null) {
            System.err.println("--- FXML LOAD ERROR CAUSE START ---");
            error[0].printStackTrace();
            if (error[0].getCause() != null) {
                System.err.println("--- CAUSE ---");
                error[0].getCause().printStackTrace();
            }
            System.err.println("--- FXML LOAD ERROR CAUSE END ---");
            org.junit.jupiter.api.Assertions.fail("FXML Load failed: " + error[0].getMessage(), error[0]);
        }
    }
}
