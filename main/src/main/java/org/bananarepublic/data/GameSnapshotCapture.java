package org.bananarepublic.data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.ResourceType;
import org.bananarepublic.api.model.Structure;
import org.bananarepublic.core.board.ConcreteBoard;
import org.bananarepublic.core.game.GameContext;
import org.bananarepublic.core.model.ConcreteBank;
import org.bananarepublic.core.model.SpecialCard;
import org.bananarepublic.core.model.StandardDevCard;

/**
 * Builds a {@link GameSnapshot} from a live {@link GameContext}.
 */
public final class GameSnapshotCapture {

    private GameSnapshotCapture() {
    }

    /**
     * Captures the full game state for persistence.
     *
     * @param context               live game engine
     * @param phase                 UI / flow phase to store
     * @param timerSecondsLeft      trade/build timer seconds remaining
     * @param devCardBoughtThisTurn whether a dev card was bought this turn
     * @param robberPhaseComplete   whether robber resolution finished
     * @return immutable snapshot
     */
    public static GameSnapshot capture(
            GameContext context,
            GameSnapshot.TurnPhase phase,
            int timerSecondsLeft,
            boolean devCardBoughtThisTurn,
            boolean robberPhaseComplete) {
        ConcreteBoard board = context.getConcreteBoard();
        GameSnapshot.MapConfig mapConfig = captureMap(board);
        List<GameSnapshot.Player> players = capturePlayers(context);
        GameSnapshot.Placements placements = capturePlacements(board);
        GameSnapshot.SpecialAwards awards = captureAwards(context);
        GameSnapshot.Turn turn = captureTurn(context, phase, timerSecondsLeft, devCardBoughtThisTurn,
                robberPhaseComplete);
        Map<ResourceType, Integer> bank = captureBank(context);
        Map<String, Integer> deck = captureDeck(context);
        GameSnapshot.Meta meta = new GameSnapshot.Meta("standard", "MID_TURN");

        return new GameSnapshot(
                GameSnapshot.CURRENT_FORMAT_VERSION,
                Instant.now().toString(),
                mapConfig,
                players,
                placements,
                awards,
                turn,
                bank,
                deck,
                meta);
    }

    private static GameSnapshot.MapConfig captureMap(ConcreteBoard board) {
        List<GameSnapshot.Tile> tiles = new ArrayList<>();
        for (Tile tile : board.getTiles()) {
            Hex hex = tile.coordinate();
            String key = hex.q() + "," + hex.r();
            tiles.add(new GameSnapshot.Tile(key, tile.type(), tile.number()));
        }
        Hex robber = board.getPurpleNimonPosition();
        String robberKey = robber == null ? "0,0" : robber.q() + "," + robber.r();
        return new GameSnapshot.MapConfig(tiles, robberKey, List.of());
    }

    private static List<GameSnapshot.Player> capturePlayers(GameContext context) {
        List<GameSnapshot.Player> result = new ArrayList<>();
        int activeIndex = context.getCurrentPlayerIndex();
        int index = 0;
        for (Player player : context.getAllPlayers()) {
            Map<ResourceType, Integer> resources = new EnumMap<>(ResourceType.class);
            for (ResourceType type : ResourceType.values()) {
                resources.put(type, player.getResourceCount(type));
            }
            result.add(new GameSnapshot.Player(
                    player.getId(),
                    player.getName(),
                    player.getColor(),
                    resources,
                    captureDevCards(player),
                    player.numRoads(),
                    player.numPosts(),
                    player.numLabs(),
                    player.getArmyCount(),
                    player.getSecretPoints(),
                    index == activeIndex));
            index++;
        }
        return result;
    }

    private static Map<String, Integer> captureDevCards(Player player) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (DevelopmentCard card : player.getCards()) {
            String id;
            if (card instanceof SpecialCard sc) {
                id = sc.getType().name();
            } else if (card instanceof StandardDevCard std) {
                id = std.toSaveId();
            } else {
                id = card.getClass().getSimpleName();
            }
            counts.merge(id, 1, Integer::sum);
        }
        return counts;
    }

    private static GameSnapshot.Placements capturePlacements(ConcreteBoard board) {
        List<GameSnapshot.Structure> structures = new ArrayList<>();
        List<GameSnapshot.Road> roads = new ArrayList<>();

        for (Vertex vertex : board.getVertices()) {
            if (vertex.getStructure() != null) {
                Structure structure = vertex.getStructure();
                structures.add(new GameSnapshot.Structure(
                        ConcreteBoard.vertexPosToId(vertex.position()),
                        structure.getOwner().getId(),
                        structure.getType()));
            }
        }

        for (Edge edge : board.getEdges()) {
            if (edge.hasRoad()) {
                roads.add(new GameSnapshot.Road(
                        ConcreteBoard.edgePosToId(edge.position()),
                        edge.getRoadOwner().getId()));
            }
        }

        return new GameSnapshot.Placements(structures, roads);
    }

    private static GameSnapshot.SpecialAwards captureAwards(GameContext context) {
        Integer longest = context.getLongestRoadHolder().map(Player::getId).orElse(null);
        Integer largest = context.getLargestArmyHolder().map(Player::getId).orElse(null);
        return new GameSnapshot.SpecialAwards(longest, largest);
    }

    private static GameSnapshot.Turn captureTurn(
            GameContext context,
            GameSnapshot.TurnPhase phase,
            int timerSecondsLeft,
            boolean devCardBoughtThisTurn,
            boolean robberPhaseComplete) {
        var dice = context.getDiceResult();
        return new GameSnapshot.Turn(
                context.getCurrentPlayerIndex(),
                phase,
                timerSecondsLeft,
                new GameSnapshot.Dice(dice.d1(), dice.d2()),
                devCardBoughtThisTurn,
                robberPhaseComplete);
    }

    private static Map<ResourceType, Integer> captureBank(GameContext context) {
        Map<ResourceType, Integer> bank = new EnumMap<>(ResourceType.class);
        if (context.getBank() instanceof ConcreteBank concreteBank) {
            for (ResourceType type : ResourceType.values()) {
                bank.put(type, concreteBank.getAvailableSupply(type));
            }
        } else {
            for (ResourceType type : ResourceType.values()) {
                bank.put(type, context.getBank().getResourceCount(type));
            }
        }
        return bank;
    }

    private static Map<String, Integer> captureDeck(GameContext context) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (DevelopmentCard card : context.getDevelopmentCardDeck()) {
            String id;
            if (card instanceof StandardDevCard std) {
                id = std.toSaveId();
            } else {
                id = card.getClass().getSimpleName();
            }
            counts.merge(id, 1, Integer::sum);
        }
        return counts;
    }
}
