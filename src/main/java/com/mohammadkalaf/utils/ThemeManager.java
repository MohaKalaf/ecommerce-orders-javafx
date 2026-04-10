package com.mohammadkalaf.utils;

import javafx.scene.Parent;
import javafx.scene.Scene;
import java.net.URL;
import java.util.prefs.Preferences;

public class ThemeManager {

    // Creates a persistent storage node specific to the application
    private static final Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);
    private static final String THEME_KEY = "isDarkMode";

    /**
     * Retrieves the saved theme preference. Defaults to true (Dark Mode) if no preference exists.
     */
    public static boolean isDarkMode() {
        return prefs.getBoolean(THEME_KEY, true);
    }

    /**
     * Saves the new theme preference to the system.
     */
    public static void setDarkMode(boolean isDark) {
        prefs.putBoolean(THEME_KEY, isDark);
    }

    /**
     * Applies or removes the light theme stylesheet from the provided Scene based on the saved preference.
     */
    public static void applyTheme(Scene scene) {
        // Ensure the scene and its root node exist before applying
        if (scene == null || scene.getRoot() == null) return;

        URL lightThemeUrl = ThemeManager.class.getResource("/com/mohammadkalaf/css/light-theme.css");
        if (lightThemeUrl == null) {
            System.err.println("ThemeManager: Could not locate light-theme.css");
            return;
        }

        String lightThemeCss = lightThemeUrl.toExternalForm();

        // Target the Root Node instead of the Scene to bypass FXML specificity rules
        Parent root = scene.getRoot();

        if (isDarkMode()) {
            root.getStylesheets().remove(lightThemeCss);
        } else {
            // Append it to the end of the root's stylesheet list so it overrides the dark CSS
            if (!root.getStylesheets().contains(lightThemeCss)) {
                root.getStylesheets().add(lightThemeCss);
            }
        }
    }
}