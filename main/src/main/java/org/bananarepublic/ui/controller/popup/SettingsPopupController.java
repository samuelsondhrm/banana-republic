package org.bananarepublic.ui.controller.popup;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.DragEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;

import org.bananarepublic.serial.save.GameSaveService;
import org.bananarepublic.serial.save.SavePaths;
import org.bananarepublic.serial.snapshot.GameSnapshot;
import org.bananarepublic.ui.controller.base.BaseController;
import org.bananarepublic.ui.util.SettingsPopupListener;

import java.util.List;

/**
 * Controller for the Settings Popup.
 * Handles the 3 tabs: Save Game, Load Card Plugin, and Volume.
 * Conforms to Single Responsibility Principle (only UI logic) and Dependency
 * Inversion (depends on interface).
 */
public class SettingsPopupController extends BaseController {

    // --- TAB NAVIGATION ---
    /**
     * The tab save game.
     */
    @FXML
    private ToggleButton tabSaveGame;
    /**
     * The tab load plugin.
     */
    @FXML
    private ToggleButton tabLoadPlugin;
    /**
     * The tab volume.
     */
    @FXML
    private ToggleButton tabVolume;
    /**
     * The tab group.
     */
    private ToggleGroup tabGroup;

    // CONTENT AREAS
    /**
     * The save game content.
     */
    @FXML
    private VBox saveGameContent;
    /**
     * The load plugin content.
     */
    @FXML
    private VBox loadPluginContent;
    /**
     * The volume content.
     */
    @FXML
    private VBox volumeContent;

    // SAVE TAB COMPONENTS
    /**
     * The save slot list.
     */
    @FXML
    private ListView<SaveSlot> saveSlotList;

    // PLUGIN TAB COMPONENTS
    /**
     * The plugin drop zone.
     */
    @FXML
    private VBox pluginDropZone;
    /**
     * The selected plugin label.
     */
    @FXML
    private Label selectedPluginLabel;
    /**
     * The plugin error label.
     */
    @FXML
    private Label pluginErrorLabel;
    /**
     * The selected plugin file.
     */
    private File selectedPluginFile;

    // VOLUME TAB COMPONENTS
    /**
     * The master slider.
     */
    @FXML
    private Slider masterSlider;
    /**
     * The master label.
     */
    @FXML
    private Label masterLabel;
    /**
     * The music slider.
     */
    @FXML
    private Slider musicSlider;
    /**
     * The music label.
     */
    @FXML
    private Label musicLabel;
    /**
     * The sfx slider.
     */
    @FXML
    private Slider sfxSlider;
    /**
     * The sfx label.
     */
    @FXML
    private Label sfxLabel;

    // CALLBACK LISTENER
    /**
     * The listener.
     */
    private SettingsPopupListener listener;
    /**
     * The close callback.
     */
    private Runnable closeCallback;

    // Keep track of initial volumes when volume tab is loaded/reloaded
    /**
     * The initial master volume.
     */
    private double initialMasterVolume;
    /**
     * The initial music volume.
     */
    private double initialMusicVolume;
    /**
     * The initial sfx volume.
     */
    private double initialSfxVolume;
    /**
     * The volume applied.
     */
    private boolean volumeApplied = false;

    /**
     * Sets the close callback.
     *
     * @param closeCallback the close callback
     */
    public void setCloseCallback(Runnable closeCallback) {
        this.closeCallback = closeCallback;
    }

    /**
     * On overlay clicked.
     */
    @FXML
    private void onOverlayClicked() {
        if (!volumeApplied) {
            org.bananarepublic.ui.util.VolumeSettings settings = org.bananarepublic.ui.util.VolumeSettings
                    .getInstance();
            settings.setMasterVolume(initialMasterVolume);
            settings.setMusicVolume(initialMusicVolume);
            settings.setSfxVolume(initialSfxVolume);
        }
        if (closeCallback != null)
            closeCallback.run();
    }

    /**
     * Sets the listener for backend interactions.
     */
    public void setListener(SettingsPopupListener listener) {
        this.listener = listener;
    }

