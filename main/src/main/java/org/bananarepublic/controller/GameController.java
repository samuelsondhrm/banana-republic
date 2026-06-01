package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.geometry.Insets;
import javafx.scene.paint.Color;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;
import javafx.beans.binding.Bindings;
import javafx.scene.image.ImageView;
import javafx.scene.Node;
import javafx.geometry.Pos;
import java.io.IOException;
import javafx.scene.effect.ColorAdjust;
import org.bananarepublic.api.model.ResourceType;
import org.bananarepublic.viewmodel.PlayerViewModel;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import org.bananarepublic.core.board.ConcreteBoard;
import org.bananarepublic.view.BoardRenderer;
import org.bananarepublic.view.SceneRouter;
import org.bananarepublic.viewmodel.GameViewModel;
import org.bananarepublic.controller.components.PlayerCardController;
import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.model.PlayerStrategy;

public class GameController extends BaseController {

    private GameViewModel gameVM;
    private ConcreteBoard gameBoard;
    private PopupManager popupManager;
    private BoardRenderer boardRenderer;

    @FXML
    private StackPane rootPane;
    @FXML
    private Pane oceanBackground;

    @FXML
    private org.bananarepublic.controller.components.BankPanelController bankPanelController;
    @FXML
    private org.bananarepublic.controller.components.LogbookPanelController logbookPanelController;
    @FXML
    private org.bananarepublic.controller.components.DicePanelController dicePanelController;

    @FXML
    private Button settingsBtn;
    @FXML
    private Pane mapContainer;

    @FXML
    private VBox playerCardsVBox; // container player cards

    @FXML
    private Button revealSecretBtn;
    @FXML
    private HBox playerHandBox;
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
        // Ambil GameViewModel dari context
        gameVM = AppSession.getInstance().getGameViewModel();

        popupManager = new PopupManager(rootPane, gameVM, playerHandBox);
        boardRenderer = new BoardRenderer(gameVM);

        renderOceanBackground();
        javafx.beans.value.ChangeListener<Number> resizeListener = (obs, oldVal, newVal) -> {
            if (mapContainer.getWidth() > 0 && mapContainer.getHeight() > 0) {
                boardRenderer.render(gameVM.getBoard(), mapContainer);
            }
        };
        mapContainer.widthProperty().addListener(resizeListener);
        mapContainer.heightProperty().addListener(resizeListener);
        
        // Fallback initial render
        javafx.application.Platform.runLater(() -> {
            boardRenderer.render(gameVM.getBoard(), mapContainer);
        });

        bindToViewModel();
        setupTooltips();
        buildPlayerCards();
        setupDicePanel();
        setupEventHooks();

