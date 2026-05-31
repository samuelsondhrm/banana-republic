package org.bananarepublic.controller;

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
import org.bananarepublic.view.SceneRouter;

public class GameController {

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

        dice1Box.setOnMouseClicked(e -> showDicePopup());
        dice2Box.setOnMouseClicked(e -> showDicePopup());

        // Initialize Board and Render it
        gameBoard = new Board();
        
        // Ensure mapContainer has size layout pass before rendering, or run later
        javafx.application.Platform.runLater(() -> {
            BoardRenderer renderer = new BoardRenderer();
            renderer.render(gameBoard, mapContainer);
        });

        // Play Background Music
        org.bananarepublic.viewmodel.AudioManager.getInstance().playBgm("/audio/bgm.mp3");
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

    @FXML
    private void handleRevealSecret() {
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.END_GAME);
    }

    @FXML
    private void handleSettingsClick() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/screens/SettingsPopup.fxml"));
            javafx.scene.Parent popup = loader.load();
            
            SettingsPopupController controller = loader.getController();
            controller.setListener(new org.bananarepublic.controller.SettingsPopupListener() {
                @Override
                public void onSaveRequested(int slotIndex) {
                    System.out.println("Save requested from game: " + slotIndex);
                    rootPane.getChildren().remove(popup);
                }
                @Override
                public void onPluginLoadRequested(java.io.File file) {
                    System.out.println("Plugin load from game: " + file);
                    rootPane.getChildren().remove(popup);
                }
                @Override
                public void onVolumeApplyRequested(double master, double music, double sfx) {
                    org.bananarepublic.viewmodel.VolumeSettings settings = org.bananarepublic.viewmodel.VolumeSettings.getInstance();
                    settings.setMasterVolume(master / 100.0);
                    settings.setMusicVolume(music / 100.0);
                    settings.setSfxVolume(sfx / 100.0);
                    System.out.println("Volume applied and saved: Master=" + master + " Music=" + music + " SFX=" + sfx);
                    rootPane.getChildren().remove(popup);
                }
            });
            controller.setCloseCallback(() -> rootPane.getChildren().remove(popup));

            rootPane.getChildren().add(popup);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    private void showDicePopup() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/screens/DicePopup.fxml"));
            javafx.scene.Parent popup = loader.load();
            
            org.bananarepublic.controller.DicePopupController controller = loader.getController();
            controller.setListener(new org.bananarepublic.controller.DicePopupController.DicePopupListener() {
                @Override
                public void onManualRoll(int d1, int d2) {
                    renderDiceFace(dice1Box, d1);
                    renderDiceFace(dice2Box, d2);
                    org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/dice-sfx.mp3");
                }

                @Override
                public void onRandomRoll() {
                    int d1 = (int)(Math.random() * 6) + 1;
                    int d2 = (int)(Math.random() * 6) + 1;
                    renderDiceFace(dice1Box, d1);
                    renderDiceFace(dice2Box, d2);
                    org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/dice-sfx.mp3");
                }
            });
            controller.setCloseCallback(() -> rootPane.getChildren().remove(popup));

            rootPane.getChildren().add(popup);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }
}
