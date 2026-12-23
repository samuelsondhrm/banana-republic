package org.bananarepublic.serial;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.BoardGenerator;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.GameSetup;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.core.board.DefaultBoardGenerator;
import org.bananarepublic.core.engine.GameEngine;
import org.bananarepublic.core.engine.GameEngineFactory;
import org.bananarepublic.core.player.DefaultPlayer;
import org.bananarepublic.plugin.PluginRegistry;
import org.bananarepublic.serial.json.GameSnapshotJsonMapper;
import org.bananarepublic.serial.json.GameSnapshotJsonWriter;
import org.bananarepublic.serial.save.GameSaveService;
import org.bananarepublic.serial.save.SavePaths;
import org.bananarepublic.serial.snapshot.GameSnapshot;
import org.bananarepublic.serial.snapshot.GameSnapshotCapture;
import org.bananarepublic.core.card.StandardDevCard;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * SaveTest represents the Save test class.
 */
class SaveTest {

    /**
     * The temp dir.
     */
    @TempDir
    Path tempDir;

    /**
     * Json round trip preserves player count.
     *
     * @throws Exception if an error occurs
     */
    @Test
    void jsonRoundTripPreservesPlayerCount() throws Exception {
        System.setProperty(SavePaths.SAVES_DIR_PROPERTY, tempDir.toString());

        GameEngine context = GameEngineFactory.create(new TestGameSetup());
        GameSnapshot original = GameSnapshotCapture.capture(
                context,
                GameSnapshot.TurnPhase.TRADE_BUILD,
                60,
                false,
                true);

        String json = GameSnapshotJsonWriter.toJson(original);
        GameSnapshot parsed = GameSnapshotJsonMapper.fromJson(json);

        assertEquals(original.players().size(), parsed.players().size());
        assertEquals(original.mapConfig().tiles().size(), parsed.mapConfig().tiles().size());
        assertEquals(original.mapConfig().harbors().size(), parsed.mapConfig().harbors().size());
        assertTrue(json.contains("\"harbors\""));
    }

    /**
     * Save and restore preserve explicit harbor configuration.
     */
    @Test
    void saveLoadPreservesHarbors() {
        GameEngine context = GameEngineFactory.create(new TestGameSetup());
        GameSnapshot snapshot = GameSnapshotCapture.capture(
                context,
                GameSnapshot.TurnPhase.TRADE_BUILD,
                60,
                false,
                true);

        GameEngine restored = GameSaveService.restore(snapshot);

        assertEquals(snapshot.mapConfig().harbors().size(), restored.getConcreteBoard().getHarbors().size());
        for (int i = 0; i < snapshot.mapConfig().harbors().size(); i++) {
            GameSnapshot.HarborConfig config = snapshot.mapConfig().harbors().get(i);
            var restoredHarbor = restored.getConcreteBoard().getHarbors().get(i);
            assertEquals(config.type(), restoredHarbor.getType());
            assertEquals(config.vertexId0(),
                    org.bananarepublic.core.board.DefaultBoard.vertexPosToId(restoredHarbor.getV0()));
            assertEquals(config.vertexId1(),
                    org.bananarepublic.core.board.DefaultBoard.vertexPosToId(restoredHarbor.getV1()));
        }
    }

    /**
     * Plugin card save ids restore when the jar and class are available.
     *
     * @throws Exception if the test plugin cannot be compiled
     */
    @Test
    void pluginDevelopmentCardRestoresWhenJarExists() throws Exception {
        Path pluginDir = tempDir.resolve("plugins");
        Files.createDirectories(pluginDir);
        Path jar = createTestCardPluginJar(pluginDir, "codex-test-card.jar", "testplugins.SaveCard");
        String oldPluginDir = System.getProperty(PluginRegistry.PLUGIN_DIR_PROPERTY);
        System.setProperty(PluginRegistry.PLUGIN_DIR_PROPERTY, pluginDir.toString());
        try {
            GameSnapshot snapshot = snapshotWithDeck(Map.of("plugin:" + jar.getFileName() + ":testplugins.SaveCard", 1));

            GameEngine restored = GameSaveService.restore(snapshot);

            assertEquals(1, restored.getDevelopmentCardDeck().size());
            assertEquals("Save Card", restored.getDevelopmentCardDeck().getFirst().getCardName());
            // Windows cannot delete the temporary jar while its class loader is open
            var card = (org.bananarepublic.core.card.PluginDevelopmentCard) restored.getDevelopmentCardDeck().getFirst();
            ((java.net.URLClassLoader) card.getDelegate().getClass().getClassLoader()).close();
        } finally {
            restoreSystemProperty(PluginRegistry.PLUGIN_DIR_PROPERTY, oldPluginDir);
        }
    }

    /**
     * Plugin card save ids fail clearly when the jar is unavailable.
     */
    @Test
    void pluginDevelopmentCardRestoreFailsClearlyWhenJarMissing() {
        GameSnapshot snapshot = snapshotWithDeck(Map.of("plugin:missing-card.jar:testplugins.MissingCard", 1));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> GameSaveService.restore(snapshot));

