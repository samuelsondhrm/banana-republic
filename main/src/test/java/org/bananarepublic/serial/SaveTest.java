package org.bananarepublic.serial;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.BoardGenerator;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.GameSetup;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.core.board.DefaultBoardGenerator;
import org.bananarepublic.core.engine.GameEngine;
import org.bananarepublic.core.engine.GameEngineFactory;
import org.bananarepublic.core.player.DefaultPlayer;
import org.bananarepublic.serial.json.GameSnapshotJsonMapper;
import org.bananarepublic.serial.json.GameSnapshotJsonWriter;
import org.bananarepublic.serial.save.GameSaveService;
import org.bananarepublic.serial.save.SavePaths;
import org.bananarepublic.serial.snapshot.GameSnapshot;
import org.bananarepublic.serial.snapshot.GameSnapshotCapture;
import org.bananarepublic.core.card.StandardDevCard;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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
