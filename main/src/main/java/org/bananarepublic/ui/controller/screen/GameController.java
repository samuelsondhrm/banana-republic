package org.bananarepublic.ui.controller.screen;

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
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.domain.TradeOffer;
import org.bananarepublic.api.support.Response;
import org.bananarepublic.ui.viewmodel.PlayerViewModel;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import org.bananarepublic.ui.view.BoardRenderer;
import org.bananarepublic.app.AppSession;
import org.bananarepublic.ui.controller.base.BaseController;
import org.bananarepublic.ui.navigation.SceneRouter;
import org.bananarepublic.ui.viewmodel.GameViewModel;
import org.bananarepublic.ui.controller.component.PlayerCardController;
import org.bananarepublic.ui.controller.popup.*;
import org.bananarepublic.api.plugin.bot.PlayerStrategy;
import org.bananarepublic.plugin.CardPluginService;

/**
 * GameController represents the Game controller class.
 */
public class GameController extends BaseController {
    /**
     * Constructs a new GameController.
     */
    public GameController() {
    }

    /**
     * The game vm.
     */
    private GameViewModel gameVM;
    /**
     * The board renderer.
     */
    private BoardRenderer boardRenderer;

    /**
     * The root pane.
     */
    @FXML
    private StackPane rootPane;
    /**
     * The ocean background.
     */
    @FXML
    private Pane oceanBackground;

    /**
     * The bank panel controller.
     */
    @FXML
    private org.bananarepublic.ui.controller.component.BankPanelController bankPanelController;
    /**
     * The logbook panel controller.
     */
    @FXML
    private org.bananarepublic.ui.controller.component.LogbookPanelController logbookPanelController;
    /**
     * The dice panel controller.
     */
    @FXML
    private org.bananarepublic.ui.controller.component.DicePanelController dicePanelController;

    /**
     * The settings btn.
     */
    @FXML
    private Button settingsBtn;
    /**
     * The map container.
     */
    @FXML
    private Pane mapContainer;

    /**
     * The player cards v box.
     */
    @FXML
    private VBox playerCardsVBox; // container player cards

    /**
     * The reveal secret btn.
     */
    @FXML
    private Button revealSecretBtn;
    /**
     * The player hand box.
     */
    @FXML
    private HBox playerHandBox;
    /**
     * The wood count label.
     */
    @FXML
    private Label woodCountLabel;
    /**
     * The brick count label.
     */
    @FXML
    private Label brickCountLabel;
    /**
     * The banana count label.
     */
    @FXML
    private Label bananaCountLabel;
    /**
     * The wheat count label.
     */
    @FXML
    private Label wheatCountLabel;
    /**
     * The ore count label.
     */
    @FXML
    private Label oreCountLabel;
    /**
     * The dev card hand pane.
     */
    @FXML
    private Pane devCardHandPane;
    /**
     * The dev card hand label.
     */
    @FXML
    private Label devCardHandLabel;
    /**
     * The longest road hand pane.
     */
    @FXML
    private Pane longestRoadHandPane;
    /**
     * The largest army hand pane.
     */
    @FXML
    private Pane largestArmyHandPane;
    /**
     * The timer label.
     */
    @FXML
    private Label timerLabel;
    /**
     * The turn label.
     */
    @FXML
    private Label turnLabel;
    /**
     * The setup phase label.
     */
    @FXML
    private Label setupPhaseLabel;
    /**
     * The trade btn.
     */
    @FXML
    private Button tradeBtn;
    /**
     * The dev card btn.
     */
    @FXML
    private Button devCardBtn;
    /**
     * The dev card wrapper.
     */
    @FXML
    private StackPane devCardWrapper;
    /**
     * The build pipe btn.
     */
    @FXML
    private Button buildPipeBtn;
    /**
     * The build pipe wrapper.
     */
    @FXML
    private StackPane buildPipeWrapper;
    /**
     * The build pos btn.
     */
    @FXML
    private Button buildPosBtn;
    /**
     * The build pos wrapper.
     */
    @FXML
    private StackPane buildPosWrapper;
    /**
     * The build lab btn.
     */
    @FXML
    private Button buildLabBtn;
    /**
     * The build lab wrapper.
     */
    @FXML
    private StackPane buildLabWrapper;
    /**
     * The end turn btn.
     */
    @FXML
    private Button endTurnBtn;

