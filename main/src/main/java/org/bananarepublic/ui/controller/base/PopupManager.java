package org.bananarepublic.ui.controller.base;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.ui.controller.popup.*;
import org.bananarepublic.ui.viewmodel.GameViewModel;
import org.bananarepublic.ui.viewmodel.PlayerViewModel;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class PopupManager {

    private final StackPane rootPane;
    private final GameViewModel gameVM;
    private final javafx.scene.layout.HBox playerHandBox;

    public PopupManager(StackPane rootPane, GameViewModel gameVM, javafx.scene.layout.HBox playerHandBox) {
        this.rootPane = rootPane;
        this.gameVM = gameVM;
        this.playerHandBox = playerHandBox;
    }

    public void showTurnTransition(String msg, String name, String colorHex, Runnable onReady) {
        try {
            if (playerHandBox != null) {
                playerHandBox.setVisible(false);
            }
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/TurnTransitionOverlay.fxml"));
            Parent overlay = loader.load();

            TurnTransitionOverlayController controller = loader.getController();
            controller.setup(msg, name, colorHex, () -> {
                if (playerHandBox != null) {
                    playerHandBox.setVisible(true);
                }
                if (onReady != null) {
                    onReady.run();
                }
            });

            rootPane.getChildren().add(overlay);
            org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/turn-sfx.mp3");
        } catch (IOException e) {
            System.err.println("Error showing TurnTransitionOverlay: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void showDiscard(PlayerViewModel player, Runnable onDone) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/DiscardPopup.fxml"));
            Parent popup = loader.load();

            DiscardPopupController controller = loader.getController();
            controller.init(player, selection -> {
                gameVM.executeDiscard(player, selection);

                if (onDone != null) {
                    onDone.run();
                }
            });

            rootPane.getChildren().add(popup);
        } catch (IOException e) {
            e.printStackTrace();
            if (onDone != null) {
                onDone.run();
            }
        }
    }

    public void showSteal(List<PlayerViewModel> targets) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/StealPopup.fxml"));
            Parent popup = loader.load();

            StealPopupController controller = loader.getController();
            controller.setPlayers(targets);
            controller.setSelectionCallback(player -> {
                System.out.println("Steal confirmed from: " + player.nameProperty().get());
                gameVM.stealFrom(player.getPlayerId());
                gameVM.interactionModeProperty().set(org.bananarepublic.ui.viewmodel.BoardInteractionMode.IDLE);
            });
            controller.setCloseCallback(() -> rootPane.getChildren().remove(popup));

            rootPane.getChildren().add(popup);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void showNimonUngu(Runnable onOk) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/NimonUnguPopup.fxml"));
            Parent popup = loader.load();

            NimonUnguPopupController controller = loader.getController();
            controller.setOnOkCallback(() -> {
                if (onOk != null) {
                    onOk.run();
                }
            });
            controller.setCloseCallback(() -> rootPane.getChildren().remove(popup));

            rootPane.getChildren().add(popup);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void showTrade() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/TradePopup.fxml"));
            Parent popup = loader.load();

            TradePopupController controller = loader.getController();
            controller.init(gameVM, new TradePopupController.TradeCallback() {
                @Override
                public void onTradeToBank(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want) {
                    System.out.println("Bank trade selected: offer=" + offer + ", want=" + want);
                    gameVM.executeBankTrade(offer, want);
                    showTradeResultPopup("TRADE SUCCESSFUL",
                            "Your trade with the bank has been processed successfully.", () -> {
                            });
                    rootPane.getChildren().remove(popup);
                }

                @Override
                public void onTradeToPlayer(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want) {
                    System.out.println("Player trade selected: offer=" + offer + ", want=" + want);
                    int activeId = gameVM.currentPlayerIdProperty().get();
                    List<PlayerViewModel> capablePlayers = new ArrayList<>();
                    for (PlayerViewModel pvm : gameVM.getPlayers()) {
                        if (pvm.getPlayerId() != activeId && isPlayerCapableOfTrading(pvm, want)) {
                            capablePlayers.add(pvm);
                        }
                    }

                    if (capablePlayers.isEmpty()) {
                        showTradeResultPopup("TRADE IMPOSSIBLE", "No other players have the resources you requested.",
                                () -> {
                                });
                    } else if (capablePlayers.size() == 1) {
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

    private void showTradeIncomingPopup(String proposerName, String responderName, String responderColorHex,
            Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want,
            PlayerViewModel targetPlayer) {
        showTurnTransition("Trade Handover", responderName, responderColorHex, () -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/TradeIncomingPopup.fxml"));
                Parent popup = loader.load();

                TradeIncomingPopupController controller = loader.getController();
                PlayerViewModel proposerPlayer = gameVM.getPlayers().stream()
                        .filter(p -> p.nameProperty().get().equals(proposerName))
                        .findFirst().orElse(null);
                String proposerColorHex = proposerPlayer != null ? proposerPlayer.colorIdProperty().get() : "#000000";

                controller.init(proposerColorHex, responderColorHex, offer, want,
                        new TradeIncomingPopupController.IncomingTradeCallback() {
                            @Override
                            public void onAccept() {
                                gameVM.executePlayerTrade(proposerName, responderName, offer, want);

                                showTurnTransition("Trade Outcome Handover", proposerName, proposerColorHex, () -> {
                                    showTradeResultPopup("TRADE ACCEPTED",
                                            "The trade proposal was accepted by " + responderName + "!", () -> {
                                            });
                                });
                            }

                            @Override
                            public void onReject() {
                                gameVM.rejectPlayerTrade(proposerName, responderName);
                                showTurnTransition("Trade Outcome Handover", proposerName, proposerColorHex, () -> {
                                    showTradeResultPopup("TRADE REJECTED",
                                            "Your trade proposal was rejected by " + responderName + ".", () -> {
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

            PlayerViewModel proposerPlayer = gameVM.getPlayers().stream()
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
                            showTurnTransition("Counter Offer Handover", proposerName, proposerColor, () -> {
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
                        gameVM.executeCounterOfferAccept(counterPlayerName, otherPlayerName, offer, want);

                        showTurnTransition("Trade Complete Handover", counterPlayerName, counterPlayerColorHex, () -> {
                            showTradeResultPopup("TRADE SUCCESSFUL", "The counter offer was accepted! Trade complete.",
                                    () -> {
                                    });
                        });
                    },
                    () -> {
                        gameVM.rejectCounterOffer(proposerName, responderName);
                        showTurnTransition("Trade Canceled Handover", counterPlayerName, counterPlayerColorHex, () -> {
                            showTradeResultPopup("TRADE REJECTED", "The counter offer was rejected.", () -> {
                            });
                        });
                    },
                    () -> {
                        String otherPlayerName = counterPlayerName.equals(proposerName) ? responderName : proposerName;
                        gameVM.logCounterOfferReply(proposerName, responderName);

                        PlayerViewModel otherPlayerVM = gameVM.getPlayers().stream()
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

    public void showDicePopup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/screens/DicePopup.fxml"));
            Parent popup = loader.load();

            DicePopupController controller = loader.getController();
            controller.setListener(new DicePopupController.DicePopupListener() {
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
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
