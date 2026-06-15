package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.ui.util.AudioManager;
import org.bananarepublic.ui.util.CardUIHelper;

import java.util.function.Consumer;

/**
 * ResourcePickerPopupController represents the Resource picker popup controller class.
 */
public class ResourcePickerPopupController {

    /**
     * Constructs a new ResourcePickerPopupController.
     */
    public ResourcePickerPopupController() {
    }

    /**
     * The root pane.
     */
    @FXML
    private StackPane rootPane;

    /**
     * The message label.
     */
    @FXML
    private Label messageLabel;

    /**
     * The choices container.
     */
    @FXML
    private HBox choicesContainer;

    /**
     * Initializes the popup with a message and a selection callback.
     *
     * @param message  the prompt message
     * @param onSelect the callback invoked with the chosen resource type
     */
    public void init(String message, Consumer<ResourceType> onSelect) {
        if (message != null) {
            messageLabel.setText(message);
        }

        choicesContainer.getChildren().clear();
        for (ResourceType type : ResourceType.values()) {
            choicesContainer.getChildren().add(createChoiceNode(type, onSelect));
        }
    }

    /**
     * Creates a clickable card node for a resource type choice.
     *
     * @param type     the resource type
     * @param onSelect the callback invoked with the chosen resource type
     * @return the choice node
     */
    private VBox createChoiceNode(ResourceType type, Consumer<ResourceType> onSelect) {
        VBox box = new VBox(4);
        box.setAlignment(javafx.geometry.Pos.CENTER);
        box.setStyle("-fx-cursor: hand;");

        try {
            ImageView imgView = new ImageView(
                    new Image(getClass().getResourceAsStream(CardUIHelper.getCardImagePath(type))));
            imgView.setFitWidth(50);
            imgView.setFitHeight(75);
            imgView.setPreserveRatio(false);
            box.getChildren().add(imgView);
        } catch (Exception ignored) {
        }

        Label nameLabel = new Label(type.name());
        nameLabel.setStyle(
                "-fx-font-family: 'Cinzel Bold', 'Cinzel'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #3d2b1f;");
        box.getChildren().add(nameLabel);

        box.setOnMouseClicked(e -> {
            AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
            onSelect.accept(type);
            closePopup();
        });

        return box;
    }

    /**
     * Closes the popup.
     */
    private void closePopup() {
        if (rootPane != null && rootPane.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) rootPane.getParent();
            parent.getChildren().remove(rootPane);
        }
    }
}