    /**
     * Initialize.
     */
    @FXML
    public void initialize() {
        // Ambil GameViewModel dari context
        gameVM = AppSession.getInstance().getGameViewModel();
        if (gameVM == null) {
            List<org.bananarepublic.core.setup.DefaultGameSetup.PlayerConfig> configs = new ArrayList<>();
            configs.add(new org.bananarepublic.core.setup.DefaultGameSetup.PlayerConfig(0, "Kebin", "#C0392B", "Red"));
            configs.add(new org.bananarepublic.core.setup.DefaultGameSetup.PlayerConfig(1, "Gro", "#2980B9", "Blue"));
            configs.add(
                    new org.bananarepublic.core.setup.DefaultGameSetup.PlayerConfig(2, "Stewart", "#E67E22", "Orange"));
            org.bananarepublic.core.engine.GameEngine engine = org.bananarepublic.core.engine.GameEngineFactory
                    .create(new org.bananarepublic.core.setup.DefaultGameSetup(configs, 42L));
            gameVM = new GameViewModel(engine);
        }

        renderOceanBackground();
        this.boardRenderer = new BoardRenderer(gameVM);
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
            dicePanelController.setOnDiceClicked(() -> {
                if (gameVM.canRollDiceProperty().get()) {
                    showDicePopup();
                }
            });
            dicePanelController.bindDisableState(gameVM.canRollDiceProperty());
        }

        // Set up hook for steal targets
        gameVM.setOnStealTargetsFound(targets -> {
            showStealPopup(targets);
        });

        // Set up listener for turn transition overlay
        gameVM.currentPlayerIdProperty().addListener((obs, oldId, newId) -> {
            if (oldId.intValue() == -1)
                return;
            // Popups belong to the turn that just ended, so drop everything above the board
            rootPane.getChildren().retainAll(oceanBackground, mapContainer.getParent());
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

        org.bananarepublic.ui.util.AudioManager.getInstance().playBgm("/audio/bgm.mp3");

        // Trigger initial sync to initialize all observable states correctly
        javafx.application.Platform.runLater(() -> gameVM.syncFromState());
    }

    /**
     * Handle trade.
     */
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
                    Map<ResourceType, Integer> cleanOffer = cleanResourceMap(offer);
                    Map<ResourceType, Integer> cleanWant = cleanResourceMap(want);
                    TradeOffer tradeOffer = new TradeOffer(cleanOffer, cleanWant);
                    Response<Void> res = gameVM.acceptTrade(gameVM.getBank(), tradeOffer);
                    if (res.isSuccess()) {
                        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/trade-sfx.mp3");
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
                    offer = cleanResourceMap(offer);
                    want = cleanResourceMap(want);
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

    /**
     * Checks if the player capable of trading.
     *
     * @param player the player
     * @param want   the want
     * @return the is player capable of trading value
     */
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

    /**
     * Removes zero-value entries from a resource map so that
     * TradeOffer validation in the core does not see phantom keys.
     *
     * @param raw the raw resource map (may contain 0-value entries)
     * @return a new map containing only entries with value > 0
     */
    private Map<ResourceType, Integer> cleanResourceMap(Map<ResourceType, Integer> raw) {
        Map<ResourceType, Integer> clean = new HashMap<>();
        for (Map.Entry<ResourceType, Integer> e : raw.entrySet()) {
            if (e.getValue() != null && e.getValue() > 0) {
                clean.put(e.getKey(), e.getValue());
            }
        }
        return clean;
    }

    /**
     * Show player select popup.
     *
     * @param offer          the offer
     * @param want           the want
     * @param capablePlayers the capable players
     */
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

    /**
     * Execute player trade.
     *
     * @param player1Name the player1 name
     * @param player2Name the player2 name
     * @param player1Give the player1 give
     * @param player1Want the player1 want
     * @return the trade result
     */
    private Response<Void> executePlayerTrade(String player1Name, String player2Name,
            Map<ResourceType, Integer> player1Give, Map<ResourceType, Integer> player1Want) {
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
                System.err.println("Trade accept failed in GameEngine: " + res.message());
            }
            return res;
        }
        return Response.err("Trade participants could not be found");
    }

