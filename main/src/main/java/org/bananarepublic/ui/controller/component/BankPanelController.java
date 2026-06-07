package org.bananarepublic.ui.controller.component;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.bananarepublic.ui.viewmodel.BankViewModel;

public class BankPanelController {

    @FXML
    private Label bankWoodLabel;
    @FXML
    private Label bankBrickLabel;
    @FXML
    private Label bankBananaLabel;
    @FXML
    private Label bankWheatLabel;
    @FXML
    private Label bankOreLabel;

    public void bind(BankViewModel bank) {
        bankWoodLabel.textProperty().bind(bank.woodCountProperty().asString("%d/19"));
        bankBrickLabel.textProperty().bind(bank.brickCountProperty().asString("%d/19"));
        bankBananaLabel.textProperty().bind(bank.bananaCountProperty().asString("%d/19"));
        bankWheatLabel.textProperty().bind(bank.wheatCountProperty().asString("%d/19"));
        bankOreLabel.textProperty().bind(bank.oreCountProperty().asString("%d/19"));
    }
}
