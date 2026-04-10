package com.mohammadkalaf.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.DialogPane;
import java.net.URL;

public class AlertHelper {

    /**
     * Generates a stylized JavaFX Alert dialog matching the application's current theme.
     *
     * @param type    The AlertType (e.g., ERROR, WARNING, INFORMATION).
     * @param title   The title of the dialog window.
     * @param content The main text body of the alert.
     */
    public static void showCustomAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);

        DialogPane dialogPane = alert.getDialogPane();

        // Attach base fonts and dark theme stylesheets
        dialogPane.getStylesheets().add(AlertHelper.class.getResource("/com/mohammadkalaf/css/fonts.css").toExternalForm());
        dialogPane.getStylesheets().add(AlertHelper.class.getResource("/com/mohammadkalaf/css/SignIn.css").toExternalForm());

        // Apply light theme overrides if dark mode is inactive
        if (!ThemeManager.isDarkMode()) {
            URL lightThemeUrl = AlertHelper.class.getResource("/com/mohammadkalaf/css/light-theme.css");
            if (lightThemeUrl != null) {
                dialogPane.getStylesheets().add(lightThemeUrl.toExternalForm());
            }
        }

        // Apply specific class for theme targeting
        dialogPane.getStyleClass().add("custom-alert");

        alert.showAndWait();
    }
}