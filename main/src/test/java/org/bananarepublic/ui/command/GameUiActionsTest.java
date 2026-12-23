package org.bananarepublic.ui.command;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.BoardGenerator;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.GameSetup;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.core.board.DefaultBoard;
import org.bananarepublic.core.board.DefaultBoardGenerator;
import org.bananarepublic.core.engine.GameEngine;
import org.bananarepublic.core.engine.GameEngineFactory;
import org.bananarepublic.core.player.DefaultPlayer;
import org.bananarepublic.ui.viewmodel.GameViewModel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * GameUiActionsTest represents the Game ui actions test class.
 */
class GameUiActionsTest {

    /**
     * After setup, the board only offers spots that the engine accepts.
     */
    @Test
    void offersOnlyConnectedPlacementsAfterSetup() {
        GameEngine game = GameEngineFactory.create(new GameSetup() {
            @Override
            public List<Player> setupPlayers(Board board) {
                return List.of(new DefaultPlayer(0, "P0", "#000000", board),
                        new DefaultPlayer(1, "P1", "#ffffff", board));
            }

            @Override
            public BoardGenerator setupBoardGenerator() {
                return new DefaultBoardGenerator(42L);
            }

            @Override
            public List<DevelopmentCard> setupDevelopmentCards() {
                return List.of();
            }
        });
        DefaultBoard board = game.getConcreteBoard();
        while (game.isSetupPhase()) {
            Player player = game.getCurrentPlayer();
            Vertex post = game.getValidPostPlacements(player).iterator().next();
            game.buildWatchTower(player, board, post, game.getBank());
            Edge road = game.getValidRoadPlacements(player).iterator().next();
            game.buildRoad(player, board, road, game.getBank());
        }
        GameViewModel vm = new GameViewModel(game);
        Player player = game.getCurrentPlayer();

        List<Edge> roads = board.getEdges().stream().filter(vm::canPlaceRoadAt).toList();
        List<Vertex> posts = board.getVertices().stream().filter(vm::canPlacePostAt).toList();

        assertFalse(roads.isEmpty());
        assertEquals(List.copyOf(game.getValidRoadPlacements(player)), roads);
        assertEquals(List.copyOf(game.getValidPostPlacements(player)), posts);
    }
}
