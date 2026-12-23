package org.bananarepublic.ui.controller.screen;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.app.AppSession;
import org.bananarepublic.core.card.RoadBuildingCard;
import org.bananarepublic.core.engine.GameEngine;
import org.bananarepublic.core.engine.GameEngineFactory;
import org.bananarepublic.core.setup.DefaultGameSetup;
import org.bananarepublic.ui.viewmodel.BoardInteractionMode;
import org.bananarepublic.ui.viewmodel.GameViewModel;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.FutureTask;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * GameControllerTest represents the Game controller test class.
 */
class GameControllerTest {

    private StackPane root;

    /**
     * The next player starts with a clean screen, and a 7 is seen even when the
     * second die repeats.
     */
    @Test
    void nextPlayerInheritsNothingAndSevenIsAlwaysSeen() throws Exception {
        GameViewModel vm = openGame();

        onFx(() -> vm.rollDice(2, 4));
        onFx(() -> {
            press("tradeBtn");
            vm.enterBuildRoadMode();
        });
        assertNotNull(root.lookup("#tradeBankBtn"));

        // The turn timer runs the same action when the time is up
        onFx(vm::endTurn);
        assertNull(root.lookup("#tradeBankBtn"));
        assertEquals(BoardInteractionMode.IDLE, vm.interactionModeProperty().get());

        onFx(() -> press("readyBtn"));
        onFx(() -> vm.rollDice(3, 4));
        assertNotNull(root.lookup("#okButton"), "The purple Nimon popup should open");
    }

    /**
     * The Road Building card places two roads for free, one after the other.
     */
    @Test
    void roadBuildingCardPlacesTwoFreeRoads() throws Exception {
        GameViewModel vm = openGame();
        GameEngine game = vm.getEngine();
        Player player = game.getCurrentPlayer();
        player.addCard(RoadBuildingCard.INSTANCE);
        int roads = player.numRoads();
        int resources = player.getTotalResourceCount();

        playRoadBuilding();
        for (int placed = 1; placed <= 2; placed++) {
            assertEquals(BoardInteractionMode.PLACING_ROAD_FREE, vm.interactionModeProperty().get());
            assertEquals(game.getValidRoadPlacements(player).size(), highlightedRoads().size());
            onFx(() -> highlightedRoads().getFirst().getOnMouseClicked().handle(null));
            assertEquals(roads - placed, player.numRoads());
        }
        assertEquals(BoardInteractionMode.IDLE, vm.interactionModeProperty().get());
        assertEquals(0, highlightedRoads().size());
        assertEquals(resources, player.getTotalResourceCount());
        assertEquals(0, player.getCards().size());
    }

    /**
     * With one road piece left, the card ends after one road.
     */
    @Test
    void roadBuildingCardStopsWhenNoRoadPieceIsLeft() throws Exception {
        GameViewModel vm = openGame();
        GameEngine game = vm.getEngine();
        Player player = game.getCurrentPlayer();
        while (player.numRoads() > 1) {
            game.buildRoad(player, game.getConcreteBoard(), game.getValidRoadPlacements(player).iterator().next(),
                    game.getBank(), false);
        }
        player.addCard(RoadBuildingCard.INSTANCE);

        playRoadBuilding();
        onFx(() -> highlightedRoads().getFirst().getOnMouseClicked().handle(null));

        assertEquals(0, player.numRoads());
        assertEquals(BoardInteractionMode.IDLE, vm.interactionModeProperty().get());
    }

    private void playRoadBuilding() throws Exception {
        onFx(() -> root.lookup("#devCardHandPane").getOnMouseClicked().handle(null));
        // The cards are inside a scroll pane, which adds its content when it is drawn
        onFx(() -> {
            root.applyCss();
            root.layout();
        });
        onFx(() -> root.lookupAll(".button").stream().map(Button.class::cast)
                .filter(button -> "PLAY".equals(button.getText())).findFirst().orElseThrow().fire());
        onFx(() -> press("okButton"));
    }

    private List<Line> highlightedRoads() {
        return root.lookupAll("Line").stream().map(Line.class::cast)
                .filter(line -> Color.web("#00BFA5", 0.7).equals(line.getStroke())).toList();
    }

    /**
     * Opens the game screen for two players who finished the setup phase.
     */
    private GameViewModel openGame() throws Exception {
        GameEngine game = GameEngineFactory.create(new DefaultGameSetup(List.of(
                new DefaultGameSetup.PlayerConfig(0, "Kebin", "#C0392B", "Human"),
                new DefaultGameSetup.PlayerConfig(1, "Gro", "#2980B9", "Human")), 42L));
        while (game.isSetupPhase()) {
            Player player = game.getCurrentPlayer();
            game.buildWatchTower(player, game.getConcreteBoard(),
                    game.getValidPostPlacements(player).iterator().next(), game.getBank());
            game.buildRoad(player, game.getConcreteBoard(),
                    game.getValidRoadPlacements(player).iterator().next(), game.getBank());
        }
        GameViewModel vm = new GameViewModel(game);
        AppSession.getInstance().setGameViewModel(vm);
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException e) {
            // Already started
        }
        onFx(() -> {
            root = FXMLLoader.load(getClass().getResource("/fxml/GameView.fxml"));
            new Scene(root);
        });
        return vm;
    }

    private void press(String id) {
        ((Button) root.lookup("#" + id)).fire();
    }

    private interface Step {
        void run() throws Exception;
    }

    /**
     * Runs a step on the JavaFX thread and waits for the updates it queued.
     */
    private static void onFx(Step step) throws Exception {
        FutureTask<Void> task = new FutureTask<>(() -> {
            step.run();
            return null;
        });
        Platform.runLater(task);
        task.get();
        FutureTask<Void> queued = new FutureTask<>(() -> null);
        Platform.runLater(queued);
        queued.get();
    }
}
