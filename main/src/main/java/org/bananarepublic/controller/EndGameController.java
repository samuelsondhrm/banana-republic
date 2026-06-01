package org.bananarepublic.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import org.bananarepublic.view.SceneRouter;
import org.bananarepublic.viewmodel.GameViewModel;
import org.bananarepublic.viewmodel.PlayerViewModel;

import java.util.Comparator;

/**
 * Controller for the End Game screen.
 * Handles the display of the final scoreboard, determining the winner, and UI
 * navigation.
 * Uses dummy data for presentation and layout verification without backend
 * dependencies.
 */
public class EndGameController {

    @FXML
    private Circle winnerCircle;

    @FXML
    private Label winnerNameLabel;

    @FXML
    private ImageView crownImage;

    @FXML
    private TableView<PlayerScore> scoreboardTable;

    @FXML
    private TableColumn<PlayerScore, String> colPlayer;

    @FXML
    private TableColumn<PlayerScore, Integer> colPosPantau;

    @FXML
    private TableColumn<PlayerScore, Integer> colLaboratorium;

    @FXML
    private TableColumn<PlayerScore, Integer> colKartuSpesial;

    @FXML
    private TableColumn<PlayerScore, Integer> colPoinRahasia;

    @FXML
    private TableColumn<PlayerScore, Integer> colTotal;

    /**
     * Initializes the controller class. Automatically called after FXML load.
     */
    @FXML
    public void initialize() {
        setupTableColumns();

        GameViewModel gameVM = AppSession.getInstance().getGameViewModel();
        if (gameVM != null) {
            loadRealData(gameVM);
        } else {
            loadDummyData();
        }

        // Play endgame bgm after 4 seconds to let the victory sfx finish
        javafx.animation.PauseTransition delay = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(4));
        delay.setOnFinished(
                event -> org.bananarepublic.viewmodel.AudioManager.getInstance().playBgm("/audio/endgame-bgm.mp3"));
        delay.play();
    }

    private void loadRealData(GameViewModel gameVM) {
        ObservableList<PlayerScore> scores = FXCollections.observableArrayList();

        for (PlayerViewModel pvm : gameVM.getPlayerViewModels()) {
            int kartuSpesial = (pvm.hasLongestRoadProperty().get() ? 1 : 0)
                    + (pvm.hasLargestArmyProperty().get() ? 1 : 0);

            // TODO: FIX The method postsBuiltProperty() is undefined for the type
            // PlayerViewModel
            // TODO: FIX The method labsBuiltProperty() is undefined for the type
            // PlayerViewModel
            // scores.add(new PlayerScore(
            // pvm.nameProperty().get(),
            // pvm.colorIdProperty().get(),
            // pvm.postsBuiltProperty().get(),
            // pvm.labsBuiltProperty().get(),
            // kartuSpesial,
            // pvm.secretVpProperty().get()));
        }

        // Sort descending based on total score
        scores.sort(Comparator.comparingInt(PlayerScore::getTotal).reversed());

        scoreboardTable.setItems(scores);

        if (!scores.isEmpty()) {
            PlayerScore winner = scores.get(0);
            updateWinnerUI(winner);
        }
    }

    /**
     * Configures the cell value factories for mapping PlayerScore properties to
     * table columns.
     */
    private void setupTableColumns() {
        colPlayer.setCellValueFactory(new PropertyValueFactory<>("playerName"));
        colPosPantau.setCellValueFactory(new PropertyValueFactory<>("posPantau"));
        colLaboratorium.setCellValueFactory(new PropertyValueFactory<>("laboratorium"));
        colKartuSpesial.setCellValueFactory(new PropertyValueFactory<>("kartuSpesial"));
        colPoinRahasia.setCellValueFactory(new PropertyValueFactory<>("poinRahasia"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
    }

    /**
     * Instantiates dummy data, calculates totals, sorts the players by total score
     * descending,
     * populates the table, and updates the Winner Section UI.
     */
    private void loadDummyData() {
        // Create dummy list
        ObservableList<PlayerScore> scores = FXCollections.observableArrayList(
                new PlayerScore("KEBIN", "#FFD700", 4, 2, 1, 0),
                new PlayerScore("STEWART", "#3498DB", 3, 2, 0, 0),
                new PlayerScore("GRO", "#27AE60", 2, 1, 1, 1),
                new PlayerScore("TOTO", "#E74C3C", 2, 0, 1, 1));

        // Sort descending based on total score
        scores.sort(Comparator.comparingInt(PlayerScore::getTotal).reversed());

        scoreboardTable.setItems(scores);

        if (!scores.isEmpty()) {
            PlayerScore winner = scores.get(0);
            updateWinnerUI(winner);
        }
    }

    /**
     * Updates the visual circle and label representing the winning player.
     * 
     * @param winner The player with the highest total score.
     */
    private void updateWinnerUI(PlayerScore winner) {
        winnerNameLabel.setText(winner.getPlayerName());
        try {
            winnerCircle.setFill(Color.web(winner.getColorHex()));
        } catch (IllegalArgumentException e) {
            winnerCircle.setFill(Color.GRAY); // Fallback color if hex is invalid
        }
    }

    /**
     * Handles the Main Menu button click event.
     */
    @FXML
    private void onMainMenuClicked() {
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.MAIN_MENU);
    }

    /**
     * Inner DTO class representing a player's final score breakdown.
     * Calculates the total score internally upon instantiation.
     */
    public static class PlayerScore {
        private final String playerName;
        private final String colorHex;
        private final int posPantau;
        private final int laboratorium;
        private final int kartuSpesial;
        private final int poinRahasia;
        private final int total;

        public PlayerScore(String playerName, String colorHex, int posPantau, int laboratorium, int kartuSpesial,
                int poinRahasia) {
            this.playerName = playerName;
            this.colorHex = colorHex;
            this.posPantau = posPantau;
            this.laboratorium = laboratorium;
            this.kartuSpesial = kartuSpesial;
            this.poinRahasia = poinRahasia;

            // VP Formula: (PosPantau * 1) + (Laboratorium * 2) + (KartuSpesial * 2) +
            // (PoinRahasia * 1)
            this.total = (posPantau * 1) + (laboratorium * 2) + (kartuSpesial * 2) + (poinRahasia * 1);
        }

        // Standard getters required for PropertyValueFactory to work
        public String getPlayerName() {
            return playerName;
        }

        public String getColorHex() {
            return colorHex;
        }

        public int getPosPantau() {
            return posPantau;
        }

        public int getLaboratorium() {
            return laboratorium;
        }

        public int getKartuSpesial() {
            return kartuSpesial;
        }

        public int getPoinRahasia() {
            return poinRahasia;
        }

        public int getTotal() {
            return total;
        }
    }
}
