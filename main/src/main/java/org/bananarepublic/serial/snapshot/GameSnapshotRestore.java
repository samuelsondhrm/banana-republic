package org.bananarepublic.serial.snapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.DiceResult;
import org.bananarepublic.api.domain.Harbor;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.domain.Structure;
import org.bananarepublic.core.board.DefaultBoard;
import org.bananarepublic.core.engine.GameEngine;
import org.bananarepublic.core.engine.GameEngineFactory;
import org.bananarepublic.core.player.DefaultBank;
import org.bananarepublic.core.player.DefaultPlayer;
import org.bananarepublic.serial.save.SaveIdNormalizer;
import org.bananarepublic.core.card.SpecialCard;
import org.bananarepublic.core.card.StandardDevCard;

/**
 * Rebuilds a live {@link GameEngine} from a {@link GameSnapshot}.
 */
public final class GameSnapshotRestore {

    /**
     * Constructs a new GameSnapshotRestore.
     */
    private GameSnapshotRestore() {
    }

    /**
     * Creates game state that matches the given snapshot.
     *
     * @param snapshot parsed save data
     * @return restored game engine
     */
    public static GameEngine restore(GameSnapshot snapshot) {
        long harborSeed = snapshot.meta() != null ? snapshot.meta().mapGeneratorId().hashCode() : 42L;
        SnapshotBoardGenerator generator = new SnapshotBoardGenerator(snapshot.mapConfig(), harborSeed);
        DefaultBoard board = new DefaultBoard(generator);

        Hex robberHex = SnapshotBoardGenerator.parseTileKey(snapshot.mapConfig().robberTileKey());
        board.setRobberTile(robberHex);

        Map<Integer, DefaultPlayer> playersById = new HashMap<>();
        List<Player> players = new ArrayList<>();
        for (GameSnapshot.Player snapPlayer : snapshot.players()) {
            DefaultPlayer player = new DefaultPlayer(
                    snapPlayer.id(),
                    snapPlayer.name(),
                    snapPlayer.colorId(),
                    board);
            for (Map.Entry<ResourceType, Integer> entry : snapPlayer.resources().entrySet()) {
                if (entry.getValue() > 0) {
                    player.addResource(entry.getKey(), entry.getValue());
                }
            }
            for (int i = 0; i < snapPlayer.playedKnights(); i++) {
                player.addArmyCount();
            }
            applyDevCardsInHand(player, snapPlayer.devCardsInHand());
            player.setActive(snapPlayer.isActive());
            players.add(player);
            playersById.put(snapPlayer.id(), player);
        }

        applyPlacements(board, snapshot.placements(), playersById);

        DefaultBank bank = new DefaultBank();
        bank.replaceSupply(snapshot.bank());

        List<DevelopmentCard> deck = buildDeck(snapshot.deckRemaining());

        GameEngine engine = GameEngineFactory.restore(board, players, bank, deck);

        GameSnapshot.Turn turn = snapshot.turn();
        boolean gameOverPhase = turn.phase() == GameSnapshot.TurnPhase.GAME_OVER;
        engine.restoreTurnState(
                turn.currentPlayerIndex(),
                new DiceResult(turn.lastDice().d1(), turn.lastDice().d2()),
                gameOverPhase);

        GameSnapshot.SpecialAwards awards = snapshot.specialAwards();
        Player longest = awards.longestRoadHolderId() == null
                ? null
                : playersById.get(awards.longestRoadHolderId());
        Player largest = awards.largestArmyHolderId() == null
                ? null
                : playersById.get(awards.largestArmyHolderId());
        engine.restoreAwardHolders(longest, largest);
        return engine;
    }

    /**
     * Apply dev cards in hand.
     *
     * @param player the player
     * @param devCards the dev cards
     */
    private static void applyDevCardsInHand(DefaultPlayer player, Map<String, Integer> devCards) {
        for (Map.Entry<String, Integer> entry : devCards.entrySet()) {
            int count = entry.getValue();
            if (count <= 0) {
                continue;
            }
            if (SpecialCard.Type.LONGEST_ROAD.name().equals(entry.getKey())
                    || "JALUR_TERPANJANG".equals(entry.getKey())) {
                for (int i = 0; i < count; i++) {
                    player.addCard(new SpecialCard(SpecialCard.Type.LONGEST_ROAD));
                }
                continue;
            }
            if (SpecialCard.Type.LARGEST_ARMY.name().equals(entry.getKey())
                    || "PASUKAN_TERBESAR".equals(entry.getKey())) {
                for (int i = 0; i < count; i++) {
                    player.addCard(new SpecialCard(SpecialCard.Type.LARGEST_ARMY));
                }
                continue;
            }
            StandardDevCard card = StandardDevCard.fromSaveId(entry.getKey());
            if (card == null) {
                continue;
            }
            for (int i = 0; i < count; i++) {
                player.addCard(card);
            }
        }
    }

    /**
     * Apply placements.
     *
     * @param board the board
     * @param placements the placements
     * @param playersById the players by id
     */
    private static void applyPlacements(
            DefaultBoard board,
            GameSnapshot.Placements placements,
            Map<Integer, DefaultPlayer> playersById) {
        for (GameSnapshot.Structure structure : placements.structures()) {
            Vertex vertex = board.getVertexById(SaveIdNormalizer.vertexId(structure.vertexId()));
            if (vertex == null) {
                throw new IllegalStateException("Unknown vertex: " + structure.vertexId());
            }
            Player owner = playersById.get(structure.ownerId());
            if (owner == null) {
                throw new IllegalStateException("Unknown owner id: " + structure.ownerId());
            }
            Harbor harbor = board.getHarbors().stream()
                    .filter(h -> h.getV0().equals(vertex.position()) || h.getV1().equals(vertex.position()))
                    .findFirst()
                    .orElse(null);
            Structure built = new Structure(structure.type(), owner, harbor);
            vertex.setStructure(built);
            owner.addStructure(built);
        }

        for (GameSnapshot.Road road : placements.roads()) {
            Edge edge = board.getEdgeById(SaveIdNormalizer.edgeId(road.edgeId()));
            if (edge == null) {
                throw new IllegalStateException("Unknown edge: " + road.edgeId());
            }
            Player owner = playersById.get(road.ownerId());
            if (owner == null) {
                throw new IllegalStateException("Unknown road owner: " + road.ownerId());
            }
            edge.setRoad(owner);
            owner.addRoad(edge);
        }
    }

    /**
     * Build deck.
     *
     * @param deckRemaining the deck remaining
     * @return the build deck value
     */
    private static List<DevelopmentCard> buildDeck(Map<String, Integer> deckRemaining) {
        List<DevelopmentCard> deck = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : deckRemaining.entrySet()) {
            StandardDevCard card = StandardDevCard.fromSaveId(entry.getKey());
            if (card == null) {
                continue;
            }
            for (int i = 0; i < entry.getValue(); i++) {
                deck.add(card);
            }
        }
        return deck;
    }
}
