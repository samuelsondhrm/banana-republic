package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.animation.PauseTransition;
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
import org.bananarepublic.api.model.TradeOffer;
import org.bananarepublic.api.model.Response;
import org.bananarepublic.viewmodel.PlayerViewModel;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import org.bananarepublic.view.BoardRenderer;
import org.bananarepublic.view.SceneRouter;
import org.bananarepublic.viewmodel.GameViewModel;
import org.bananarepublic.controller.components.PlayerCardController;
import org.bananarepublic.api.model.PlayerStrategy;

public class GameController extends BaseController {

    private GameViewModel gameVM;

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
    private Label woodCountLabel;
    @FXML
    private Label brickCountLabel;
    @FXML
    private Label bananaCountLabel;
    @FXML
    private Label wheatCountLabel;
    @FXML
    private Label oreCountLabel;
    @FXML
    private Pane devCardHandPane;
    @FXML
    private Label devCardHandLabel;
    @FXML
    private Pane longestRoadHandPane;
    @FXML
    private Pane largestArmyHandPane;
    @FXML
    private Label timerLabel;
    @FXML
    private Label turnLabel;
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
        if (gameVM == null) {
            List<org.bananarepublic.core.game.DefaultGameSetup.PlayerConfig> configs = new ArrayList<>();
            configs.add(new org.bananarepublic.core.game.DefaultGameSetup.PlayerConfig(0, "Kebin", "#C0392B", "Red"));
            configs.add(new org.bananarepublic.core.game.DefaultGameSetup.PlayerConfig(1, "Gro", "#2980B9", "Blue"));
            configs.add(
                    new org.bananarepublic.core.game.DefaultGameSetup.PlayerConfig(2, "Stewart", "#E67E22", "Orange"));
            org.bananarepublic.api.model.GameState defaultState = new org.bananarepublic.core.game.GameContext(
                    new org.bananarepublic.core.game.DefaultGameSetup(configs, 42L));
            gameVM = new GameViewModel(defaultState);
        }

        renderOceanBackground();
        javafx.beans.value.ChangeListener<Number> resizeListener = (obs, oldVal, newVal) -> {
            if (mapContainer.getWidth() > 0 && mapContainer.getHeight() > 0) {
                BoardRenderer renderer = new BoardRenderer(gameVM);
                renderer.render(gameVM.getBoard(), mapContainer);
            }
        };
        mapContainer.widthProperty().addListener(resizeListener);
        mapContainer.heightProperty().addListener(resizeListener);

        // Fallback initial render
        javafx.application.Platform.runLater(() -> {
            BoardRenderer renderer = new BoardRenderer(gameVM);
            renderer.render(gameVM.getBoard(), mapContainer);
        });

