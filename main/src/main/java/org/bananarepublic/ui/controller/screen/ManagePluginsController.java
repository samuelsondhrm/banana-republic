package org.bananarepublic.ui.controller.screen;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import org.bananarepublic.ui.controller.base.BaseController;
import org.bananarepublic.ui.controller.popup.ConfirmationPopupController;
import org.bananarepublic.ui.navigation.SceneRouter;

import java.io.IOException;

/**
 * Controller for the ManagePlugins pre-game screen.
 */
public class ManagePluginsController extends BaseController {

    /**
     * The available plugins.
     */
    private static final ObservableList<String> availablePlugins = FXCollections.observableArrayList();

    /**
     * Gets the available plugins.
     *
     * @return the available plugins value
     */
    public static ObservableList<String> getAvailablePlugins() {
        return FXCollections.unmodifiableObservableList(availablePlugins);
    }

    /**
     * Register a plugin.
     *
     * @param name the plugin name
     */
    public static void registerPlugin(String name) {
        if (!availablePlugins.contains(name)) {
            availablePlugins.add(name);
        }
    }

    /**
     * Unregister a plugin.
     *
     * @param name the plugin name
     */
    public static void unregisterPlugin(String name) {
        availablePlugins.remove(name);
    }

    static {
        scanPluginsFolder();
    }

    /**
     * The plugin list view.
     */
    @FXML
    private ListView<String> pluginListView;

    /**
     * The upload btn.
     */
    @FXML
    private Button uploadBtn;

    /**
     * The back btn.
     */
    @FXML
    private Button backBtn;

    /**
     * Scan plugins folder.
     */
    public static void scanPluginsFolder() {
        availablePlugins.clear();
        java.io.File pluginsDir = new java.io.File("plugins");
        if (!pluginsDir.exists() || !pluginsDir.isDirectory()) {
            pluginsDir = new java.io.File("main/plugins");
        }
        if (!pluginsDir.exists() || !pluginsDir.isDirectory()) {
            pluginsDir = new java.io.File("../plugins");
        }
        if (pluginsDir.exists() && pluginsDir.isDirectory()) {
            java.io.File[] files = pluginsDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".jar"));
            if (files != null) {
                for (java.io.File file : files) {
                    availablePlugins.add(file.getName().toUpperCase());
                }
            }
        }
    }

    /**
     * Initialize.
     */
    @FXML
    public void initialize() {
        scanPluginsFolder();

        // Bind the list view to the available plugins list
        pluginListView.setItems(availablePlugins);

        // Setup custom ListCell
        pluginListView.setCellFactory(lv -> new ListCell<String>() {
            private final HBox cellLayout;
            private final ImageView pointerView;
            private final Label nameLabel;
            private final Button trashBtn;

            {
                pointerView = new ImageView(new Image(getClass().getResourceAsStream("/assets/finger-ptr.png")));
                pointerView.setFitHeight(16);
                pointerView.setFitWidth(24);
                pointerView.setPreserveRatio(true);
                pointerView.getStyleClass().add("menu-icon");

                nameLabel = new Label();
                nameLabel.setStyle(
                        "-fx-font-family: 'Cinzel Bold', 'Cinzel'; -fx-font-size: 18px; -fx-text-fill: #ffedc3; -fx-effect: dropshadow(three-pass-box, rgba(0, 0, 0, 0.7), 4, 0, 0, 2);");

                Pane spacer = new Pane();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                trashBtn = new Button("🗑");
                trashBtn.getStyleClass().add("trash-btn");

                cellLayout = new HBox(12, pointerView, nameLabel, spacer, trashBtn);
                cellLayout.setAlignment(Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    nameLabel.setText(item.toUpperCase());
                    trashBtn.setOnAction(e -> {
                        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
                        showDeleteConfirmation(item);
                    });
                    setGraphic(cellLayout);
                }
            }
        });
    }

    /**
     * Show delete confirmation.
     *
     * @param item the item
     */
    private void showDeleteConfirmation(String item) {
        try {
            StackPane root = (StackPane) pluginListView.getScene().getRoot();
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/popups/ConfirmationPopup.fxml"));
            Parent popup = loader.load();

            ConfirmationPopupController controller = loader.getController();
            controller.init(
                    "Are you sure you want to delete\n" + item.toUpperCase() + "?",
                    () -> {
                        availablePlugins.remove(item);
                        java.io.File pluginsDir = new java.io.File("plugins");
                        if (!pluginsDir.exists() || !pluginsDir.isDirectory()) {
                            pluginsDir = new java.io.File("main/plugins");
                        }
                        if (pluginsDir.exists() && pluginsDir.isDirectory()) {
                            java.io.File file = new java.io.File(pluginsDir, item.toLowerCase());
                            if (file.exists()) {
                                file.delete();
                            }
                        }
                    });

            root.getChildren().add(popup);
        } catch (IOException e) {
            System.err.println("ManagePluginsController: Error loading confirmation popup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handle upload.
     */
    @FXML
    private void handleUpload() {
        playClickSfx();
        try {
            StackPane root = (StackPane) uploadBtn.getScene().getRoot();
            Parent popup = javafx.fxml.FXMLLoader.load(getClass().getResource("/fxml/popups/UploadPluginPopup.fxml"));
            root.getChildren().add(popup);
        } catch (IOException e) {
            System.err.println("ManagePluginsController: Error loading upload popup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handle back.
     */
    @FXML
    private void handleBack() {
        playClickSfx();
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.MAIN_MENU);
    }
}