        assertTrue(thrown.getMessage().contains("Required card plugin jar is missing"));
    }

    /**
     * Export repository example save.
     *
     * @throws Exception if an error occurs
     */
    @Test
    void exportRepositoryExampleSave() throws Exception {
        if (!"true".equals(System.getProperty("export.example"))) {
            return;
        }
        GameEngine context = GameEngineFactory.create(new TestGameSetup());
        GameSnapshot snapshot = GameSnapshotCapture.capture(
                context,
                GameSnapshot.TurnPhase.TRADE_BUILD,
                72,
                false,
                true);
        Path out = Path.of("..", "saves", "example-game-v1.json").normalize();
        Files.writeString(out, GameSnapshotJsonWriter.toJson(snapshot), StandardCharsets.UTF_8);
    }

    /**
     * Save and load slot.
     *
     * @throws Exception if an error occurs
     */
    @Test
    void saveAndLoadSlot() throws Exception {
        System.setProperty(SavePaths.SAVES_DIR_PROPERTY, tempDir.toString());

        GameEngine context = GameEngineFactory.create(new TestGameSetup());
        GameSaveService.saveGameToSlot(
                0, context, GameSnapshot.TurnPhase.TRADE_BUILD, 45, false, true);

        GameEngine restored = GameSaveService.loadGameFromSlot(0);
        assertEquals(2, restored.getAllPlayers().size());
        assertNotNull(restored.getConcreteBoard().getPurpleNimonPosition());
    }

    /**
     * Builds a snapshot with a specific development deck.
     *
     * @param deckRemaining deck counts by save id
     * @return snapshot
     */
    private GameSnapshot snapshotWithDeck(Map<String, Integer> deckRemaining) {
        GameEngine context = GameEngineFactory.create(new TestGameSetup());
        GameSnapshot base = GameSnapshotCapture.capture(
                context,
                GameSnapshot.TurnPhase.TRADE_BUILD,
                60,
                false,
                true);
        return new GameSnapshot(
                base.version(),
                base.timestamp(),
                base.mapConfig(),
                base.players(),
                base.placements(),
                base.specialAwards(),
                base.turn(),
                emptyBank(),
                deckRemaining,
                base.meta());
    }

    /**
     * Returns an empty bank map for restore tests that do not need resources.
     *
     * @return bank map
     */
    private Map<ResourceType, Integer> emptyBank() {
        Map<ResourceType, Integer> bank = new EnumMap<>(ResourceType.class);
        for (ResourceType type : ResourceType.values()) {
            bank.put(type, 0);
        }
        return bank;
    }

    /**
     * Creates a tiny development-card plugin jar for restore tests.
     *
     * @param pluginDir directory to write the jar to
     * @param jarName   jar file name
     * @param className fully qualified plugin class name
     * @return plugin jar path
     * @throws IOException if writing files fails
     */
    private Path createTestCardPluginJar(Path pluginDir, String jarName, String className) throws IOException {
        Path sourceRoot = tempDir.resolve("plugin-src");
        Path classRoot = tempDir.resolve("plugin-classes");
        Path source = sourceRoot.resolve("testplugins").resolve("SaveCard.java");
        Files.createDirectories(source.getParent());
        Files.createDirectories(classRoot);
        Files.writeString(source, """
                package testplugins;

                import org.bananarepublic.api.domain.DevelopmentCard;
                import org.bananarepublic.api.domain.Player;
                import org.bananarepublic.api.plugin.card.CardEffectScope;

                public class SaveCard implements DevelopmentCard {
                    public String getCardName() {
                        return "Save Card";
                    }

                    public String getDescription() {
                        return "Used by save tests.";
                    }

                    public void applyEffect(CardEffectScope scope, Player target) {
                    }
                }
                """, StandardCharsets.UTF_8);

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(compiler);
        int result = compiler.run(
                null,
                null,
                null,
                "-classpath",
                System.getProperty("java.class.path"),
                "-d",
                classRoot.toString(),
                source.toString());
        assertEquals(0, result);

        Path jar = pluginDir.resolve(jarName);
        try (JarOutputStream out = new JarOutputStream(Files.newOutputStream(jar))) {
            out.putNextEntry(new JarEntry(className.replace('.', '/') + ".class"));
            Files.copy(classRoot.resolve("testplugins").resolve("SaveCard.class"), out);
            out.closeEntry();
        }
        return jar;
    }

    /**
     * Restores or clears a system property.
     *
     * @param name     property name
     * @param oldValue previous value
     */
    private void restoreSystemProperty(String name, String oldValue) {
        if (oldValue == null) {
            System.clearProperty(name);
        } else {
            System.setProperty(name, oldValue);
        }
    }

    /**
     * TestGameSetup represents the Test game setup class.
     */
    private static final class TestGameSetup implements GameSetup {
        /**
         * Setup players.
         *
         * @param board the board
         * @return the setup players value
         */
        @Override
        public List<Player> setupPlayers(Board board) {
            return List.of(
                    new DefaultPlayer(0, "Alice", "#C0392B", board),
                    new DefaultPlayer(1, "Bob", "#2980B9", board));
        }

        /**
         * Setup board generator.
         *
         * @return the setup board generator value
         */
        @Override
        public BoardGenerator setupBoardGenerator() {
            return new DefaultBoardGenerator(42L);
        }

        /**
         * Setup development cards.
         *
         * @return the setup development cards value
         */
        @Override
        public List<DevelopmentCard> setupDevelopmentCards() {
            List<DevelopmentCard> deck = new ArrayList<>();
            for (int i = 0; i < 14; i++) {
                deck.add(StandardDevCard.KNIGHT);
            }
            for (int i = 0; i < 6; i++) {
                deck.add(StandardDevCard.PROGRESS);
            }
            for (int i = 0; i < 5; i++) {
                deck.add(StandardDevCard.VICTORY_POINT);
            }
            return deck;
        }
    }
}