    /**
     * Initialize.
     */
    @FXML
    public void initialize() {
        // Setup Tab Navigation
        tabGroup = new ToggleGroup();
        tabSaveGame.setToggleGroup(tabGroup);
        tabLoadPlugin.setToggleGroup(tabGroup);
        tabVolume.setToggleGroup(tabGroup);

        tabSaveGame.setSelected(true);
        showSaveGameTab();

        initSaveTab();
        initVolumeTab();
    }

    // TAB SWITCHING LOGIC

    /**
     * Show save game tab.
     */
    @FXML
    private void showSaveGameTab() {
        playClickSfx();
        switchTab(saveGameContent, tabSaveGame);
    }

    /**
     * Show load plugin tab.
     */
    @FXML
    private void showLoadPluginTab() {
        playClickSfx();
        switchTab(loadPluginContent, tabLoadPlugin);
    }

    /**
     * Show volume tab.
     */
    @FXML
    private void showVolumeTab() {
        playClickSfx();
        switchTab(volumeContent, tabVolume);
    }

    /**
     * Switch tab.
     *
     * @param content the content
     * @param activeTabButton the active tab button
     */
    private void switchTab(VBox content, ToggleButton activeTabButton) {
        saveGameContent.setVisible(false);
        saveGameContent.setManaged(false);
        loadPluginContent.setVisible(false);
        loadPluginContent.setManaged(false);
        volumeContent.setVisible(false);
        volumeContent.setManaged(false);

        content.setVisible(true);
        content.setManaged(true);

        activeTabButton.setSelected(true);
    }

    // SAVE GAME TAB

