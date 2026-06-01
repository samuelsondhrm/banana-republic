package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import org.bananarepublic.data.GameSnapshot;
import org.bananarepublic.data.GameSnapshotLoader;
import org.bananarepublic.view.SceneRouter;
import org.bananarepublic.viewmodel.GameViewModel;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Controller for the LoadGame pre-game screen.
 * Safely manages save loading via confirmation popups.
 */
public class LoadGameController {

    @FXML
    private Button backBtn;

    private void playClickSfx() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
    }

    @FXML
    private void handleLoadSave1() {
        playClickSfx();
        showLoadConfirmation("slot_0.json");
    }

    @FXML
    private void handleLoadSave2() {
        playClickSfx();
        showLoadConfirmation("slot_1.json");
    }

    private void showLoadConfirmation(String fileName) {
        try {
            // Check if save file exists
            Path savePath = GameSnapshotLoader.resolveSaveFile(fileName);
            if (!java.nio.file.Files.exists(savePath)) {
                System.err.println("Save file not found: " + savePath);
                return;
            }

            StackPane root = (StackPane) backBtn.getScene().getRoot();
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/popups/ConfirmationPopup.fxml")
            );
            Parent popup = loader.load();

            ConfirmationPopupController controller = loader.getController();
            controller.init(
                "Are you sure you want to load\n" + fileName + "?",
                () -> {
                    try {
                        GameSnapshot snapshot = GameSnapshotLoader.load(savePath);
                        
                        // Create GameViewModel and seed display data
                        GameViewModel gvm = new GameViewModel(); // dummy mode for now
                        seedViewModelFromSnapshot(gvm, snapshot);
                        GameContext.getInstance().setGameViewModel(gvm);
                        
                        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.GAME);
                    } catch (Exception e) {
                        System.err.println("Load failed: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            );

            root.getChildren().add(popup);
        } catch (IOException e) {
            System.err.println("LoadGameController: Error loading confirmation popup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void seedViewModelFromSnapshot(GameViewModel gvm, GameSnapshot snapshot) {
        // Log snapshot loading
        int currentIdx = snapshot.turn().currentPlayerIndex();
        GameSnapshot.Player activePlayer = snapshot.players().get(currentIdx);
        
        gvm.getLogbookViewModel().addEntry("Game loaded from save");
        gvm.getLogbookViewModel().addEntry("Active player: " + activePlayer.name());
        gvm.getLogbookViewModel().addEntry("Turn phase: " + snapshot.turn().phase().name());
        gvm.getLogbookViewModel().addEntry("Last dice: " + snapshot.turn().lastDice().d1() + " + " + snapshot.turn().lastDice().d2());
        
        // TODO: Uncomment when Core supports Game.restore(snapshot)
        // gvm.restoreFromSnapshot(snapshot);
    }

    @FXML
    private void handleBack() {
        playClickSfx();
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.MAIN_MENU);
    }
}
