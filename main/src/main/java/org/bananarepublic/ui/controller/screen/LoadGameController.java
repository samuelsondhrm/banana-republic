package org.bananarepublic.ui.controller.screen;

import java.io.IOException;

import org.bananarepublic.core.engine.GameEngine;
import org.bananarepublic.serial.save.GameSaveService;
import org.bananarepublic.serial.save.SavePaths;
import org.bananarepublic.serial.snapshot.GameSnapshot;
import org.bananarepublic.app.AppSession;
import org.bananarepublic.ui.controller.base.BaseController;
import org.bananarepublic.ui.controller.popup.ConfirmationPopupController;
import org.bananarepublic.ui.navigation.SceneRouter;
import org.bananarepublic.ui.viewmodel.GameViewModel;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.geometry.Pos;

/**
 * Controller for the LoadGame pre-game screen.
 */
public class LoadGameController extends BaseController {

    /**
     * The back btn.
     */
    @FXML
    private Button backBtn;

    /**
     * The slots container.
     */
    @FXML
    private VBox slotsContainer;

    /**
     * Initialize.
     */
    @FXML
    public void initialize() {
        populateSlots();
    }

    /**
     * Populate slots.
     */
    private void populateSlots() {
        slotsContainer.getChildren().clear();
        for (int i = 0; i < SavePaths.SLOT_COUNT; i++) {
            final int slotIndex = i;
            if (GameSaveService.slotExists(slotIndex)) {
                String timestampStr = "Unknown Date";
                try {
                    GameSnapshot snapshot = GameSaveService.loadFromSlot(slotIndex);
                    if (snapshot.timestamp() != null && !snapshot.timestamp().isBlank()) {
                        timestampStr = formatTimestamp(snapshot.timestamp());
                    }
                } catch (Exception e) {
                    System.err
                            .println("Failed to read snapshot metadata for slot " + slotIndex + ": " + e.getMessage());
                }

                HBox row = new HBox();
                row.setAlignment(Pos.CENTER);
                row.setSpacing(10.0);
                row.getStyleClass().add("save-slot-row");

                ImageView indicator = new ImageView();
                indicator.getStyleClass().add("menu-icon");
                indicator.setFitHeight(20.0);
                indicator.setFitWidth(30.0);
                indicator.setPickOnBounds(true);
                indicator.setPreserveRatio(true);
                try {
                    indicator.setImage(new Image(getClass().getResourceAsStream("/assets/finger-ptr.png")));
                } catch (Exception e) {
                    // ignore
                }

                Button btn = new Button();
                btn.getStyleClass().add("save-card-btn");
                btn.setStyle(
                        "-fx-background-image: url('/assets/save-item-wood-texture.png'); -fx-background-size: 100% 100%; -fx-background-color: transparent; -fx-border-color: transparent;");
                btn.setPrefWidth(540.0);
                btn.setPrefHeight(76.0);
                btn.setMinHeight(76.0);
                btn.setMaxHeight(76.0);
                btn.setMaxWidth(Double.NEGATIVE_INFINITY);
                btn.setFocusTraversable(false);
                btn.setOnAction(e -> {
                    playClickSfx();
                    showLoadConfirmation(slotIndex);
                });

                indicator.opacityProperty().bind(
                        javafx.beans.binding.Bindings.when(btn.hoverProperty())
                                .then(1.0)
                                .otherwise(0.0));
                indicator.translateXProperty().bind(
                        javafx.beans.binding.Bindings.when(btn.hoverProperty())
                                .then(0.0)
                                .otherwise(-12.0));

                HBox graphicContainer = new HBox();
                graphicContainer.setAlignment(Pos.CENTER_LEFT);
                graphicContainer.setPrefWidth(500.0);
                graphicContainer.setMinWidth(500.0);
                graphicContainer.setMaxWidth(500.0);

                VBox labelsBox = new VBox();
                labelsBox.setAlignment(Pos.CENTER_LEFT);
                labelsBox.setSpacing(4.0);

                Label titleLabel = new Label("SAVED GAME " + (slotIndex + 1));
                titleLabel.getStyleClass().add("save-card-title");

                Label timeLabel = new Label(timestampStr);
                timeLabel.getStyleClass().add("save-card-time");

                labelsBox.getChildren().addAll(titleLabel, timeLabel);
                graphicContainer.getChildren().add(labelsBox);
                btn.setGraphic(graphicContainer);

                Button deleteBtn = new Button();
                deleteBtn.getStyleClass().add("delete-btn");
                deleteBtn.setFocusTraversable(false);
                deleteBtn.setOnAction(e -> {
                    e.consume();
                    playClickSfx();
                    showDeleteConfirmation(slotIndex);
                });
                deleteBtn.setOnMousePressed(e -> e.consume());
                deleteBtn.setOnMouseReleased(e -> e.consume());
                deleteBtn.setOnMouseClicked(e -> e.consume());

                Region deleteIcon = new Region();
                deleteIcon.getStyleClass().add("delete-icon");
                deleteBtn.setGraphic(deleteIcon);

                StackPane cardStack = new StackPane();
                cardStack.setPrefWidth(540.0);
                cardStack.setMinWidth(540.0);
                cardStack.setMaxWidth(540.0);
                cardStack.setPrefHeight(76.0);
                cardStack.setMinHeight(76.0);
                cardStack.setMaxHeight(76.0);

                cardStack.getChildren().addAll(btn, deleteBtn);
                StackPane.setAlignment(deleteBtn, Pos.CENTER_RIGHT);
                StackPane.setMargin(deleteBtn, new javafx.geometry.Insets(0, 20.0, 0, 0));

                Pane space = new Pane();
                space.setPrefWidth(30.0);
                space.setMinWidth(30.0);
                space.setMaxWidth(30.0);

                row.getChildren().addAll(indicator, cardStack, space);
                slotsContainer.getChildren().add(row);
            } else {
                HBox row = new HBox();
                row.setAlignment(Pos.CENTER);
                row.setSpacing(10.0);
                row.getStyleClass().add("save-slot-row");

                Pane space1 = new Pane();
                space1.setPrefWidth(30.0);
                space1.setMinWidth(30.0);
                space1.setMaxWidth(30.0);

                HBox emptyCard = new HBox();
                emptyCard.getStyleClass().add("empty-save-card");
                emptyCard.setPrefWidth(540.0);
                emptyCard.setPrefHeight(76.0);
                emptyCard.setMinHeight(76.0);
                emptyCard.setMaxHeight(76.0);
                emptyCard.setMaxWidth(Double.NEGATIVE_INFINITY);
                emptyCard.setAlignment(Pos.CENTER_LEFT);

                Label emptyLabel = new Label("SLOT " + (slotIndex + 1) + " (EMPTY)");
                emptyLabel.setStyle(
                        "-fx-text-fill: #8d6e63; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 0 0 0 20;");
                emptyCard.getChildren().add(emptyLabel);

                Pane space2 = new Pane();
                space2.setPrefWidth(30.0);
                space2.setMinWidth(30.0);
                space2.setMaxWidth(30.0);

                row.getChildren().addAll(space1, emptyCard, space2);
                slotsContainer.getChildren().add(row);
            }
        }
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
                    .ofPattern("dd/MM/yyyy HH:mm:ss");
            return dateTime.format(formatter);
        } catch (Exception e) {
            return isoString;
        }
    }

    /**
     * Show load confirmation.
     *
     * @param slotIndex the slot index
     */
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
                    "Are you sure you want to load\nslot " + (slotIndex + 1) + "?",
                    () -> {
                        try {

                            GameSnapshot snapshot = GameSaveService.loadFromSlot(slotIndex);
                            GameEngine engine = GameSaveService.restore(snapshot);

                            GameViewModel gvm = new GameViewModel(engine);
                            if (snapshot.turn() != null) {
                                gvm.getTimer().setSecondsRemaining(snapshot.turn().timerSecondsLeft());
                            }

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

    /**
     * Show delete confirmation.
     *
     * @param slotIndex the slot index
     */
    private void showDeleteConfirmation(int slotIndex) {
        try {
            StackPane root = (StackPane) backBtn.getScene().getRoot();
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/popups/ConfirmationPopup.fxml"));
            Parent popup = loader.load();

            ConfirmationPopupController controller = loader.getController();
            controller.init(
                    "Are you sure you want to delete\nsave slot " + (slotIndex + 1) + "?",
                    () -> {
                        try {
                            GameSaveService.deleteSlot(slotIndex);
                            populateSlots();
                        } catch (Exception e) {
                            System.err.println("Delete failed: " + e.getMessage());
                            e.printStackTrace();
                        }
                    });

            root.getChildren().add(popup);
        } catch (IOException e) {
            System.err.println("LoadGameController: Error loading confirmation popup: " + e.getMessage());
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
