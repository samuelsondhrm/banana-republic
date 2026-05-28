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

import javafx.scene.control.Tooltip;
import javafx.util.Duration;

import org.bananarepublic.core.board.Board;
import org.bananarepublic.view.BoardRenderer;

public class MainController {

    // Placeholder Player Resources for testing
    private int playerWood = 1;
    private int playerBrick = 0;
    private int playerBanana = 2;
    private int playerWheat = 1;
    private int playerOre = 0;

    private Board gameBoard;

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
    private StackPane devCardWrapper;
    @FXML
    private Button buildPipeBtn;
    @FXML
    private StackPane buildPipeWrapper;
    @FXML
    private Button buildPosBtn;
    @FXML
    private StackPane buildPosWrapper;
    @FXML
    private Button buildLabBtn;
    @FXML
    private StackPane buildLabWrapper;
    @FXML
    private Button endTurnBtn;

    @FXML
    public void initialize() {
        renderOceanBackground();
        renderDiceFace(dice1Box, 6);
        renderDiceFace(dice2Box, 6);
        updateActionButtonsState();

        // Jadikan dadu dapat diklik untuk lempar (manual/acak)
        dice1Box.setCursor(javafx.scene.Cursor.HAND);
        dice2Box.setCursor(javafx.scene.Cursor.HAND);
        dice1Box.setOnMouseClicked(e -> showDiceRollDialog());
        dice2Box.setOnMouseClicked(e -> showDiceRollDialog());

        // Initialize Board and Render it
        gameBoard = new Board();
        
        // Ensure mapContainer has size layout pass before rendering, or run later
        javafx.application.Platform.runLater(() -> {
            BoardRenderer renderer = new BoardRenderer();
            renderer.render(gameBoard, mapContainer);
        });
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

        diceBox.getChildren().add(dotsPane);
    }

    private void showDiceRollDialog() {
        javafx.scene.control.Dialog<int[]> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Lempar Dadu");
        dialog.setHeaderText("Pilih mode pelemparan dadu untuk pengujian:");

        javafx.scene.control.ButtonType randomBtnType = new javafx.scene.control.ButtonType("Lempar Acak", javafx.scene.control.ButtonBar.ButtonData.LEFT);
        javafx.scene.control.ButtonType manualBtnType = new javafx.scene.control.ButtonType("Tetapkan Manual", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(randomBtnType, manualBtnType, javafx.scene.control.ButtonType.CANCEL);

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        javafx.scene.control.Spinner<Integer> dice1Spinner = new javafx.scene.control.Spinner<>(1, 6, 1);
        javafx.scene.control.Spinner<Integer> dice2Spinner = new javafx.scene.control.Spinner<>(1, 6, 1);
        
        // Memungkinkan edit langsung dari keyboard
        dice1Spinner.setEditable(true);
        dice2Spinner.setEditable(true);

        grid.add(new javafx.scene.control.Label("Hasil Dadu 1:"), 0, 0);
        grid.add(dice1Spinner, 1, 0);
        grid.add(new javafx.scene.control.Label("Hasil Dadu 2:"), 0, 1);
        grid.add(dice2Spinner, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == manualBtnType) {
                return new int[]{dice1Spinner.getValue(), dice2Spinner.getValue()};
            } else if (dialogButton == randomBtnType) {
                java.util.Random rand = new java.util.Random();
                return new int[]{rand.nextInt(6) + 1, rand.nextInt(6) + 1};
            }
            return null;
        });