    /**
     * Show trade incoming popup.
     *
     * @param proposerName      the proposer name
     * @param responderName     the responder name
     * @param responderColorHex the responder color hex
     * @param offer             the offer
     * @param want              the want
     * @param targetPlayer      the target player
     */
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
                                showCounterOfferPopup(targetPlayer, want, offer, proposerName);
                            }
                        });

                rootPane.getChildren().add(popup);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * Show counter offer popup.
     *
     * @param counterPlayer          the counter player
     * @param initialWantByProposer  the initial want by proposer
     * @param initialOfferByProposer the initial offer by proposer
     * @param proposerName           the proposer name
     */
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
                            if (proposerPlayer != null) {
                                gameVM.counterTrade(proposerPlayer.getCorePlayer(), new TradeOffer(offer, want),
                                        counterPlayer.getCorePlayer());
                            }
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

    /**
     * Show trade result popup.
     *
     * @param title   the title
     * @param message the message
     * @param onOk    the on ok
     */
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

    /**
     * Show trade result popup with counter offer.
     *
     * @param counterPlayerName     the counter player name
     * @param counterPlayerColorHex the counter player color hex
     * @param myPlayerColorHex      the my player color hex
     * @param offer                 the offer
     * @param want                  the want
     * @param proposerName          the proposer name
     * @param responderName         the responder name
     */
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
                        Response<Void> res = executePlayerTrade(counterPlayerName, otherPlayerName, offer, want);

                        showTurnTransitionOverlay("Trade Complete Handover", counterPlayerName, counterPlayerColorHex,
                                () -> {
                                    showTradeResultPopup(res.isSuccess() ? "TRADE SUCCESSFUL" : "TRADE FAILED",
                                            res.isSuccess() ? "The counter offer was accepted! Trade complete."
                                                    : res.message(),
                                            () -> {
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

    /**
     * Show turn transition overlay.
     *
     * @param message        the message
     * @param playerName     the player name
     * @param playerColorHex the player color hex
     * @param customCallback the custom callback
     */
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
            org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/turn-sfx.mp3");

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

    /**
     * Show turn transition overlay.
     *
     * @param message        the message
     * @param playerName     the player name
     * @param playerColorHex the player color hex
     */
    private void showTurnTransitionOverlay(String message, String playerName, String playerColorHex) {
        showTurnTransitionOverlay(message, playerName, playerColorHex, null);
    }

    /**
     * Trigger bot turn.
     *
     * @param strategy the strategy
     */
    private void triggerBotTurn(PlayerStrategy strategy) {
        rootPane.setDisable(true);
        new Thread(() -> {
            try {
                gameVM.getEngine().executeBotTurn(strategy);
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

    /**
     * Bind to view model.
     */
    private void bindToViewModel() {
        setupPhaseLabel.visibleProperty().bind(Bindings.createBooleanBinding(
                () -> gameVM.getEngine().isSetupPhase(),
                gameVM.boardUpdatedProperty()));
        setupPhaseLabel.managedProperty().bind(setupPhaseLabel.visibleProperty());

        setupPhaseLabel.setText(gameVM.getEngine().hasPendingSetupRoad()
                ? "Now build a road adjacent to your watch tower"
                : "Place your watch tower on any empty vertex");

        gameVM.boardUpdatedProperty().addListener((obs, o, n) -> {
            boolean hasPost = gameVM.getEngine().hasPendingSetupRoad();
            setupPhaseLabel.setText(hasPost
                    ? "Now build a road adjacent to your watch tower"
                    : "Place your watch tower on any empty vertex");
        });

        buildPipeBtn.disableProperty().bind(gameVM.canBuildRoadProperty().not());
        buildPosBtn.disableProperty().bind(gameVM.canBuildPostProperty().not());
        buildLabBtn.disableProperty().bind(gameVM.canBuildLabProperty().not());
        devCardBtn.disableProperty().bind(gameVM.canBuyDevCardProperty().not());
        revealSecretBtn.visibleProperty().bind(gameVM.canDeclareVictoryProperty());
        revealSecretBtn.managedProperty().bind(gameVM.canDeclareVictoryProperty());
        tradeBtn.disableProperty().bind(gameVM.isTradePhaseProperty().not());
        endTurnBtn.disableProperty().bind(gameVM.canEndTurnProperty().not());

        gameVM.boardUpdatedProperty().addListener((obs, oldVal, newVal) -> {
            boardRenderer.render(gameVM.getBoard(), mapContainer);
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

    /**
     * Bind hand display.
     */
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
                    active.resourceCountProperty(), gameVM.boardUpdatedProperty()));
            brickCountLabel.textProperty().bind(Bindings.createStringBinding(
                    () -> String.valueOf(active.getResourceCount(ResourceType.BRICK)),
                    active.resourceCountProperty(), gameVM.boardUpdatedProperty()));
            bananaCountLabel.textProperty().bind(Bindings.createStringBinding(
                    () -> String.valueOf(active.getResourceCount(ResourceType.BANANA)),
                    active.resourceCountProperty(), gameVM.boardUpdatedProperty()));
            wheatCountLabel.textProperty().bind(Bindings.createStringBinding(
                    () -> String.valueOf(active.getResourceCount(ResourceType.GRAIN)),
                    active.resourceCountProperty(), gameVM.boardUpdatedProperty()));
            oreCountLabel.textProperty().bind(Bindings.createStringBinding(
                    () -> String.valueOf(active.getResourceCount(ResourceType.ORE)),
                    active.resourceCountProperty(), gameVM.boardUpdatedProperty()));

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

    /**
     * Setup tooltips.
     */
    private void setupTooltips() {
        installGraphicTooltip(buildPipeWrapper, buildPipeBtn, "wood-card.png", 1, "brick-card.png", 1);
        installGraphicTooltip(buildPosWrapper, buildPosBtn, "wood-card.png", 1, "brick-card.png", 1, "wheat-card.png",
                1, "banana-card.png", 1);
        installGraphicTooltip(buildLabWrapper, buildLabBtn, "wheat-card.png", 2, "ore-card.png", 3);
        installGraphicTooltip(devCardWrapper, devCardBtn, "wheat-card.png", 1, "banana-card.png", 1, "ore-card.png", 1);
        installTooltip(tradeBtn, "Trade (3:1 atau 2:1 di Pelabuhan)");
    }

    /**
     * Install graphic tooltip.
     *
     * @param wrapper the wrapper
     * @param btn     the btn
     * @param args    the args
     */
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

    /**
     * Gets the resource type by image.
     *
     * @param imageName the image name
     * @return the get resource type by image value
     */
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

    /**
     * Install tooltip.
     *
     * @param target the target
     * @param text   the text
     */
    private void installTooltip(Node target, String text) {
        if (target == null)
            return;
        Tooltip tooltip = new Tooltip(text);
        tooltip.setShowDelay(Duration.millis(200));
        tooltip.setStyle(
                "-fx-font-size: 14px; -fx-background-color: #3e2723; -fx-text-fill: #ffecb3; -fx-padding: 5px;");
        Tooltip.install(target, tooltip);
    }

    /**
     * Build player cards.
     */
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

    /**
     * Render ocean background.
     */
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

    /**
     * Handle build pipe.
     */
    @FXML
    private void handleBuildPipe() {
        playClickSfx();
        gameVM.enterBuildRoadMode();
    }

    /**
     * Handle build pos.
     */
    @FXML
    private void handleBuildPos() {
        playClickSfx();
        gameVM.enterBuildPostMode();
    }

    /**
     * Handle build lab.
     */
    @FXML
    private void handleBuildLab() {
        playClickSfx();
        gameVM.enterBuildLabMode();
    }

    /**
     * Handle dev card.
     */
    @FXML
    private void handleDevCard() {
        playClickSfx();
        gameVM.buyDevCard();
    }


    @FXML
    private void handleDevCardHand() {
        playClickSfx();
        PlayerViewModel active = gameVM.getPlayerViewModels().stream()
                .filter(p -> p.getPlayerId() == gameVM.currentPlayerIdProperty().get())
                .findFirst().orElse(null);
        if (active == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/DevCardPopup.fxml"));
            Parent popup = loader.load();

            org.bananarepublic.ui.controller.popup.DevCardPopupController controller = loader.getController();
            controller.init(active, gameVM::playDevCard, rootPane,
                    () -> showNimonUnguPopup("Knight played! Move the purple nimon to a tile to block its"
                            + " production. Choose a player to steal a random resource from."),
                    () -> showRoadBuildingPopup("Road Building played! Place 2 roads on the highlighted edges for free."));

            rootPane.getChildren().add(popup);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Show road building popup.
     */
    private void showRoadBuildingPopup(String message) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/NimonUnguPopup.fxml"));
            Parent popup = loader.load();

            org.bananarepublic.ui.controller.popup.NimonUnguPopupController controller = loader.getController();
            controller.setHeader("ROAD BUILDING", "/assets/road-building-card.png");
            controller.setMessage(message);
            controller.setOnOkCallback(gameVM::enterFreeRoadMode);
            controller.setCloseCallback(() -> rootPane.getChildren().remove(popup));

            rootPane.getChildren().add(popup);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handle end turn.
     */
    @FXML
    private void handleEndTurn() {
        playClickSfx();
        gameVM.endTurn();
    }

    /**
     * Handle reveal secret.
     */
    @FXML
    private void handleRevealSecret() {
        playClickSfx();
        gameVM.declareVictory();
    }

    /**
     * Handle roll dice.
     */
    @FXML
    private void handleRollDice() {
        playClickSfx();
        gameVM.rollDice();
    }

    /**
     * Handle settings click.
     */
    @FXML
    private void handleSettingsClick() {
        playClickSfx();
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/screens/SettingsPopup.fxml"));
            javafx.scene.Parent popup = loader.load();

            SettingsPopupController controller = loader.getController();
            controller.setListener(new org.bananarepublic.ui.util.SettingsPopupListener() {
                @Override
                public void onSaveRequested(int slotIndex) {
                    try {

                        org.bananarepublic.serial.snapshot.GameSnapshot.TurnPhase phase = gameVM
                                .isTradePhaseProperty().get()
                                        ? org.bananarepublic.serial.snapshot.GameSnapshot.TurnPhase.TRADE_BUILD
                                        : org.bananarepublic.serial.snapshot.GameSnapshot.TurnPhase.ROLL_DICE;
                        org.bananarepublic.serial.save.GameSaveService.saveGameToSlot(
                                slotIndex,
                                gameVM.getEngine(),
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
                    try {
                        org.bananarepublic.api.domain.DevelopmentCard card = new CardPluginService().loadCard(file);
                        gameVM.getEngine().addDevelopmentCardToDeck(card);
                        gameVM.getLogbookViewModel().addEntry("Card plugin loaded: " + card.getCardName());
                    } catch (Exception e) {
                        gameVM.getLogbookViewModel().addEntry("Card plugin load failed: " + e.getMessage());
                    }
                    rootPane.getChildren().remove(popup);
                }

                @Override
                public void onVolumeApplyRequested(double master, double bgm, double sfx) {
                    org.bananarepublic.ui.util.VolumeSettings settings = org.bananarepublic.ui.util.VolumeSettings
                            .getInstance();
                    settings.setMasterVolume(master / 100.0);
                    settings.setBgmVolume(bgm / 100.0);
                    settings.setSfxVolume(sfx / 100.0);
                    System.out
                            .println("Volume applied and saved: Master=" + master + " BGM=" + bgm + " SFX=" + sfx);
                    rootPane.getChildren().remove(popup);
                }
            });
            controller.setCloseCallback(() -> rootPane.getChildren().remove(popup));

            rootPane.getChildren().add(popup);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Show dice popup.
     */
    private void showDicePopup() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/screens/DicePopup.fxml"));
            javafx.scene.Parent popup = loader.load();

            org.bananarepublic.ui.controller.popup.DicePopupController controller = loader.getController();
            controller.setListener(new org.bananarepublic.ui.controller.popup.DicePopupController.DicePopupListener() {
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

    /**
     * Show nimon ungu popup.
     */
    private void showNimonUnguPopup() {
        showNimonUnguPopup(null);
    }

    /**
     * Show nimon ungu popup with a custom message.
     *
     * @param message the message to display, or null to keep the default text
     */
    private void showNimonUnguPopup(String message) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/popups/NimonUnguPopup.fxml"));
            javafx.scene.Parent popup = loader.load();

            org.bananarepublic.ui.controller.popup.NimonUnguPopupController controller = loader.getController();
            if (message != null) {
                controller.setMessage(message);
            }
            controller.setOnOkCallback(() -> {
                gameVM.interactionModeProperty()
                        .set(org.bananarepublic.ui.viewmodel.BoardInteractionMode.MOVING_ROBBER);
            });
            controller.setCloseCallback(() -> rootPane.getChildren().remove(popup));

            rootPane.getChildren().add(popup);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handle seven rolled.
     */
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

    /**
     * Process discard queue.
     *
     * @param queue      the queue
     * @param index      the index
     * @param onComplete the on complete
     */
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

    /**
     * Show discard popup.
     *
     * @param player        the player
     * @param onDiscardDone the on discard done
     */
    private void showDiscardPopup(PlayerViewModel player, Runnable onDiscardDone) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/popups/DiscardPopup.fxml"));
            Parent popup = loader.load();

            DiscardPopupController controller = loader.getController();
            controller.init(player, selection -> {
                gameVM.executeDiscard(player, selection);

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

    /**
     * Show steal popup.
     *
     * @param targets the targets
     */
    private void showStealPopup(List<PlayerViewModel> targets) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/popups/StealPopup.fxml"));
            javafx.scene.Parent popup = loader.load();

            org.bananarepublic.ui.controller.popup.StealPopupController controller = loader.getController();
            controller.setPlayers(targets);
            controller.setSelectionCallback(player -> {
                System.out.println("Steal confirmed from: " + player.nameProperty().get());
                gameVM.stealFrom(player.getPlayerId());
                gameVM.interactionModeProperty().set(org.bananarepublic.ui.viewmodel.BoardInteractionMode.IDLE);
            });
            controller.setCloseCallback(() -> rootPane.getChildren().remove(popup));

            rootPane.getChildren().add(popup);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }
}
