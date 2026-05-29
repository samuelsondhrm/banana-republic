package org.bananarepublic.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Popup;
import org.bananarepublic.view.SceneRouter;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class PlayerSettingsController {

    @FXML private HBox row1, row2, row3, row4;
    @FXML private Circle color1, color2, color3, color4;
    @FXML private TextField name1, name2, name3, name4;
    @FXML private ComboBox<String> type1, type2, type3, type4;
    @FXML private Button continueBtn;

    private Popup colorPickerPopup;
    private ColorPickerOverlayController colorPickerController;
    private Circle activeCircle;

    @FXML
    public void initialize() {
        int playerCount = GameSetupContext.getInstance().getPlayerCount();

        ObservableList<String> types = FXCollections.observableArrayList("Human");
        types.addAll(ManagePluginsController.dummyPlugins);

        ComboBox<String>[] typeBoxes = new ComboBox[]{type1, type2, type3, type4};
        for (ComboBox<String> cb : typeBoxes) {
            cb.setItems(types);
            cb.getSelectionModel().selectFirst();
        }

        color1.setFill(Color.web("#C0392B"));
        color2.setFill(Color.web("#2980B9"));
        color3.setFill(Color.web("#E67E22"));
        color4.setFill(Color.web("#27AE60"));

        if (playerCount == 3) {
            row4.setVisible(false);
            row4.setManaged(false);
        }

        TextField[] nameFields = new TextField[]{name1, name2, name3, name4};
        for (TextField tf : nameFields) {
            tf.textProperty().addListener((obs, oldV, newV) -> validateForm());
        }

        validateForm();
        setupPopup();
    }

    private void setupPopup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/screens/ColorPickerOverlay.fxml"));
            Parent overlay = loader.load();
            colorPickerController = loader.getController();

            colorPickerPopup = new Popup();
            colorPickerPopup.getContent().add(overlay);
            colorPickerPopup.setAutoHide(true);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void validateForm() {
        int playerCount = GameSetupContext.getInstance().getPlayerCount();
        boolean valid = !name1.getText().trim().isEmpty() &&
                        !name2.getText().trim().isEmpty() &&
                        !name3.getText().trim().isEmpty();
        
        if (playerCount == 4) {
            valid = valid && !name4.getText().trim().isEmpty();
        }
        
        continueBtn.setDisable(!valid);
    }

    private Set<Color> getUsedColors() {
        Set<Color> used = new HashSet<>();
        used.add((Color) color1.getFill());
        used.add((Color) color2.getFill());
        used.add((Color) color3.getFill());
        int playerCount = GameSetupContext.getInstance().getPlayerCount();
        if (playerCount == 4) {
            used.add((Color) color4.getFill());
        }
        return used;
    }

    private void showColorPicker(Circle sourceCircle) {
        if (colorPickerPopup == null) return;
        activeCircle = sourceCircle;
        
        Set<Color> used = getUsedColors();
        used.remove((Color) sourceCircle.getFill());
        
        colorPickerController.init(used, color -> {
            activeCircle.setFill(color);
            colorPickerPopup.hide();
        });

        // Show near the circle
        javafx.geometry.Point2D pt = sourceCircle.localToScreen(0, 0);
        colorPickerPopup.show(sourceCircle.getScene().getWindow(), pt.getX() + 30, pt.getY() - 30);
    }

    @FXML private void handlePickColor1() { showColorPicker(color1); }
    @FXML private void handlePickColor2() { showColorPicker(color2); }
    @FXML private void handlePickColor3() { showColorPicker(color3); }
    @FXML private void handlePickColor4() { showColorPicker(color4); }

    @FXML
    private void handleContinue() {
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.GAME);
    }

    @FXML
    private void handleBack() {
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.NEW_GAME);
    }
}