        org.bananarepublic.viewmodel.AudioManager.getInstance().playBgm("/audio/bgm.mp3");
    }

    private void setupDicePanel() {
        if (dicePanelController != null) {
            gameVM.diceResult1Property()
                    .addListener((obs, o, n) -> dicePanelController.renderDiceFace(1, n.intValue()));
            gameVM.diceResult2Property().addListener((obs, o, n) -> {
                dicePanelController.renderDiceFace(2, n.intValue());
                if (gameVM.diceResult1Property().get() + n.intValue() == 7) {
                    handleSevenRolled();
                }
            });
            dicePanelController.renderDiceFace(1, 6);
            dicePanelController.renderDiceFace(2, 6);
            dicePanelController.setOnDiceClicked(() -> popupManager.showDicePopup());
        }
    }

    private void setupEventHooks() {
        // Set up hook for steal targets
        gameVM.setOnStealTargetsFound(targets -> {
            popupManager.showSteal(targets);
        });

        // Set up listener for turn transition overlay
        gameVM.currentPlayerIdProperty().addListener((obs, oldId, newId) -> {
            if (newId.intValue() != -1) {
                PlayerViewModel nextPlayer = gameVM.getPlayerViewModels().stream()
                        .filter(p -> p.getPlayerId() == newId.intValue())
                        .findFirst().orElse(null);
                if (nextPlayer != null) {
                    popupManager.showTurnTransition(
                            "Turn Complete",
                            nextPlayer.nameProperty().get(),
                            nextPlayer.colorIdProperty().get(),
                            null);
                }
            }
        });

        // Debug key: Shift+S to preview StealPopup with dummy players
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(e -> {
                    if (e.getCode() == javafx.scene.input.KeyCode.S && e.isShiftDown()) {
                        popupManager.showSteal(gameVM.getPlayers());
                    }
                });
            }
        });
    }


    @FXML
    private void handleTrade() {
        playClickSfx();
        popupManager.showTrade();
    }


    private void bindToViewModel() {
        buildPipeBtn.disableProperty().bind(gameVM.canBuildRoadProperty().not());
        buildPosBtn.disableProperty().bind(gameVM.canBuildPostProperty().not());
        buildLabBtn.disableProperty().bind(gameVM.canBuildLabProperty().not());
        devCardBtn.disableProperty().bind(gameVM.canBuyDevCardProperty().not());
        revealSecretBtn.disableProperty().bind(gameVM.canDeclareVictoryProperty().not());

        gameVM.gameOverProperty().addListener((obs, oldV, newV) -> {
            if (newV) SceneRouter.getInstance().navigateTo(SceneRouter.Screen.END_GAME);
        });

        gameVM.boardChangedProperty().addListener((obs, o, n) ->
            javafx.application.Platform.runLater(() -> boardRenderer.render(gameVM.getBoard(), mapContainer))
        );

        timerLabel.textProperty().bind(Bindings.createStringBinding(() -> {
            int totalSeconds = gameVM.getTimer().secondsRemainingProperty().get();
            return String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60);
        }, gameVM.getTimer().secondsRemainingProperty()));

        if (logbookPanelController != null && logbookPanelController.getLogbookList() != null) {
            logbookPanelController.getLogbookList().setItems(gameVM.getLogbookViewModel().getEntries());
        }

        if (bankPanelController != null) {
            bankPanelController.bind(gameVM.getBankViewModel());
        }
    }

    private void setupTooltips() {
        installGraphicTooltip(buildPipeWrapper, buildPipeBtn, "wood-card.png", 1, "brick-card.png", 1);
        installGraphicTooltip(buildPosWrapper, buildPosBtn, "wood-card.png", 1, "brick-card.png", 1, "wheat-card.png",
                1, "banana-card.png", 1);
        installGraphicTooltip(buildLabWrapper, buildLabBtn, "wheat-card.png", 2, "ore-card.png", 3);
        installGraphicTooltip(devCardWrapper, devCardBtn, "wheat-card.png", 1, "banana-card.png", 1, "ore-card.png", 1);
        installTooltip(tradeBtn, "Trade (3:1 atau 2:1 di Pelabuhan)");
    }

    private void installGraphicTooltip(Node wrapper, Node btn, Object... args) {
        if (wrapper == null || btn == null)
            return;
        Tooltip tooltip = new Tooltip();

        HBox hbox = new HBox(3);
        hbox.setAlignment(Pos.CENTER);

        List<ImageView> cardViews = new ArrayList<>();
        List<ResourceType> cardTypes = new ArrayList<>();

        for (int i = 0; i < args.length; i += 2) {
            String imageName = (String) args[i];
            int count = (Integer) args[i + 1];
            ResourceType type = getResourceTypeByImage(imageName);

            for (int j = 0; j < count; j++) {
                ImageView imgView = new ImageView();
                try {
                    Image img = new Image(getClass().getResourceAsStream("/assets/" + imageName));
                    imgView.setImage(img);
                    imgView.setFitWidth(35);
                    imgView.setFitHeight(50);
                    imgView.setPreserveRatio(false);
                } catch (Exception e) {
                }

                hbox.getChildren().add(imgView);
                cardViews.add(imgView);
                cardTypes.add(type);
            }
        }

        tooltip.setGraphic(hbox);
        tooltip.setShowDelay(Duration.millis(100));
        tooltip.setStyle("-fx-background-color: transparent; -fx-padding: 0;");

        tooltip.setOnShowing(e -> {
            if (gameVM == null)
                return;
            PlayerViewModel pvm = gameVM.getPlayerViewModels().stream()
                    .filter(p -> p.getPlayerId() == gameVM.currentPlayerIdProperty().get())
                    .findFirst().orElse(null);
            if (pvm == null)
                return;

            Map<ResourceType, Integer> currentCounts = new HashMap<>();
            for (ResourceType t : ResourceType.values()) {
                currentCounts.put(t, pvm.getResourceCount(t));
            }

            for (int i = 0; i < cardViews.size(); i++) {
                ImageView view = cardViews.get(i);
                ResourceType type = cardTypes.get(i);
                if (type == null)
                    continue;

                int remaining = currentCounts.get(type);
                if (remaining > 0) {
                    view.setEffect(null); // Colored
                    currentCounts.put(type, remaining - 1);
                } else {
                    ColorAdjust grayscale = new ColorAdjust();
                    grayscale.setSaturation(-1.0);
                    view.setEffect(grayscale); // Grayscaled
                }
            }
        });

        Tooltip.install(wrapper, tooltip);
        Tooltip.install(btn, tooltip);
    }

    private ResourceType getResourceTypeByImage(String imageName) {
        if (imageName.contains("wood"))
            return ResourceType.WOOD;
        if (imageName.contains("brick"))
            return ResourceType.BRICK;
        if (imageName.contains("wheat"))
            return ResourceType.GRAIN;
        if (imageName.contains("ore"))
            return ResourceType.ORE;
        if (imageName.contains("banana"))
            return ResourceType.BANANA;
        return null;
    }

    private void installTooltip(Node target, String text) {
        if (target == null)
            return;
        Tooltip tooltip = new Tooltip(text);
        tooltip.setShowDelay(Duration.millis(200));
        tooltip.setStyle(
                "-fx-font-size: 14px; -fx-background-color: #3e2723; -fx-text-fill: #ffecb3; -fx-padding: 5px;");
        Tooltip.install(target, tooltip);
    }

    private void buildPlayerCards() {
        if (playerCardsVBox != null) {
            playerCardsVBox.getChildren().clear();
            for (PlayerViewModel pvm : gameVM.getPlayerViewModels()) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/components/PlayerCard.fxml"));
                    Parent card = loader.load();
                    PlayerCardController pcc = loader.getController();
                    pcc.bind(pvm);
                    playerCardsVBox.getChildren().add(card);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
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
            BackgroundFill fallbackFill = new BackgroundFill(Color.web("#2b5c8f"), CornerRadii.EMPTY, Insets.EMPTY);
            double customTileSize = 128.0;
            BackgroundSize backgroundSize = new BackgroundSize(customTileSize, customTileSize, false, false, false,
                    false);
            BackgroundImage backgroundImage = new BackgroundImage(waterTile, BackgroundRepeat.REPEAT,
                    BackgroundRepeat.REPEAT, BackgroundPosition.DEFAULT, backgroundSize);
            oceanBackground.setBackground(
                    new Background(new BackgroundFill[] { fallbackFill }, new BackgroundImage[] { backgroundImage }));
        } catch (Exception e) {
            System.err.println("Gagal memuat asset background: " + e.getMessage());
            oceanBackground.setStyle("-fx-background-color: #2b5c8f;");
        }
    }

    @FXML
    private void handleBuildPipe() {
        playClickSfx();
        gameVM.enterBuildRoadMode();
    }

    @FXML
    private void handleBuildPos() {
        playClickSfx();
        gameVM.enterBuildPostMode();
    }

    @FXML
    private void handleBuildLab() {
        playClickSfx();
        gameVM.enterBuildLabMode();
    }

    @FXML
    private void handleEndTurn() {
        playClickSfx();
        gameVM.endTurn();
    }

    @FXML
    private void handleRevealSecret() {
        playClickSfx();
        gameVM.declareVictory();
    }

    @FXML
    private void handleRollDice() {
        playClickSfx();
        gameVM.rollDice();
    }

    @FXML
    private void handleSettingsClick() {
        playClickSfx();
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/screens/SettingsPopup.fxml"));
            javafx.scene.Parent popup = loader.load();

            SettingsPopupController controller = loader.getController();
            controller.setListener(new org.bananarepublic.controller.SettingsPopupListener() {
                @Override
                public void onSaveRequested(int slotIndex) {
                    // TODO: Blocked — waiting for GameSnapshotJsonMapper.toJson() from data team.
                    // When available: GameSnapshotSaver.save(slotIndex, gameVM) → call toJson()
                    gameVM.getLogbookViewModel().addEntry("Save: not yet implemented (pending data team)");
                    rootPane.getChildren().remove(popup);
                }

                @Override
                public void onPluginLoadRequested(java.io.File file) {
                    javafx.scene.control.TextInputDialog dialog = new javafx.scene.control.TextInputDialog(
                            "org.bananarepublic.plugin.bot.ExampleBot");
                    dialog.setTitle("Load Bot Strategy");
                    dialog.setHeaderText("Enter the bot class name:");
                    dialog.setContentText("Fully-qualified class name:");

                    dialog.showAndWait().ifPresent(className -> {
                        try {
                            PlayerStrategy strategy = org.bananarepublic.loader.PluginLoader.loadPlugin(
                                    file, className, PlayerStrategy.class);

                            AppSession.getInstance().setLoadedBotStrategy(strategy);
                            gameVM.getLogbookViewModel().addEntry("Bot plugin loaded: " + className);
                        } catch (ClassCastException e) {
                            gameVM.getLogbookViewModel()
                                    .addEntry("❌ Plugin does not implement PlayerStrategy: " + className);
                        } catch (Exception e) {
                            gameVM.getLogbookViewModel().addEntry("❌ Plugin load failed: " + e.getMessage());
                        }
                    });
                    rootPane.getChildren().remove(popup);
                }

                @Override
                public void onVolumeApplyRequested(double master, double music, double sfx) {
                    org.bananarepublic.viewmodel.VolumeSettings settings = org.bananarepublic.viewmodel.VolumeSettings
                            .getInstance();
                    settings.setMasterVolume(master / 100.0);
                    settings.setMusicVolume(music / 100.0);
                    settings.setSfxVolume(sfx / 100.0);
                    System.out
                            .println("Volume applied and saved: Master=" + master + " Music=" + music + " SFX=" + sfx);
                    rootPane.getChildren().remove(popup);
                }
            });
            controller.setCloseCallback(() -> rootPane.getChildren().remove(popup));

            rootPane.getChildren().add(popup);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    private void handleSevenRolled() {
        List<PlayerViewModel> discardQueue = gameVM.getDiscardCandidates();
        int activeId = gameVM.currentPlayerIdProperty().get();

        if (!discardQueue.isEmpty()) {
            gameVM.processDiscardQueue(
                discardQueue,
                0,
                (player, onDone) -> popupManager.showDiscard(player, onDone),
                (msg, name, colorHex, onReady) -> popupManager.showTurnTransition(msg, name, colorHex, onReady),
                () -> {
                    // Return device to active player if they were not the last one to discard
                    PlayerViewModel currentActive = gameVM.getPlayerViewModels().stream()
                            .filter(p -> p.getPlayerId() == activeId)
                            .findFirst().orElse(null);

                    PlayerViewModel lastDiscarder = discardQueue.get(discardQueue.size() - 1);
                    if (currentActive != null && lastDiscarder.getPlayerId() != activeId) {
                        popupManager.showTurnTransition(
                                "Robber Movement Handover",
                                currentActive.nameProperty().get(),
                                currentActive.colorIdProperty().get(),
                                () -> popupManager.showNimonUngu(() -> {
                                    gameVM.interactionModeProperty().set(org.bananarepublic.viewmodel.BoardInteractionMode.MOVING_ROBBER);
                                })
                        );
                    } else {
                        popupManager.showNimonUngu(() -> {
                            gameVM.interactionModeProperty().set(org.bananarepublic.viewmodel.BoardInteractionMode.MOVING_ROBBER);
                        });
                    }
                }
            );
        } else {
            popupManager.showNimonUngu(() -> {
                gameVM.interactionModeProperty().set(org.bananarepublic.viewmodel.BoardInteractionMode.MOVING_ROBBER);
            });
        }
    }
}
