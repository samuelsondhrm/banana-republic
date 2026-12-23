package org.bananarepublic.ui.controller.screen;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.app.AppSession;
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
