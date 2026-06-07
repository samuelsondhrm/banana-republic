package org.bananarepublic;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.bananarepublic.ui.navigation.SceneRouter;

/**
 * App represents the App class.
 */
public class App extends Application {
    /**
     * Constructs a new App.
     */
    public App() {
    }

    /**
     * Start.
     *
     * @param primaryStage the primary stage
     * @throws Exception if an error occurs
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        // Set up the primary stage in SceneRouter singleton
        SceneRouter router = SceneRouter.getInstance();
        router.setPrimaryStage(primaryStage);

        // Fetch dynamic screen bounds for visual scaling
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        double width = screenBounds.getWidth() * 0.92;
        double height = screenBounds.getHeight() * 0.92;

        primaryStage.setTitle("Banana Republic");

        // Pre-initialize scene to prevent size layout shifts and preserve premium
        // scaling
        Scene scene = new Scene(new StackPane(), width, height);
        primaryStage.setScene(scene);

        primaryStage.centerOnScreen();
        primaryStage.show();

        // Navigate immediately to the Splash Loading screen.
        // The SplashLoading screen handles safe transition delays and initializes BGM.
        javafx.application.Platform.runLater(() -> {
            router.navigateTo(SceneRouter.Screen.SPLASH_LOADING);
        });
    }

    /**
     * Main.
     *
     * @param args the args
     */
    public static void main(String[] args) {
        launch(args);
    }
}
