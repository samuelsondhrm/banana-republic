package org.bananarepublic.ui.navigation;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.net.URL;

/**
 * SceneRouter is a Singleton responsible for routing and navigation
 * across various screens in the Banana Republic application.
 */
public class SceneRouter {
    /**
     * The singleton instance.
     */
    private static final SceneRouter INSTANCE = new SceneRouter();
    /**
     * The primary stage.
     */
    private Stage primaryStage;
    /**
     * The start menu root.
     */
    private Parent startMenuRoot;

    /**
     * Screen represents the Screen enum.
     */
    public enum Screen {
        /**
         * The splash_loading enum constant.
         */
        SPLASH_LOADING,
        /**
         * The main_menu enum constant.
         */
        MAIN_MENU,
        /**
         * The manage_plugins enum constant.
         */
        MANAGE_PLUGINS,
        /**
         * The load_game enum constant.
         */
        LOAD_GAME,
        /**
         * The new_game enum constant.
         */
        NEW_GAME,
        /**
         * The player_settings enum constant.
         */
        PLAYER_SETTINGS,
        /**
         * The game enum constant.
         */
        GAME,
        /**
         * The end_game.
         */
        END_GAME
    }

    // Private constructor for Singleton pattern
    /**
     * Constructs a new SceneRouter.
     */
    private SceneRouter() {
    }

    /**
     * Retrieves the single instance of SceneRouter.
     * 
     * @return SceneRouter singleton instance
     */
    public static SceneRouter getInstance() {
        return INSTANCE;
    }

    /**
     * Sets the primary stage of the JavaFX Application.
     * 
     * @param stage primary stage
     */
    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    /**
     * Retrieves the primary stage.
     * 
     * @return Stage
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Navigates the application to the specified screen.
     * 
     * @param screen target Screen enum
     */
    public void navigateTo(Screen screen) {
        if (primaryStage == null) {
            System.err.println("Kritis: primaryStage belum di-set di SceneRouter!");
            return;
        }

        if (screen == Screen.MAIN_MENU) {
            org.bananarepublic.ui.util.AudioManager.getInstance().playBgm("/audio/menu-bgm.mp3");
        }

        if (screen == Screen.GAME) {
            // Untuk GAME: Load GameView langsung ke scene utama
            Parent gameRoot = loadFXML("/fxml/GameView.fxml");
            setSceneRoot(gameRoot);
        } else { // Untuk pre-game screens: Swap content area di dalam StartMenuView
            if (startMenuRoot == null) {
                startMenuRoot = loadFXML("/fxml/StartMenuView.fxml");
            }

            setSceneRoot(startMenuRoot);

            // Cari pane contentArea menggunakan ID lookup secara dinamis
            Pane contentArea = (Pane) startMenuRoot.lookup("#contentArea");
            if (contentArea != null) {
                String fxmlPath = getFXMLPathForScreen(screen);
                Parent content = loadFXML(fxmlPath);

                contentArea.getChildren().clear();
                contentArea.getChildren().add(content);

                // Auto-fit content ke ukuran pane container jika bertipe Region
                if (content instanceof javafx.scene.layout.Region) {
                    javafx.scene.layout.Region region = (javafx.scene.layout.Region) content;
                    region.prefWidthProperty().bind(contentArea.widthProperty());
                    region.prefHeightProperty().bind(contentArea.heightProperty());
                }
            } else {
                System.err.println("Kritis: Node #contentArea tidak ditemukan di StartMenuView.fxml!");
            }
        }
    }

    /**
     * Sets the root of the active Scene on the primary stage.
     * 
     * @param root parent node
     */
    private void setSceneRoot(Parent root) {
        Scene scene = primaryStage.getScene();
        if (scene == null) {
            scene = new Scene(root, 1024, 768);
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
    }

    /**
     * Loads FXML with an elegant fallback placeholder to prevent app crashes
     * when FXML templates have not been created yet during development.
     *
     * @param path the FXML resource path
     * @return loaded FXML root or a placeholder root on failure
     */
    private Parent loadFXML(String path) {
        try {
            URL url = getClass().getResource(path);
            if (url == null) {
                throw new java.io.FileNotFoundException("File FXML tidak ditemukan di resources: " + path);
            }
            return FXMLLoader.load(url);
        } catch (Exception e) {
            System.err.println("Gagal memuat FXML: " + path + " | Detail: " + e.getMessage());
            e.printStackTrace();

            // Tampilkan visual placeholder yang estetik sehingga aplikasi tidak crash
            StackPane placeholder = new StackPane();
            placeholder.setPrefSize(800, 600);
            placeholder.setStyle(
                    "-fx-background-color: #3f2600; -fx-padding: 30px; -fx-border-color: #8b5a2b; -fx-border-width: 4px;");

            javafx.scene.control.Label lbl = new javafx.scene.control.Label(
                    "=== DEVELOPMENT PLACEHOLDER ===\n\n" +
                            "File FXML: " + path + "\n" +
                            "Status: Belum diimplementasikan / Error\n\n" +
                            "Error Detail:\n" + e.toString());
            lbl.setStyle(
                    "-fx-text-fill: #ffedc3; -fx-font-family: 'Cinzel'; -fx-font-size: 14px; -fx-alignment: center; -fx-text-alignment: center;");

            placeholder.getChildren().add(lbl);
            return placeholder;
        }
    }

    /**
     * Maps Screen enum to their respective FXML resource path.
     *
     * @param screen the screen to resolve
     * @return FXML resource path for the screen
     */
    private String getFXMLPathForScreen(Screen screen) {
        switch (screen) {
            case SPLASH_LOADING:
                return "/fxml/screens/SplashLoading.fxml";
            case MAIN_MENU:
                return "/fxml/screens/MainMenu.fxml";
            case MANAGE_PLUGINS:
                return "/fxml/screens/ManagePlugins.fxml";
            case LOAD_GAME:
                return "/fxml/screens/LoadGame.fxml";
            case NEW_GAME:
                return "/fxml/screens/NewGame.fxml";
            case PLAYER_SETTINGS:
                return "/fxml/screens/PlayerSettings.fxml";
            case END_GAME:
                return "/fxml/screens/EndGame.fxml";
            default:
                return "/fxml/screens/MainMenu.fxml";
        }
    }
}