        java.util.Optional<int[]> result = dialog.showAndWait();
        result.ifPresent(diceResult -> {
            renderDiceFace(dice1Box, diceResult[0]);
            renderDiceFace(dice2Box, diceResult[1]);
            
            String msg = "Melempar dadu dan mendapatkan angka " + (diceResult[0] + diceResult[1]) + " (" + diceResult[0] + " + " + diceResult[1] + ").";
            logbookList.getItems().add(0, msg);
        });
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
                    Insets.EMPTY);

            double customTileSize = 128.0;
            BackgroundSize backgroundSize = new BackgroundSize(
                    customTileSize,
                    customTileSize,
                    false,
                    false,
                    false,
                    false);

            BackgroundImage backgroundImage = new BackgroundImage(
                    waterTile,
                    BackgroundRepeat.REPEAT,
                    BackgroundRepeat.REPEAT,
                    BackgroundPosition.DEFAULT,
                    backgroundSize);

            oceanBackground.setBackground(new Background(
                    new BackgroundFill[] { fallbackFill },
                    new BackgroundImage[] { backgroundImage }));

        } catch (Exception e) {
            System.err.println("Gagal memuat asset background: " + e.getMessage());
            oceanBackground.setStyle("-fx-background-color: #2b5c8f;");
        }
    }

    private void updateActionButtonsState() {
        // Pembangunan pipa: 1 kayu + 1 brick
        boolean canBuildPipe = playerWood >= 1 && playerBrick >= 1;
        buildPipeBtn.setDisable(!canBuildPipe);
        setupResourceTooltip(buildPipeWrapper, 1, 1, 0, 0, 0);

        // Pembangunan pos pantau: 1 kayu + 1 brick + 1 pisang + 1 wheat
        boolean canBuildPos = playerWood >= 1 && playerBrick >= 1 && playerBanana >= 1 && playerWheat >= 1;
        buildPosBtn.setDisable(!canBuildPos);
        setupResourceTooltip(buildPosWrapper, 1, 1, 1, 1, 0);

        // Pembangunan lab: 3 ore + 2 wheat
        boolean canBuildLab = playerOre >= 3 && playerWheat >= 2;
        buildLabBtn.setDisable(!canBuildLab);
        setupResourceTooltip(buildLabWrapper, 0, 0, 0, 2, 3);

        // Tukar dengan kartu temuan: 1 ore + 1 pisang + 1 wheat
        boolean canBuyDevCard = playerOre >= 1 && playerBanana >= 1 && playerWheat >= 1;
        devCardBtn.setDisable(!canBuyDevCard);
        setupResourceTooltip(devCardWrapper, 0, 0, 1, 1, 1);
    }

    private void setupResourceTooltip(javafx.scene.Node wrapperNode, int reqWood, int reqBrick, int reqBanana, int reqWheat, int reqOre) {
        HBox hbox = new HBox(8);
        hbox.setPadding(new Insets(8));
        hbox.setStyle("-fx-background-color: #d19f68; -fx-border-color: #8b5a2b; -fx-border-width: 2; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        int tempWood = playerWood;
        for (int i = 0; i < reqWood; i++) {
            hbox.getChildren().add(createResourceCard("wood", tempWood > 0));
            tempWood--;
        }
        
        int tempBrick = playerBrick;
        for (int i = 0; i < reqBrick; i++) {
            hbox.getChildren().add(createResourceCard("brick", tempBrick > 0));
            tempBrick--;
        }
        
        int tempBanana = playerBanana;
        for (int i = 0; i < reqBanana; i++) {
            hbox.getChildren().add(createResourceCard("banana", tempBanana > 0));
            tempBanana--;
        }
        
        int tempWheat = playerWheat;
        for (int i = 0; i < reqWheat; i++) {
            hbox.getChildren().add(createResourceCard("wheat", tempWheat > 0));
            tempWheat--;
        }
        
        int tempOre = playerOre;
        for (int i = 0; i < reqOre; i++) {
            hbox.getChildren().add(createResourceCard("ore", tempOre > 0));
            tempOre--;
        }

        Tooltip tooltip = new Tooltip();
        tooltip.setGraphic(hbox);
        tooltip.setShowDelay(Duration.millis(200));
        
        // Remove old tooltip if any, then install the new one
        Tooltip.install(wrapperNode, tooltip);
    }

    private Pane createResourceCard(String resourceName, boolean isAvailable) {
        javafx.scene.image.ImageView img = new javafx.scene.image.ImageView(new Image(getClass().getResourceAsStream("/assets/" + resourceName + "-card.png")));
        img.setFitWidth(40);
        img.setFitHeight(60);
        
        if (!isAvailable) {
            javafx.scene.effect.ColorAdjust missingEffect = new javafx.scene.effect.ColorAdjust();
            missingEffect.setSaturation(-0.8);
            missingEffect.setBrightness(-0.3);
            img.setEffect(missingEffect);
        }
        
        Pane pane = new Pane(img);
        pane.setPrefSize(40, 60);
        // optional: give it a slight drop shadow or border to match other cards if needed
        pane.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 3, 0, 0, 2);");
        
        return pane;
    }
}
