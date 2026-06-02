package org.bananarepublic.data;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.BoardGenerator;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.GameSetup;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.core.board.DefaultBoardGenerator;
import org.bananarepublic.core.game.GameContext;
import org.bananarepublic.core.model.ConcretePlayer;
import org.bananarepublic.core.model.StandardDevCard;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GameSaveRoundTripTest {

    @TempDir
    Path tempDir;

    @Test
    void jsonRoundTripPreservesPlayerCount() throws Exception {
        System.setProperty(SavePaths.SAVES_DIR_PROPERTY, tempDir.toString());

        GameContext context = new GameContext(new TestGameSetup());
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

    @Test
    void exportRepositoryExampleSave() throws Exception {
        if (!"true".equals(System.getProperty("export.example"))) {
            return;
        }
        GameContext context = new GameContext(new TestGameSetup());
        GameSnapshot snapshot = GameSnapshotCapture.capture(
                context,
                GameSnapshot.TurnPhase.TRADE_BUILD,
                72,
                false,
                true);
        Path out = Path.of("..", "saves", "example-game-v1.json").normalize();
        Files.writeString(out, GameSnapshotJsonWriter.toJson(snapshot), StandardCharsets.UTF_8);
    }

    @Test
    void saveAndLoadSlot() throws Exception {
        System.setProperty(SavePaths.SAVES_DIR_PROPERTY, tempDir.toString());

        GameContext context = new GameContext(new TestGameSetup());
        GameSaveService.saveGameToSlot(
                0, context, GameSnapshot.TurnPhase.TRADE_BUILD, 45, false, true);

        GameContext restored = GameSaveService.loadGameFromSlot(0);
        assertEquals(2, restored.getAllPlayers().size());
        assertNotNull(restored.getConcreteBoard().getPurpleNimonPosition());
    }

    private static final class TestGameSetup implements GameSetup {
        @Override
        public List<Player> setupPlayers(Board board) {
            return List.of(
                    new ConcretePlayer(0, "Alice", "#C0392B", board),
                    new ConcretePlayer(1, "Bob", "#2980B9", board));
        }

        @Override
        public BoardGenerator setupBoardGenerator() {
            return new DefaultBoardGenerator(42L);
        }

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
