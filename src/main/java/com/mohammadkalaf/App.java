package com.mohammadkalaf;

import com.mohammadkalaf.utils.ThemeManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;
    private static Stage window; // Reference to update window bounds dynamically

    @Override
    public void start(Stage stage) throws IOException {
        // Inject custom fonts before the UI attempts to render them
        FontLoader.load();

        window = stage;

        // Load the initial Sign-In screen from the dedicated fxml folder
        Parent root = loadFXML("fxml/SignIn");
        scene = new Scene(root);

        // Disable the default JavaFX fullscreen exit hint overlay
        stage.setFullScreenExitHint("");

        // Unbind the native full-screen exit key combination to prevent event conflicts
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

        // Handle the full-screen toggle exclusively through a global event filter
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.F11) {
                stage.setFullScreen(!stage.isFullScreen());
                event.consume(); // Prevent the event from propagating further
            }
        });

        // Configure and display the primary window
        stage.setTitle("E-Commerce Orders System");
        stage.setScene(scene);

        // Dynamically set minimum bounds based on the FXML layout
        stage.setMinWidth(root.prefWidth(-1));
        stage.setMinHeight(root.prefHeight(-1));

        stage.setMaximized(true);
        ThemeManager.applyTheme(scene);
        stage.show();

        ThemeManager.applyTheme(scene);
    }

    /**
     * Globally accessible method to switch scenes seamlessly.
     * Allows controllers to navigate without needing direct access to the Stage.
     * * @param fxml The name of the FXML file (excluding the .fxml extension)
     */
    public static void setRoot(String fxml) throws IOException {
        Parent newRoot = loadFXML(fxml);
        scene.setRoot(newRoot);

        // Dynamically set minimum bounds based on the new FXML layout
        window.setMinWidth(newRoot.prefWidth(-1));
        window.setMinHeight(newRoot.prefHeight(-1));

        ThemeManager.applyTheme(scene);
    }

    /**
     * Helper method to load FXML files cleanly.
     */
    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}