package org.bananarepublic.ui.controller.component;

import javafx.fxml.FXML;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class DicePanelController {

    @FXML
    private StackPane dice1Box;
    @FXML
    private StackPane dice2Box;

    private Runnable onDiceClicked;

    @FXML
    public void initialize() {
        dice1Box.setOnMouseClicked(e -> {
            if (onDiceClicked != null)
                onDiceClicked.run();
        });
        dice2Box.setOnMouseClicked(e -> {
            if (onDiceClicked != null)
                onDiceClicked.run();
        });

        // Render initial dummy face
    }

    public void setOnDiceClicked(Runnable callback) {
        this.onDiceClicked = callback;
    }

    public void bindDisableState(javafx.beans.property.BooleanProperty canRollDice) {
        dice1Box.disableProperty().bind(canRollDice.not());
        dice2Box.disableProperty().bind(canRollDice.not());
    }

    public void renderDiceFace(int index, int value) {
        StackPane targetBox = (index == 1) ? dice1Box : dice2Box;
        targetBox.getChildren().clear();

        Pane dotsPane = new Pane();
        dotsPane.setMouseTransparent(true);
        dotsPane.setPrefSize(44, 44);

        double dotRadius = 4.5;
        double left = 10;
        double centerX = 22;
        double right = 34;
        double top = 10;
        double centerY = 22;
        double bottom = 34;

        double[][] positions;

        switch (value) {
            case 1:
                positions = new double[][] { { centerX, centerY } };
                break;
            case 2:
                positions = new double[][] { { right, top }, { left, bottom } };
                break;
            case 3:
                positions = new double[][] { { right, top }, { centerX, centerY }, { left, bottom } };
                break;
            case 4:
                positions = new double[][] { { left, top }, { right, top }, { left, bottom }, { right, bottom } };
                break;
            case 5:
                positions = new double[][] { { left, top }, { right, top }, { centerX, centerY }, { left, bottom },
                        { right, bottom } };
                break;
            case 6:
                positions = new double[][] { { left, top }, { right, top }, { left, centerY }, { right, centerY },
                        { left, bottom }, { right, bottom } };
                break;
            default:
                positions = new double[][] {};
                break;
        }

        for (double[] pos : positions) {
            Circle dot = new Circle(pos[0], pos[1], dotRadius);
            dot.setFill(Color.web("#3F2600"));
            dotsPane.getChildren().add(dot);
        }

        targetBox.getChildren().add(dotsPane);
    }
}
