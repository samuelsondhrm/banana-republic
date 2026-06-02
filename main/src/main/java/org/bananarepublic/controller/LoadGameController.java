package org.bananarepublic.controller;

import java.io.IOException;

import org.bananarepublic.core.game.GameContext;
import org.bananarepublic.data.GameSaveService;
import org.bananarepublic.data.GameSnapshot;
import org.bananarepublic.data.GameSnapshotRestore;
import org.bananarepublic.data.SavePaths;
import org.bananarepublic.view.SceneRouter;
import org.bananarepublic.viewmodel.GameViewModel;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

/**
 * Controller for the LoadGame pre-game screen.
 */
public class LoadGameController extends BaseController {

    @FXML
    private Button backBtn;

    @FXML
    private void handleLoadSave1() {
        playClickSfx();
        showLoadConfirmation(0);
    }

    @FXML
    private void handleLoadSave2() {
        playClickSfx();
        showLoadConfirmation(1);
    }

    private void showLoadConfirmation(int slotIndex) {
        try {
            if (!GameSaveService.slotExists(slotIndex)) {
                System.err.println("No save in slot " + slotIndex + " at " + SavePaths.slotFile(slotIndex));
                return;
            }

            StackPane root = (StackPane) backBtn.getScene().getRoot();
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/popups/ConfirmationPopup.fxml"));
            Parent popup = loader.load();

            ConfirmationPopupController controller = loader.getController();
            controller.init(
                    "Are you sure you want to load\nslot " + slotIndex + "?",
                    () -> {
                        try {

                            GameSnapshot snapshot = GameSaveService.loadFromSlot(slotIndex);
                            GameContext context = GameSnapshotRestore.restore(snapshot);

                            // TODO: The constructor GameViewModel(GameContext, GameSnapshot.Turn) is
                            // undefined

                            // GameViewModel gvm = new GameViewModel(context, snapshot.turn());
                            GameViewModel gvm = new GameViewModel(context);

                            AppSession.getInstance().setGameViewModel(gvm);
                            SceneRouter.getInstance().navigateTo(SceneRouter.Screen.GAME);
                        } catch (Exception e) {
                            System.err.println("Load failed: " + e.getMessage());
                            e.printStackTrace();
                        }
                    });

            root.getChildren().add(popup);
        } catch (IOException e) {
            System.err.println("LoadGameController: Error loading confirmation popup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        playClickSfx();
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.MAIN_MENU);
    }
}
