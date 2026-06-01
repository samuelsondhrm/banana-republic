package org.bananarepublic;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.bananarepublic.view.SceneRouter;

public class App extends Application {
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

        // Pre-initialize scene to prevent size layout shifts and preserve premium scaling
        Scene scene = new Scene(new StackPane(), width, height);
        primaryStage.setScene(scene);

        primaryStage.centerOnScreen();
        primaryStage.show();

        // Navigasi secara dinamis setelah stage ditampilkan dengan jeda aman
        javafx.animation.PauseTransition startupDelay = new javafx.animation.PauseTransition(
            javafx.util.Duration.millis(300)
        );
        startupDelay.setOnFinished(event -> {
            router.navigateTo(SceneRouter.Screen.MAIN_MENU);
        });
        startupDelay.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
