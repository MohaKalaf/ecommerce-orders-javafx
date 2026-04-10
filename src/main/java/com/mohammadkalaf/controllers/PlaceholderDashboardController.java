package com.mohammadkalaf.controllers;

import javafx.fxml.FXML;

public class PlaceholderDashboardController {

    @FXML
    private BreadcrumbsController breadcrumbsController;

    @FXML
    public void initialize() {
        if (breadcrumbsController != null) {
            breadcrumbsController.setPageTitle("Module Unavailable");
        }
    }
}