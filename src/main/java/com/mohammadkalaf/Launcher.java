package com.mohammadkalaf;

public class Launcher {
    public static void main(String[] args) {
        // 1. Force the DPI settings BEFORE JavaFX even exists in memory
        System.setProperty("prism.allowhidpi", "false");
        System.setProperty("glass.win.uiScale", "1.0");

        App.main(args);
    }
}