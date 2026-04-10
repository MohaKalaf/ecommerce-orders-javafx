package com.mohammadkalaf.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;

public class BreadcrumbsController {

    @FXML
    private Label breadcrumbRoot;

    @FXML
    private Label breadcrumbSeparator;

    @FXML
    private Label breadcrumbCurrent;

    private Runnable onBackAction;

    public void setPageTitle(String title) {
        breadcrumbRoot.setText(title);
    }

    public void showDetailsBreadcrumb(String currentLabel, Runnable onBack) {
        breadcrumbSeparator.setVisible(true);
        breadcrumbSeparator.setManaged(true);
        breadcrumbCurrent.setText(currentLabel);
        breadcrumbCurrent.setVisible(true);
        breadcrumbCurrent.setManaged(true);

        breadcrumbRoot.getStyleClass().add("breadcrumb-clickable");
        this.onBackAction = onBack;
    }

    public void resetBreadcrumb() {
        breadcrumbSeparator.setVisible(false);
        breadcrumbSeparator.setManaged(false);
        breadcrumbCurrent.setVisible(false);
        breadcrumbCurrent.setManaged(false);

        breadcrumbRoot.getStyleClass().remove("breadcrumb-clickable");
        this.onBackAction = null;
    }

    @FXML
    private void handleRootClick(MouseEvent event) {
        if (onBackAction != null) {
            onBackAction.run();
            resetBreadcrumb();
        }
    }
}