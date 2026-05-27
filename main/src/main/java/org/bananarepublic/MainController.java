package org.bananarepublic;

import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.geometry.Insets;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class MainController {

    @FXML
    private StackPane rootPane;
    @FXML
    private Pane oceanBackground;
    @FXML
    private ListView<String> logbookList;
    @FXML
    private Button settingsBtn;
    @FXML
    private Pane mapContainer;
    @FXML
    private Button revealSecretBtn;
    @FXML
    private HBox playerHandBox;
    @FXML
    private StackPane dice1Box;
    @FXML
    private StackPane dice2Box;
    @FXML
    private Label timerLabel;
    @FXML
    private Button tradeBtn;
    @FXML
    private Button devCardBtn;
    @FXML
    private Button buildPipeBtn;
    @FXML
    private Button buildPosBtn;
    @FXML
    private Button buildLabBtn;
    @FXML
    private Button endTurnBtn;

    @FXML
    public void initialize() {
        renderOceanBackground();
        renderDiceFace(dice1Box, 6);
        renderDiceFace(dice2Box, 6);
    }

    public void renderDiceFace(StackPane diceBox, int value) {
        diceBox.getChildren().clear();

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
                positions = new double[][]{{centerX, centerY}};
                break;
            case 2:
                positions = new double[][]{{right, top}, {left, bottom}};
                break;
            case 3:
                positions = new double[][]{{right, top}, {centerX, centerY}, {left, bottom}};
                break;
            case 4:
                positions = new double[][]{{left, top}, {right, top}, {left, bottom}, {right, bottom}};
                break;
            case 5:
                positions = new double[][]{{left, top}, {right, top}, {centerX, centerY}, {left, bottom}, {right, bottom}};
                break;
            case 6:
                positions = new double[][]{{left, top}, {right, top}, {left, centerY}, {right, centerY}, {left, bottom}, {right, bottom}};
                break;
            default:
                positions = new double[][]{};
                break;
        }

        for (double[] pos : positions) {
            Circle dot = new Circle(pos[0], pos[1], dotRadius);
            dot.setFill(Color.web("#3F2600"));
            dotsPane.getChildren().add(dot);
        }

        diceBox.getChildren().add(dotsPane);
    }

    private void renderOceanBackground() {
        try {
            String assetPath = "/assets/water-tile.gif";

            java.io.InputStream stream = getClass().getResourceAsStream(assetPath);
            if (stream == null) {
                assetPath = "/assets/water-tile.png";
                stream = getClass().getResourceAsStream(assetPath);
            }

            if (stream == null) {
                throw new java.io.FileNotFoundException("Asset background tidak ditemukan di resources!");
            }

            Image waterTile = new Image(stream);

            BackgroundFill fallbackFill = new BackgroundFill(
                Color.web("#2b5c8f"),
                CornerRadii.EMPTY,
                Insets.EMPTY
            );

            double customTileSize = 128.0;
            BackgroundSize backgroundSize = new BackgroundSize(
                customTileSize,
                customTileSize,
                false,
                false,
                false,
                false
            );

            BackgroundImage backgroundImage = new BackgroundImage(
                waterTile,
                BackgroundRepeat.REPEAT,
                BackgroundRepeat.REPEAT,
                BackgroundPosition.DEFAULT,
                backgroundSize
            );

            oceanBackground.setBackground(new Background(
                new BackgroundFill[]{fallbackFill},
                new BackgroundImage[]{backgroundImage}
            ));

        } catch (Exception e) {
            System.err.println("Gagal memuat asset background: " + e.getMessage());
            oceanBackground.setStyle("-fx-background-color: #2b5c8f;");
        }
    }
}