        bindToViewModel();
        setupTooltips();
        buildPlayerCards();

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
            dicePanelController.setOnDiceClicked(() -> showDicePopup());
        }

        // Set up hook for steal targets
        gameVM.setOnStealTargetsFound(targets -> {
            showStealPopup(targets);
        });

        // Set up listener for turn transition overlay
        gameVM.currentPlayerIdProperty().addListener((obs, oldId, newId) -> {
            if (newId.intValue() != -1) {
                PlayerViewModel nextPlayer = gameVM.getPlayerViewModels().stream()
                        .filter(p -> p.getPlayerId() == newId.intValue())
                        .findFirst().orElse(null);
                if (nextPlayer != null) {
                    PlayerStrategy strategy = gameVM.getBotStrategies().get(newId.intValue());
                    if (strategy != null) {
                        showTurnTransitionOverlay(
                                "Turn Complete (Bot)",
                                nextPlayer.nameProperty().get(),
                                nextPlayer.colorIdProperty().get(),
                                () -> triggerBotTurn(strategy));
                    } else {
                        showTurnTransitionOverlay(
                                "Turn Complete",
                                nextPlayer.nameProperty().get(),
                                nextPlayer.colorIdProperty().get());
                    }
                }
            }
        });

        // Trigger bot turn if the starting player is a Bot
        int initialPlayerId = gameVM.currentPlayerIdProperty().get();
        if (initialPlayerId != -1) {
            PlayerStrategy strategy = gameVM.getBotStrategies().get(initialPlayerId);
            if (strategy != null) {
                PlayerViewModel firstPlayer = gameVM.getPlayerViewModels().stream()
                        .filter(p -> p.getPlayerId() == initialPlayerId)
                        .findFirst().orElse(null);
                if (firstPlayer != null) {
                    javafx.application.Platform.runLater(() -> {
                        showTurnTransitionOverlay(
                                "Turn Start (Bot)",
                                firstPlayer.nameProperty().get(),
                                firstPlayer.colorIdProperty().get(),
                                () -> triggerBotTurn(strategy));
                    });
                }
            }
        }

        // Debug key: Shift+S to preview StealPopup with dummy players
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(e -> {
                    if (e.getCode() == javafx.scene.input.KeyCode.S && e.isShiftDown()) {
                        showStealPopup(gameVM.getPlayers());
                    }
                });
            }
        });

        org.bananarepublic.viewmodel.AudioManager.getInstance().playBgm("/audio/bgm.mp3");
    }

    @FXML
    private void handleTrade() {
        playClickSfx();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/TradePopup.fxml"));
            Parent popup = loader.load();

            TradePopupController controller = loader.getController();
            controller.init(gameVM, new TradePopupController.TradeCallback() {
                @Override
                public void onTradeToBank(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want) {
                    System.out.println("Bank trade selected: offer=" + offer + ", want=" + want);
                    TradeOffer tradeOffer = new TradeOffer(offer, want);
                    Response<Void> res = gameVM.acceptTrade(gameVM.getBank(), tradeOffer);
                    if (res.isSuccess()) {
                        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/trade-sfx.mp3");
                        showTradeResultPopup("TRADE SUCCESSFUL",
                                "Your trade with the bank has been processed successfully.", () -> {
                                });
                    } else {
                        showTradeResultPopup("TRADE FAILED", res.message(), () -> {
                        });
                    }
                    rootPane.getChildren().remove(popup);
                }

                @Override
                public void onTradeToPlayer(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want) {
                    System.out.println("Player trade selected: offer=" + offer + ", want=" + want);

                    int activeId = gameVM.currentPlayerIdProperty().get();
                    List<PlayerViewModel> capablePlayers = new ArrayList<>();
                    for (PlayerViewModel pvm : gameVM.getPlayerViewModels()) {
                        if (pvm.getPlayerId() != activeId && isPlayerCapableOfTrading(pvm, want)) {
                            capablePlayers.add(pvm);
                        }
                    }

                    if (capablePlayers.isEmpty()) {
                        showTradeResultPopup("TRADE IMPOSSIBLE", "No other players have the resources you requested.",
                                () -> {
                                });
                    } else {
                        boolean ok = true;
                        PlayerViewModel activePlayerVM = gameVM.getPlayerViewModels().stream()
                                .filter(p -> p.getPlayerId() == activeId)
                                .findFirst().orElse(null);
                        if (activePlayerVM != null) {
                            TradeOffer trade = new TradeOffer(offer, want);
                            Response<Void> res = gameVM.offerTrade(activePlayerVM.getCorePlayer(), trade);
                            if (!res.isSuccess()) {
                                showTradeResultPopup("TRADE FAILED", res.message(), () -> {
                                });
                                ok = false;
                            }
                        } else {
                            ok = false;
                        }

                        if (ok) {
                            if (capablePlayers.size() == 1) {
                                PlayerViewModel targetPlayer = capablePlayers.get(0);
                                showTradeIncomingPopup(
                                        gameVM.currentPlayerNameProperty().get(),
                                        targetPlayer.nameProperty().get(),
                                        targetPlayer.colorIdProperty().get(),
                                        offer,
                                        want,
                                        targetPlayer);
                            } else {
                                showPlayerSelectPopup(offer, want, capablePlayers);
                            }
                        }
                    }

                    rootPane.getChildren().remove(popup);
                }

                @Override
                public void onClosed() {
                    System.out.println("Trade popup closed");
                }
            });

            rootPane.getChildren().add(popup);
        } catch (IOException e) {
            System.err.println("Error showing TradePopup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean isPlayerCapableOfTrading(PlayerViewModel player, Map<ResourceType, Integer> want) {
        for (Map.Entry<ResourceType, Integer> entry : want.entrySet()) {
            ResourceType type = entry.getKey();
            int countNeeded = entry.getValue();
            if (countNeeded > 0) {
                if (player.getResourceCount(type) < countNeeded) {
                    return false;
                }
            }
        }
        return true;
    }

    private void showPlayerSelectPopup(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want,
            List<PlayerViewModel> capablePlayers) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/PlayerSelectPopup.fxml"));
            Parent popup = loader.load();

            PlayerSelectPopupController controller = loader.getController();
            controller.setPlayers(capablePlayers);
            controller.setSelectionCallback(targetPlayer -> {
                showTradeIncomingPopup(
                        gameVM.currentPlayerNameProperty().get(),
                        targetPlayer.nameProperty().get(),
                        targetPlayer.colorIdProperty().get(),
                        offer,
                        want,
                        targetPlayer);
            });
            controller.setCloseCallback(() -> {
            });

            rootPane.getChildren().add(popup);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void executePlayerTrade(String player1Name, String player2Name, Map<ResourceType, Integer> player1Give,
            Map<ResourceType, Integer> player1Want) {
        PlayerViewModel p1 = gameVM.getPlayerViewModels().stream()
                .filter(p -> p.nameProperty().get().equals(player1Name))
                .findFirst().orElse(null);
        PlayerViewModel p2 = gameVM.getPlayerViewModels().stream()
                .filter(p -> p.nameProperty().get().equals(player2Name))
                .findFirst().orElse(null);

        if (p1 != null && p2 != null) {
            TradeOffer trade = new TradeOffer(player1Give, player1Want);
            Response<Void> res = gameVM.acceptTrade(p2.getCorePlayer(), trade);
            if (!res.isSuccess()) {
                System.err.println("Trade accept failed in GameContext: " + res.message());
            }
        }
    }

    private void showTradeIncomingPopup(String proposerName, String responderName, String responderColorHex,
            Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want,
            PlayerViewModel targetPlayer) {
        showTurnTransitionOverlay("Trade Handover", responderName, responderColorHex, () -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/TradeIncomingPopup.fxml"));
                Parent popup = loader.load();

                TradeIncomingPopupController controller = loader.getController();
                PlayerViewModel proposerPlayer = gameVM.getPlayerViewModels().stream()
                        .filter(p -> p.nameProperty().get().equals(proposerName))
                        .findFirst().orElse(null);
                String proposerColorHex = proposerPlayer != null ? proposerPlayer.colorIdProperty().get() : "#000000";

                controller.init(proposerColorHex, responderColorHex, offer, want,
                        new TradeIncomingPopupController.IncomingTradeCallback() {
                            @Override
                            public void onAccept() {
                                // Execute trade
                                executePlayerTrade(proposerName, responderName, offer, want);

                                showTurnTransitionOverlay("Trade Outcome Handover", proposerName, proposerColorHex,
                                        () -> {
                                            showTradeResultPopup("TRADE ACCEPTED",
                                                    "The trade proposal was accepted by " + responderName + "!", () -> {
                                                    });
                                        });
                            }

                            @Override
                            public void onReject() {
                                PlayerViewModel proposerPlayer = gameVM.getPlayerViewModels().stream()
                                        .filter(p -> p.nameProperty().get().equals(proposerName))
                                        .findFirst().orElse(null);
                                if (proposerPlayer != null) {
                                    gameVM.rejectTrade(proposerPlayer.getCorePlayer(), new TradeOffer(offer, want));
                                }
                                showTurnTransitionOverlay("Trade Outcome Handover", proposerName, proposerColorHex,
                                        () -> {
                                            showTradeResultPopup("TRADE REJECTED",
                                                    "Your trade proposal was rejected by " + responderName + ".",
                                                    () -> {
                                                    });
                                        });
                            }

                            @Override
                            public void onCounterOffer() {
                                showCounterOfferPopup(targetPlayer, offer, want, proposerName);
                            }
                        });

                rootPane.getChildren().add(popup);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void showCounterOfferPopup(PlayerViewModel counterPlayer,
            Map<ResourceType, Integer> initialWantByProposer,
            Map<ResourceType, Integer> initialOfferByProposer,
            String proposerName) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/CounterOfferPopup.fxml"));
            Parent popup = loader.load();

            PlayerViewModel proposerPlayer = gameVM.getPlayerViewModels().stream()
                    .filter(p -> p.nameProperty().get().equals(proposerName))
                    .findFirst().orElse(null);

            CounterOfferPopupController controller = loader.getController();
            controller.init(counterPlayer, proposerPlayer, initialWantByProposer, initialOfferByProposer,
                    new CounterOfferPopupController.CounterOfferCallback() {
                        @Override
                        public void onSubmit(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want) {
                            String proposerColor = proposerPlayer != null ? proposerPlayer.colorIdProperty().get()
                                    : "#000000";
                            String counterColor = counterPlayer.colorIdProperty().get();
                            showTurnTransitionOverlay("Counter Offer Handover", proposerName, proposerColor, () -> {
                                showTradeResultPopupWithCounterOffer(counterPlayer.nameProperty().get(), counterColor,
                                        proposerColor, offer, want, proposerName, counterPlayer.nameProperty().get());
                            });
                        }

                        @Override
                        public void onClosed() {
                        }
                    });

            rootPane.getChildren().add(popup);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showTradeResultPopup(String title, String message, Runnable onOk) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/TradeResultPopup.fxml"));
            Parent popup = loader.load();

            TradeResultPopupController controller = loader.getController();
            controller.setupStatus(title, message, onOk);

            rootPane.getChildren().add(popup);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showTradeResultPopupWithCounterOffer(String counterPlayerName,
            String counterPlayerColorHex,
            String myPlayerColorHex,
            Map<ResourceType, Integer> offer,
            Map<ResourceType, Integer> want,
            String proposerName,
            String responderName) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/TradeResultPopup.fxml"));
            Parent popup = loader.load();

            TradeResultPopupController controller = loader.getController();
            controller.setupCounterOffer(counterPlayerName, counterPlayerColorHex, myPlayerColorHex, offer, want,
                    () -> {
                        String otherPlayerName = counterPlayerName.equals(proposerName) ? responderName : proposerName;
                        executePlayerTrade(counterPlayerName, otherPlayerName, offer, want);

                        showTurnTransitionOverlay("Trade Complete Handover", counterPlayerName, counterPlayerColorHex,
                                () -> {
                                    showTradeResultPopup("TRADE SUCCESSFUL",
                                            "The counter offer was accepted! Trade complete.", () -> {
                                            });
                                });
                    },
                    () -> {
                        PlayerViewModel proposerPlayer = gameVM.getPlayerViewModels().stream()
                                .filter(p -> p.nameProperty().get().equals(counterPlayerName))
                                .findFirst().orElse(null);
                        if (proposerPlayer != null) {
                            gameVM.rejectTrade(proposerPlayer.getCorePlayer(), new TradeOffer(offer, want));
                        }
                        showTurnTransitionOverlay("Trade Canceled Handover", counterPlayerName, counterPlayerColorHex,
                                () -> {
                                    showTradeResultPopup("TRADE REJECTED", "The counter offer was rejected.", () -> {
                                    });
                                });
                    },
                    () -> {
                        String otherPlayerName = counterPlayerName.equals(proposerName) ? responderName : proposerName;

                        PlayerViewModel otherPlayerVM = gameVM.getPlayerViewModels().stream()
                                .filter(p -> p.nameProperty().get().equals(otherPlayerName))
                                .findFirst().orElse(null);

                        if (otherPlayerVM != null) {
                            showCounterOfferPopup(otherPlayerVM, want, offer, counterPlayerName);
                        }
                    });

            rootPane.getChildren().add(popup);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showTurnTransitionOverlay(String message, String playerName, String playerColorHex,
            Runnable customCallback) {
        try {
            if (playerHandBox != null) {
                playerHandBox.setVisible(false);
            }
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/TurnTransitionOverlay.fxml"));
            Parent overlay = loader.load();

            TurnTransitionOverlayController controller = loader.getController();
            controller.setup(message, playerName, playerColorHex, () -> {
                if (playerHandBox != null) {
                    playerHandBox.setVisible(true);
                }
                if (customCallback != null) {
                    customCallback.run();
                }
            });

            rootPane.getChildren().add(overlay);
            org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/turn-sfx.mp3");

            if (message.contains("Bot")) {
                PauseTransition pause = new PauseTransition(Duration.seconds(1));
                pause.setOnFinished(e -> {
                    rootPane.getChildren().remove(overlay);
                    if (playerHandBox != null) {
                        playerHandBox.setVisible(true);
                    }
                    if (customCallback != null) {
                        customCallback.run();
                    }
                });
                pause.play();
            }
        } catch (IOException e) {
            System.err.println("Error showing TurnTransitionOverlay: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showTurnTransitionOverlay(String message, String playerName, String playerColorHex) {
        showTurnTransitionOverlay(message, playerName, playerColorHex, null);
    }

    private void triggerBotTurn(PlayerStrategy strategy) {
        rootPane.setDisable(true);
        new Thread(() -> {
            try {
                strategy.takeTurn(gameVM.getGameState());
            } catch (Exception e) {
                System.err.println("Error running bot turn strategy: " + e.getMessage());
                e.printStackTrace();
            } finally {
                javafx.application.Platform.runLater(() -> {
                    gameVM.syncFromState();
                    rootPane.setDisable(false);
                });
            }
        }).start();
    }

    private void bindToViewModel() {
        buildPipeBtn.disableProperty().bind(gameVM.canBuildRoadProperty().not());
        buildPosBtn.disableProperty().bind(gameVM.canBuildPostProperty().not());
        buildLabBtn.disableProperty().bind(gameVM.canBuildLabProperty().not());
        devCardBtn.disableProperty().bind(gameVM.canBuyDevCardProperty().not());
        revealSecretBtn.visibleProperty().bind(gameVM.canDeclareVictoryProperty());
        revealSecretBtn.managedProperty().bind(gameVM.canDeclareVictoryProperty());
        tradeBtn.disableProperty().bind(gameVM.isTradePhaseProperty().not());
        endTurnBtn.disableProperty().bind(gameVM.canEndTurnProperty().not());

        gameVM.boardUpdatedProperty().addListener((obs, oldVal, newVal) -> {
            BoardRenderer renderer = new BoardRenderer(gameVM);
            renderer.render(gameVM.getBoard(), mapContainer);
        });

        gameVM.gameOverProperty().addListener((obs, oldV, newV) -> {
            if (newV)
                SceneRouter.getInstance().navigateTo(SceneRouter.Screen.END_GAME);
        });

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

        bindHandDisplay();
    }

    private void bindHandDisplay() {
        Runnable refreshHand = () -> {
            PlayerViewModel active = gameVM.getPlayerViewModels().stream()
                    .filter(p -> p.getPlayerId() == gameVM.currentPlayerIdProperty().get())
                    .findFirst().orElse(null);
            if (active == null)
                return;

            // Unbind previous active bindings to prevent leakage or overlaying binds
            woodCountLabel.textProperty().unbind();
            brickCountLabel.textProperty().unbind();
            bananaCountLabel.textProperty().unbind();
            wheatCountLabel.textProperty().unbind();
            oreCountLabel.textProperty().unbind();
            devCardHandLabel.textProperty().unbind();
            devCardHandPane.visibleProperty().unbind();
            devCardHandPane.managedProperty().unbind();
            longestRoadHandPane.visibleProperty().unbind();
            longestRoadHandPane.managedProperty().unbind();
            largestArmyHandPane.visibleProperty().unbind();
            largestArmyHandPane.managedProperty().unbind();
            turnLabel.textProperty().unbind();

            // Set badge background color to active player color
            String colorHex = active.colorIdProperty().get();
            String badgeStyle = "-fx-background-color: " + colorHex + "; -fx-background-radius: 0 4 0 24;";
            woodCountLabel.setStyle(badgeStyle);
            brickCountLabel.setStyle(badgeStyle);
            bananaCountLabel.setStyle(badgeStyle);
            wheatCountLabel.setStyle(badgeStyle);
            oreCountLabel.setStyle(badgeStyle);
            devCardHandLabel.setStyle(badgeStyle);

            // Bind turn label text to active player's turn
            turnLabel.textProperty().bind(active.nameProperty().concat(" Turn"));

            // Bind resource counts
            woodCountLabel.textProperty().bind(Bindings.createStringBinding(
                    () -> String.valueOf(active.getResourceCount(ResourceType.WOOD)),
                    active.resourceCountProperty()));
            brickCountLabel.textProperty().bind(Bindings.createStringBinding(
                    () -> String.valueOf(active.getResourceCount(ResourceType.BRICK)),
                    active.resourceCountProperty()));
            bananaCountLabel.textProperty().bind(Bindings.createStringBinding(
                    () -> String.valueOf(active.getResourceCount(ResourceType.BANANA)),
                    active.resourceCountProperty()));
            wheatCountLabel.textProperty().bind(Bindings.createStringBinding(
                    () -> String.valueOf(active.getResourceCount(ResourceType.GRAIN)),
                    active.resourceCountProperty()));
            oreCountLabel.textProperty().bind(Bindings.createStringBinding(
                    () -> String.valueOf(active.getResourceCount(ResourceType.ORE)),
                    active.resourceCountProperty()));

            // Dev card & Special cards bindings
            devCardHandLabel.textProperty().bind(active.devCardCountProperty().asString());
            devCardHandPane.visibleProperty().bind(active.devCardCountProperty().greaterThan(0));
            devCardHandPane.managedProperty().bind(active.devCardCountProperty().greaterThan(0));

            longestRoadHandPane.visibleProperty().bind(active.hasLongestRoadProperty());
            longestRoadHandPane.managedProperty().bind(active.hasLongestRoadProperty());
            largestArmyHandPane.visibleProperty().bind(active.hasLargestArmyProperty());
            largestArmyHandPane.managedProperty().bind(active.hasLargestArmyProperty());
        };

        refreshHand.run();
        gameVM.currentPlayerIdProperty().addListener((obs, o, n) -> refreshHand.run());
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
                    pcc.bind(pvm, gameVM.currentPlayerIdProperty());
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
    private void handleDevCard() {
        playClickSfx();
        gameVM.buyDevCard();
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
                    try {

                        org.bananarepublic.data.GameSnapshot.TurnPhase phase = gameVM.isTradePhaseProperty().get()
                                ? org.bananarepublic.data.GameSnapshot.TurnPhase.TRADE_BUILD
                                : org.bananarepublic.data.GameSnapshot.TurnPhase.ROLL_DICE;
                        org.bananarepublic.data.GameSaveService.saveGameToSlot(
                                slotIndex,
                                gameVM.getGameContext(),
                                phase,
                                gameVM.getTimer().getSecondsRemaining(),
                                false,
                                true);
                        gameVM.getLogbookViewModel().addEntry("Game saved to slot " + (slotIndex + 1));
                    } catch (Exception e) {
                        gameVM.getLogbookViewModel().addEntry("Save failed: " + e.getMessage());
                    }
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

    private void showDicePopup() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/screens/DicePopup.fxml"));
            javafx.scene.Parent popup = loader.load();

            org.bananarepublic.controller.DicePopupController controller = loader.getController();
            controller.setListener(new org.bananarepublic.controller.DicePopupController.DicePopupListener() {
                @Override
                public void onManualRoll(int d1, int d2) {
                    gameVM.rollDice(d1, d2);
                }

                @Override
                public void onRandomRoll() {
                    gameVM.rollDice();
                }
            });
            controller.setCloseCallback(() -> rootPane.getChildren().remove(popup));

            rootPane.getChildren().add(popup);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    private void showNimonUnguPopup() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/popups/NimonUnguPopup.fxml"));
            javafx.scene.Parent popup = loader.load();

            org.bananarepublic.controller.NimonUnguPopupController controller = loader.getController();
            controller.setOnOkCallback(() -> {
                gameVM.interactionModeProperty().set(org.bananarepublic.viewmodel.BoardInteractionMode.MOVING_ROBBER);
            });
            controller.setCloseCallback(() -> rootPane.getChildren().remove(popup));

            rootPane.getChildren().add(popup);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    private void handleSevenRolled() {
        List<PlayerViewModel> discardQueue = new java.util.ArrayList<>();
        int activeId = gameVM.currentPlayerIdProperty().get();
        PlayerViewModel activePlayer = null;

        for (PlayerViewModel p : gameVM.getPlayerViewModels()) {
            if (p.resourceCountProperty().get() > 7) {
                if (p.getPlayerId() == activeId) {
                    activePlayer = p;
                } else {
                    discardQueue.add(p);
                }
            }
        }

        // Put active player first in queue to minimize device handover
        if (activePlayer != null) {
            discardQueue.add(0, activePlayer);
        }

        if (!discardQueue.isEmpty()) {
            processDiscardQueue(discardQueue, 0, () -> {
                // Return device to active player if they were not the last one to discard
                PlayerViewModel currentActive = gameVM.getPlayerViewModels().stream()
                        .filter(p -> p.getPlayerId() == activeId)
                        .findFirst().orElse(null);

                PlayerViewModel lastDiscarder = discardQueue.get(discardQueue.size() - 1);
                if (currentActive != null && lastDiscarder.getPlayerId() != activeId) {
                    showTurnTransitionOverlay(
                            "Robber Movement Handover",
                            currentActive.nameProperty().get(),
                            currentActive.colorIdProperty().get(),
                            () -> {
                                showNimonUnguPopup();
                            });
                } else {
                    showNimonUnguPopup();
                }
            });
        } else {
            showNimonUnguPopup();
        }
    }

    private void processDiscardQueue(List<PlayerViewModel> queue, int index, Runnable onComplete) {
        if (index >= queue.size()) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }

        PlayerViewModel player = queue.get(index);
        int activeId = gameVM.currentPlayerIdProperty().get();

        if (player.getPlayerId() == activeId) {
            // Active player is already holding the device, show discard directly
            showDiscardPopup(player, () -> {
                processDiscardQueue(queue, index + 1, onComplete);
            });
        } else {
            // Show handover overlay to keep hands secret during hotseat play
            showTurnTransitionOverlay(
                    "Discard Handover",
                    player.nameProperty().get(),
                    player.colorIdProperty().get(),
                    () -> {
                        showDiscardPopup(player, () -> {
                            // After this player finishes discarding, process the next player
                            processDiscardQueue(queue, index + 1, onComplete);
                        });
                    });
        }
    }

    private void showDiscardPopup(PlayerViewModel player, Runnable onDiscardDone) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/popups/DiscardPopup.fxml"));
            Parent popup = loader.load();

            DiscardPopupController controller = loader.getController();
            controller.init(player, selection -> {
                // Apply discard selection to the player's resources
                for (Map.Entry<ResourceType, Integer> entry : selection.entrySet()) {
                    ResourceType type = entry.getKey();
                    int amount = entry.getValue();
                    if (amount > 0) {
                        player.getCorePlayer().removeResource(type, amount);
                    }
                }

                // Refresh views
                player.updateFromCore();
                gameVM.getPlayers().forEach(PlayerViewModel::updateFromCore);

                if (onDiscardDone != null) {
                    onDiscardDone.run();
                }
            });

            rootPane.getChildren().add(popup);
        } catch (java.io.IOException e) {
            e.printStackTrace();
            if (onDiscardDone != null) {
                onDiscardDone.run();
            }
        }
    }

    private void showStealPopup(List<PlayerViewModel> targets) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/popups/StealPopup.fxml"));
            javafx.scene.Parent popup = loader.load();

            org.bananarepublic.controller.StealPopupController controller = loader.getController();
            controller.setPlayers(targets);
            controller.setSelectionCallback(player -> {
                System.out.println("Steal confirmed from: " + player.nameProperty().get());
                gameVM.stealFrom(player.getPlayerId());
                gameVM.interactionModeProperty().set(org.bananarepublic.viewmodel.BoardInteractionMode.IDLE);
            });
            controller.setCloseCallback(() -> rootPane.getChildren().remove(popup));

            rootPane.getChildren().add(popup);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }
}
