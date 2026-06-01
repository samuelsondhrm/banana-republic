package org.bananarepublic.controller.components;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import org.bananarepublic.viewmodel.PlayerViewModel;

public class PlayerCardController {

    @FXML
    private Region colorIndicator;
    @FXML
    private Label nameLabel;
    @FXML
    private Label vpLabel;
    @FXML
    private Label roadsLabel;
    @FXML
    private Label postsLabel;
    @FXML
    private Label labsLabel;
    @FXML
    private Label resourceLabel;
    @FXML
    private Label devCardLabel;
    @FXML
    private Label currentTurnBadge;

    // Binds all labels to the given PlayerViewModel via JavaFX property binding.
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
