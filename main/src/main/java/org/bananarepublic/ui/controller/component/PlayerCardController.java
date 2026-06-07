package org.bananarepublic.ui.controller.component;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import org.bananarepublic.ui.viewmodel.PlayerViewModel;

/**
 * PlayerCardController represents the Player card controller class.
 */
public class PlayerCardController {

    /**
     * Constructs a new PlayerCardController.
     */
    public PlayerCardController() {
    }

    /**
     * The color indicator.
     */
    @FXML
    private Region colorIndicator;
    /**
     * The name label.
     */
    @FXML
    private Label nameLabel;
    /**
     * The vp label.
     */
    @FXML
    private Label vpLabel;
    /**
     * The roads label.
     */
    @FXML
    private Label roadsLabel;
    /**
     * The posts label.
     */
    @FXML
    private Label postsLabel;
    /**
     * The labs label.
     */
    @FXML
    private Label labsLabel;
    /**
     * The resource label.
     */
    @FXML
    private Label resourceLabel;
    /**
     * The dev card label.
     */
    @FXML
    private Label devCardLabel;
    /**
     * The current turn badge.
     */
    @FXML
    private Label currentTurnBadge;

    // Binds all labels to the given PlayerViewModel via JavaFX property binding.
    /**
     * Bind.
     *
     * @param pvm                     the pvm
     * @param currentPlayerIdProperty the current player id property
     */
    public void bind(PlayerViewModel pvm, javafx.beans.property.IntegerProperty currentPlayerIdProperty) {
        colorIndicator.setStyle(
                "-fx-background-color: " + pvm.colorIdProperty().get() + "; " +
                        "-fx-min-width: 16; -fx-min-height: 16; -fx-pref-width: 16; -fx-pref-height: 16; -fx-max-width: 16; -fx-max-height: 16; -fx-background-radius: 50%;");
        nameLabel.textProperty().bind(pvm.nameProperty());
        vpLabel.textProperty().bind(pvm.publicVpProperty().asString("%d VP"));
        roadsLabel.textProperty().bind(pvm.roadsPlacedProperty().asString("%d/15"));
        postsLabel.textProperty().bind(pvm.postsPlacedProperty().asString("%d/5"));
        labsLabel.textProperty().bind(pvm.labsPlacedProperty().asString("%d/4"));
        resourceLabel.textProperty().bind(pvm.resourceCountProperty().asString("RESOURCE: %d"));
        devCardLabel.textProperty().bind(pvm.devCardCountProperty().asString("DEV CARDS: %d"));

        currentTurnBadge.visibleProperty().bind(currentPlayerIdProperty.isEqualTo(pvm.getPlayerId()));
        currentTurnBadge.managedProperty().bind(currentPlayerIdProperty.isEqualTo(pvm.getPlayerId()));
    }
}