    /**
     * Init save tab.
     */
    private void initSaveTab() {
        ObservableList<SaveSlot> slots = FXCollections.observableArrayList();
        for (int i = 0; i < SavePaths.SLOT_COUNT; i++) {
            if (GameSaveService.slotExists(i)) {
                String timestampStr = "Unknown Date";
                try {
                    GameSnapshot snapshot = GameSaveService.loadFromSlot(i);
                    if (snapshot.timestamp() != null && !snapshot.timestamp().isBlank()) {
                        timestampStr = formatTimestamp(snapshot.timestamp());
                    }
                } catch (Exception e) {
                    System.err.println("Failed to read snapshot metadata for slot " + i + ": " + e.getMessage());
                }
                slots.add(new SaveSlot("Save " + String.format("%02d", i + 1), timestampStr));
            } else {
                slots.add(new SaveSlot("Empty Slot", ""));
            }
        }
        saveSlotList.setItems(slots);

        // Custom Cell Factory to render the dummy slots
        saveSlotList.setCellFactory(param -> new ListCell<SaveSlot>() {
            @Override
            protected void updateItem(SaveSlot item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    VBox box = new VBox(2);
                    Label nameLbl = new Label(item.name);
                    nameLbl.setStyle("-fx-font-family: 'Cinzel Bold'; -fx-font-size: 16px; -fx-text-fill: #3e2723;");

                    box.getChildren().add(nameLbl);

                    if (!item.timestamp.isEmpty()) {
                        Label timeLbl = new Label(item.timestamp);
                        timeLbl.setStyle("-fx-font-family: 'Cinzel'; -fx-font-size: 12px; -fx-text-fill: #5d3f1c;");
                        box.getChildren().add(timeLbl);
                        box.setStyle(
                                "-fx-background-image: url('/assets/save-item-wood-texture.png'); -fx-background-size: 100% 100%; -fx-background-color: transparent; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
                    } else {
                        box.setStyle(
                                "-fx-background-color: rgba(0, 0, 0, 0.2); -fx-background-radius: 8; -fx-border-color: #5d3f1c; -fx-border-style: dashed; -fx-border-radius: 8; -fx-padding: 15; -fx-alignment: center; -fx-cursor: hand;");
                    }

                    setGraphic(box);
                    setStyle("-fx-background-color: transparent; -fx-padding: 5;");
                }
            }
        });

        saveSlotList.setOnMouseClicked(e -> {
            int idx = saveSlotList.getSelectionModel().getSelectedIndex();
            if (idx >= 0) {
                playClickSfx();
                SaveSlot slot = saveSlotList.getItems().get(idx);
                if (slot.timestamp.isEmpty()) {
                    // Empty slot -> Save directly
                    System.out.println("Save slot selected (New Save): " + idx);
                    if (listener != null)
                        listener.onSaveRequested(idx);
                    if (closeCallback != null)
                        closeCallback.run();
                } else {
                    // Filled slot -> Ask for overwrite using custom ConfirmationPopup
                    try {
                        javafx.scene.layout.StackPane root = (javafx.scene.layout.StackPane) saveSlotList.getScene()
                                .getRoot();
                        javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                                getClass().getResource("/fxml/popups/ConfirmationPopup.fxml"));
                        javafx.scene.Parent popup = loader.load();

                        ConfirmationPopupController controller = loader.getController();
                        controller.init(
                                "Do you want to overwrite this save file?",
                                () -> {
                                    System.out.println("Save slot selected (Overwrite): " + idx);
                                    if (listener != null)
                                        listener.onSaveRequested(idx);
                                    if (closeCallback != null)
                                        closeCallback.run();
                                });

                        root.getChildren().add(popup);
                    } catch (java.io.IOException ex) {
                        System.err.println(
                                "SettingsPopupController: Error loading confirmation popup: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                }
            }
        });
    }

    /**
     * SaveSlot represents the Save slot class.
     */
    public static class SaveSlot {
        /**
         * The name.
         */
        String name;
        /**
         * The timestamp.
         */
        String timestamp;

        /**
         * Constructs a new SaveSlot.
         *
         * @param name the name
         * @param timestamp the timestamp
         */
        public SaveSlot(String name, String timestamp) {
            this.name = name;
            this.timestamp = timestamp;
        }
    }

    // LOAD PLUGIN TAB

    /**
     * On browse file.
     */
    @FXML
    private void onBrowseFile() {
        playClickSfx();
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JAR Files", "*.jar"));
        File file = fileChooser.showOpenDialog(saveSlotList.getScene().getWindow());
        handleSelectedFile(file);
    }

    /**
     * On drag over.
     *
     * @param event the event
     */
    @FXML
    private void onDragOver(DragEvent event) {
        if (event.getDragboard().hasFiles()) {
            event.acceptTransferModes(TransferMode.COPY);
        }
        event.consume();
    }

    /**
     * On drag dropped.
     *
     * @param event the event
     */
    @FXML
    private void onDragDropped(DragEvent event) {
        boolean success = false;
        if (event.getDragboard().hasFiles()) {
            List<File> files = event.getDragboard().getFiles();
            if (!files.isEmpty()) {
                handleSelectedFile(files.get(0));
                success = true;
            }
        }
        event.setDropCompleted(success);
        event.consume();
    }

    /**
     * Handle selected file.
     *
     * @param file the file
     */
    private void handleSelectedFile(File file) {
        pluginErrorLabel.setText("");
        if (file == null)
            return;

        if (file.getName().toLowerCase().endsWith(".jar")) {
            selectedPluginFile = file;
            selectedPluginLabel.setText(file.getName());
        } else {
            selectedPluginFile = null;
            selectedPluginLabel.setText("No file selected");
            pluginErrorLabel.setText("Invalid file format. Only .jar files are allowed.");
        }
    }

    /**
     * On apply plugin.
     */
    @FXML
    private void onApplyPlugin() {
        playClickSfx();
        if (selectedPluginFile != null) {
            System.out.println("Plugin load requested: " + selectedPluginFile.getAbsolutePath());
            if (listener != null)
                listener.onPluginLoadRequested(selectedPluginFile);
        } else {
            pluginErrorLabel.setText("Please select a .jar file first.");
        }
    }

    /**
     * On cancel plugin.
     */
    @FXML
    private void onCancelPlugin() {
        playClickSfx();
        selectedPluginFile = null;
        selectedPluginLabel.setText("No file selected");
        pluginErrorLabel.setText("");
        System.out.println("Plugin load cancelled.");
    }

    // VOLUME TAB

    /**
     * Init volume tab.
     */
    private void initVolumeTab() {
        org.bananarepublic.ui.util.VolumeSettings settings = org.bananarepublic.ui.util.VolumeSettings
                .getInstance();
        initialMasterVolume = settings.getMasterVolume();
        initialMusicVolume = settings.getMusicVolume();
        initialSfxVolume = settings.getSfxVolume();
        setupSlider(masterSlider, masterLabel, initialMasterVolume * 100.0);
        setupSlider(musicSlider, musicLabel, initialMusicVolume * 100.0);
        setupSlider(sfxSlider, sfxLabel, initialSfxVolume * 100.0);
    }

    /**
     * Setup slider.
     *
     * @param slider the slider
     * @param label the label
     * @param initialValue the initial value
     */
    private void setupSlider(Slider slider, Label label, double initialValue) {
        slider.setValue(initialValue);
        label.setText(String.format("%.0f%%", initialValue));

        javafx.application.Platform.runLater(() -> {
            javafx.scene.Node track = slider.lookup(".track");
            if (track != null) {
                track.setStyle("-fx-background-color: linear-gradient(to right, #ffedc3 0%, #ffedc3 " + initialValue
                        + "%, #5d3f1c " + initialValue + "%, #5d3f1c 100%);");
            }
        });

        // Add listener for real-time label updates and VolumeSettings updates
        slider.valueProperty().addListener((obs, oldVal, newVal) -> {
            label.setText(String.format("%.0f%%", newVal.doubleValue()));

            // Highlight track up to thumb position
            javafx.scene.Node track = slider.lookup(".track");
            if (track != null) {
                track.setStyle("-fx-background-color: linear-gradient(to right, #ffedc3 0%, #ffedc3 "
                        + newVal.doubleValue() + "%, #5d3f1c " + newVal.doubleValue() + "%, #5d3f1c 100%);");
            }

            org.bananarepublic.ui.util.VolumeSettings settings = org.bananarepublic.ui.util.VolumeSettings
                    .getInstance();
            if (slider == masterSlider) {
                settings.setMasterVolume(newVal.doubleValue() / 100.0);
            } else if (slider == musicSlider) {
                settings.setMusicVolume(newVal.doubleValue() / 100.0);
            } else if (slider == sfxSlider) {
                settings.setSfxVolume(newVal.doubleValue() / 100.0);
            }
        });
    }

    /**
     * On apply volume.
     */
    @FXML
    private void onApplyVolume() {
        playClickSfx();
        volumeApplied = true;
        System.out.println("Volume applied: Master=" + masterSlider.getValue() +
                ", Music=" + musicSlider.getValue() +
                ", SFX=" + sfxSlider.getValue());
        if (listener != null) {
            listener.onVolumeApplyRequested(
                    masterSlider.getValue(),
                    musicSlider.getValue(),
                    sfxSlider.getValue());
        }
    }

    /**
     * On cancel volume.
     */
    @FXML
    private void onCancelVolume() {
        playClickSfx();
        org.bananarepublic.ui.util.VolumeSettings settings = org.bananarepublic.ui.util.VolumeSettings
                .getInstance();
        settings.setMasterVolume(initialMasterVolume);
        settings.setMusicVolume(initialMusicVolume);
        settings.setSfxVolume(initialSfxVolume);
        masterSlider.setValue(initialMasterVolume * 100.0);
        musicSlider.setValue(initialMusicVolume * 100.0);
        sfxSlider.setValue(initialSfxVolume * 100.0);
        System.out.println("Volume settings reset to saved values.");
    }

    /**
     * Format timestamp.
     *
     * @param isoString the iso string
     * @return the format timestamp value
     */
    private String formatTimestamp(String isoString) {
        try {
            java.time.LocalDateTime dateTime;
            if (isoString.contains("T")) {
                int tIdx = isoString.indexOf('T');
                String datePart = isoString.substring(0, tIdx);
                String timePart = isoString.substring(tIdx + 1);
                if (timePart.contains("+")) {
                    timePart = timePart.substring(0, timePart.indexOf('+'));
                } else if (timePart.contains("-")) {
                    timePart = timePart.substring(0, timePart.lastIndexOf('-'));
                } else if (timePart.endsWith("Z")) {
                    timePart = timePart.substring(0, timePart.length() - 1);
                }
                dateTime = java.time.LocalDateTime.parse(datePart + "T" + timePart);
            } else {
                return isoString;
            }
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter
                    .ofPattern("dd/MM/yyyy HH:mm");
            return dateTime.format(formatter);
        } catch (Exception e) {
            return isoString;
        }
    }
}
