package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;

import java.io.File;
import org.bananarepublic.ui.controller.base.BaseController;
import org.bananarepublic.ui.controller.screen.ManagePluginsController;

/**
 * Controller for the UploadPluginPopup dialogue.
 * Handles dummy plugin addition in the UI layer.
 */
public class UploadPluginPopupController extends BaseController {

    @FXML
    private StackPane popupRoot;

    @FXML
    private TextField nameField;

    @FXML
    private TextField fileField;

    @FXML
    private Button browseBtn;

    @FXML
    private Label errorLabel;

    @FXML
    private Button cancelBtn;

    @FXML
    private Button submitBtn;

    private File selectedJarFile;

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    @FXML
    private void handleBrowse() {
        playClickSfx();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Bot Strategy JAR");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JAR Files (*.jar)", "*.jar"));

        File file = fileChooser.showOpenDialog(browseBtn.getScene().getWindow());
        if (file != null) {
            selectedJarFile = file;
            fileField.setText(file.getAbsolutePath());
            clearError();
        }
    }

    @FXML
    private void handleCancel() {
        playClickSfx();
        closePopup();
    }

    @FXML
    private void handleSubmit() {
        playClickSfx();
        String name = nameField.getText();
        if (name == null || name.trim().isEmpty()) {
            showError("Plugin name is required!");
            return;
        }

        name = name.trim().toUpperCase();
        if (!name.endsWith(".JAR")) {
            name = name + ".JAR";
        }

        if (ManagePluginsController.dummyPlugins.contains(name)) {
            showError("A plugin with name '" + name + "' is already registered!");
            return;
        }

        if (selectedJarFile == null) {
            showError("Please select a bot JAR file!");
            return;
        }

        try {
            java.io.File destDir = new java.io.File("plugins");
            if (!destDir.exists() || !destDir.isDirectory()) {
                destDir = new java.io.File("main/plugins");
            }
            if (!destDir.exists()) {
                destDir.mkdirs();
            }
            java.io.File destFile = new java.io.File(destDir, name.toLowerCase());
            java.nio.file.Files.copy(selectedJarFile.toPath(), destFile.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            if (destDir.getPath().equals("plugins")) {
                java.io.File mainPluginsDir = new java.io.File("main/plugins");
                if (mainPluginsDir.exists() && mainPluginsDir.isDirectory()) {
                    java.nio.file.Files.copy(selectedJarFile.toPath(),
                            new java.io.File(mainPluginsDir, name.toLowerCase()).toPath(),
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (java.io.IOException e) {
            showError("Failed to copy plugin: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        ManagePluginsController.dummyPlugins.add(name);
        closePopup();
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void clearError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private void closePopup() {
        if (popupRoot != null && popupRoot.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) popupRoot.getParent();
            parent.getChildren().remove(popupRoot);
        }
    }
}
