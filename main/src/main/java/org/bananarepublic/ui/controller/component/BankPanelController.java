package org.bananarepublic.ui.controller.component;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.bananarepublic.ui.viewmodel.BankViewModel;

/**
 * BankPanelController represents the Bank panel controller class.
 */
public class BankPanelController {

    /**
     * Constructs a new BankPanelController.
     */
    public BankPanelController() {
    }

    /**
     * The bank wood label.
     */
    @FXML
    private Label bankWoodLabel;
    /**
     * The bank brick label.
     */
    @FXML
    private Label bankBrickLabel;
    /**
     * The bank banana label.
     */
    @FXML
    private Label bankBananaLabel;
    /**
     * The bank wheat label.
     */
    @FXML
    private Label bankWheatLabel;
    /**
     * The bank ore label.
     */
    @FXML
    private Label bankOreLabel;

    /**
     * Bind.
     *
     * @param bank the bank
     */
    public void bind(BankViewModel bank) {
        bankWoodLabel.textProperty().bind(bank.woodCountProperty().asString("%d/19"));
        bankBrickLabel.textProperty().bind(bank.brickCountProperty().asString("%d/19"));
        bankBananaLabel.textProperty().bind(bank.bananaCountProperty().asString("%d/19"));
        bankWheatLabel.textProperty().bind(bank.wheatCountProperty().asString("%d/19"));
        bankOreLabel.textProperty().bind(bank.oreCountProperty().asString("%d/19"));
    }
}
