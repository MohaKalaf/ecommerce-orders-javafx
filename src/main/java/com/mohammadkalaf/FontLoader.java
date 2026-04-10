package com.mohammadkalaf;

import javafx.scene.text.Font;
import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.PrintWriter;

public class FontLoader {

    // The list of all 54 files
    private static final String[] ALL_FONT_FILES = {
            // --- 18pt Files ---
            "Inter_18pt-Thin.ttf", "Inter_18pt-ThinItalic.ttf",
            "Inter_18pt-ExtraLight.ttf", "Inter_18pt-ExtraLightItalic.ttf",
            "Inter_18pt-Light.ttf", "Inter_18pt-LightItalic.ttf",
            "Inter_18pt-Regular.ttf", "Inter_18pt-Italic.ttf",
            "Inter_18pt-Medium.ttf", "Inter_18pt-MediumItalic.ttf",
            "Inter_18pt-SemiBold.ttf", "Inter_18pt-SemiBoldItalic.ttf",
            "Inter_18pt-Bold.ttf", "Inter_18pt-BoldItalic.ttf",
            "Inter_18pt-ExtraBold.ttf", "Inter_18pt-ExtraBoldItalic.ttf",
            "Inter_18pt-Black.ttf", "Inter_18pt-BlackItalic.ttf",

            // --- 24pt Files ---
            "Inter_24pt-Thin.ttf", "Inter_24pt-ThinItalic.ttf",
            "Inter_24pt-ExtraLight.ttf", "Inter_24pt-ExtraLightItalic.ttf",
            "Inter_24pt-Light.ttf", "Inter_24pt-LightItalic.ttf",
            "Inter_24pt-Regular.ttf", "Inter_24pt-Italic.ttf",
            "Inter_24pt-Medium.ttf", "Inter_24pt-MediumItalic.ttf",
            "Inter_24pt-SemiBold.ttf", "Inter_24pt-SemiBoldItalic.ttf",
            "Inter_24pt-Bold.ttf", "Inter_24pt-BoldItalic.ttf",
            "Inter_24pt-ExtraBold.ttf", "Inter_24pt-ExtraBoldItalic.ttf",
            "Inter_24pt-Black.ttf", "Inter_24pt-BlackItalic.ttf",

            // --- 28pt Files ---
            "Inter_28pt-Thin.ttf", "Inter_28pt-ThinItalic.ttf",
            "Inter_28pt-ExtraLight.ttf", "Inter_28pt-ExtraLightItalic.ttf",
            "Inter_28pt-Light.ttf", "Inter_28pt-LightItalic.ttf",
            "Inter_28pt-Regular.ttf", "Inter_28pt-Italic.ttf",
            "Inter_28pt-Medium.ttf", "Inter_28pt-MediumItalic.ttf",
            "Inter_28pt-SemiBold.ttf", "Inter_28pt-SemiBoldItalic.ttf",
            "Inter_28pt-Bold.ttf", "Inter_28pt-BoldItalic.ttf",
            "Inter_28pt-ExtraBold.ttf", "Inter_28pt-ExtraBoldItalic.ttf",
            "Inter_28pt-Black.ttf", "Inter_28pt-BlackItalic.ttf"
    };

    public static void load() {
        String cssFilePath = "src/main/resources/com/mohammadkalaf/css/fonts.css";
        File cssFile = new File(cssFilePath);
        cssFile.getParentFile().mkdirs();

        try (PrintWriter writer = new PrintWriter(new FileWriter(cssFile))) {
            writer.println("/* AUTO-GENERATED FONT CLASSES */\n");
            writer.println("/* Use standard classes (e.g., .inter-24-bold) for fixed sizes */");
            writer.println("/* Use -nosize classes (e.g., .inter-24-bold-nosize) for custom SceneBuilder sizing */\n");

            for (String fileName : ALL_FONT_FILES) {
                try {
                    InputStream stream = FontLoader.class.getResourceAsStream("/com/mohammadkalaf/fonts/" + fileName);
                    if (stream == null) {
                        System.err.println("MISSING FILE: " + fileName);
                        continue;
                    }

                    Font font = Font.loadFont(stream, 10);

                    if (font != null) {
                        int size = 18;
                        if (fileName.contains("24pt")) size = 24;
                        if (fileName.contains("28pt")) size = 28;

                        String className = fileName.replace(".ttf", "").toLowerCase()
                                .replace("inter_", "inter-")
                                .replace("pt", "");

                        // 1. The FIXED format (locks both family and size)
                        writer.println("." + className + " {");
                        writer.println("    -fx-font-family: \"" + font.getName() + "\";");
                        writer.println("    -fx-font-size: " + size + "px;");
                        writer.println("}");

                        // 2. The FLEXIBLE format (locks family, leaves size open)
                        writer.println("." + className + "-nosize {");
                        writer.println("    -fx-font-family: \"" + font.getName() + "\";");
                        writer.println("}\n");

                        System.out.println("Injected: ." + className + " & ." + className + "-nosize");
                    }
                } catch (Exception e) {
                    System.err.println("Error processing " + fileName + ": " + e.getMessage());
                }
            }
            System.out.println("\nSUCCESS: fonts.css has been generated at " + cssFilePath);

        } catch (Exception e) {
            System.err.println("CRITICAL: Could not write to fonts.css. " + e.getMessage());
            loadFontsOnly();
        }
    }

    private static void loadFontsOnly() {
        for (String fileName : ALL_FONT_FILES) {
            try {
                InputStream stream = FontLoader.class.getResourceAsStream("/com/mohammadkalaf/fonts/" + fileName);
                if (stream != null) Font.loadFont(stream, 10);
            } catch (Exception ignored) {}
        }
    }
}