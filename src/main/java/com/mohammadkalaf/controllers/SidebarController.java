package com.mohammadkalaf.controllers;

import com.mohammadkalaf.App;
import com.mohammadkalaf.models.User;
import com.mohammadkalaf.utils.ThemeManager;
import com.mohammadkalaf.utils.UserSession;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Circle;

import java.io.IOException;

public class SidebarController {

    @FXML
    private Label userNameLabel;

    @FXML
    private Label userRoleLabel;

    @FXML
    private HBox darkModeToggle;

    @FXML
    private Circle toggleCircle;

    // Navigation IDs for dynamic highlighting
    @FXML private HBox navDashboard, navProducts, navCustomer, navOrders, navDelivery, navInventory, navReviews, navFinance;
    @FXML private Label lblDashboard, lblProducts, lblCustomer, lblOrders, lblDelivery, lblInventory, lblReviews, lblFinance;

    @FXML
    public void initialize() {
        setupUserProfile();
        highlightActiveTab();

        // Synchronize toggle position with the saved preference on load
        updateToggleVisuals(ThemeManager.isDarkMode());
    }

    private void setupUserProfile() {
        User activeUser = UserSession.getInstance().getCurrentUser();
        if (activeUser != null) {
            userNameLabel.setText(activeUser.getFirstName() + " " + activeUser.getLastName());
            userRoleLabel.setText(activeUser.getRole());
        }
    }

    @FXML
    private void toggleDarkMode(MouseEvent event) {
        // Toggle the global preference
        boolean newMode = !ThemeManager.isDarkMode();
        ThemeManager.setDarkMode(newMode);

        // Apply theme to the current scene
        if (darkModeToggle.getScene() != null) {
            ThemeManager.applyTheme(darkModeToggle.getScene());
        }

        // Update the physical position of the toggle circle
        updateToggleVisuals(newMode);
    }

    private void updateToggleVisuals(boolean isDark) {
        if (toggleCircle != null) {
            // isDark (Switch ON)  -> Move to the Right
            // !isDark (Switch OFF) -> Move to the Left
            // Values adjusted for a 55px wide track in a centered StackPane
            toggleCircle.setTranslateX(isDark ? 12.0 : -12.0);
        }
    }

    private void highlightActiveTab() {
        String activeTab = UserSession.getInstance().getActiveTab();
        if (activeTab == null) return;

        resetAllTabs();

        switch (activeTab) {
            case "Dashboard": setTabActive(navDashboard, lblDashboard); break;
            case "Products": setTabActive(navProducts, lblProducts); break;
            case "Customer": setTabActive(navCustomer, lblCustomer); break;
            case "Orders": setTabActive(navOrders, lblOrders); break;
            case "Delivery": setTabActive(navDelivery, lblDelivery); break;
            case "Inventory": setTabActive(navInventory, lblInventory); break;
            case "Reviews": setTabActive(navReviews, lblReviews); break;
            case "Finance": setTabActive(navFinance, lblFinance); break;
        }
    }

    private void resetAllTabs() {
        setTabInactive(navDashboard, lblDashboard);
        setTabInactive(navProducts, lblProducts);
        setTabInactive(navCustomer, lblCustomer);
        setTabInactive(navOrders, lblOrders);
        setTabInactive(navDelivery, lblDelivery);
        setTabInactive(navInventory, lblInventory);
        setTabInactive(navReviews, lblReviews);
        setTabInactive(navFinance, lblFinance);
    }

    private void setTabActive(HBox navItem, Label label) {
        if (navItem != null) navItem.getStyleClass().setAll("nav-item-active");
        if (label != null) label.getStyleClass().setAll("nav-label-active");
    }

    private void setTabInactive(HBox navItem, Label label) {
        if (navItem != null) navItem.getStyleClass().setAll("nav-item");
        if (label != null) label.getStyleClass().setAll("nav-label");
    }

    private void loadView(String fxml) {
        try {
            App.setRoot("fxml/" + fxml);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void navigateToMainDashboard() {
        User activeUser = UserSession.getInstance().getCurrentUser();
        if (activeUser != null && activeUser.getDashboardView() != null) {
            loadView(activeUser.getDashboardView().replace(".fxml", ""));
        }
    }

    @FXML
    private void navigateToDashboard(MouseEvent event) {
        UserSession.getInstance().setActiveTab("Dashboard");
        navigateToMainDashboard();
    }

    @FXML
    private void navigateToOrders(MouseEvent event) {
        UserSession.getInstance().setActiveTab("Orders");
        navigateToMainDashboard();
    }

    @FXML
    private void navigateToProducts(MouseEvent event) {
        UserSession.getInstance().setActiveTab("Products");
        loadView("ProductsDashboard");
    }

    @FXML
    private void navigateToCustomer(MouseEvent event) {
        UserSession.getInstance().setActiveTab("Customer");
        loadView("PlaceholderDashboard");
    }

    @FXML
    private void navigateToDelivery(MouseEvent event) {
        UserSession.getInstance().setActiveTab("Delivery");
        loadView("PlaceholderDashboard");
    }

    @FXML
    private void navigateToInventory(MouseEvent event) {
        UserSession.getInstance().setActiveTab("Inventory");
        loadView("PlaceholderDashboard");
    }

    @FXML
    private void navigateToReviews(MouseEvent event) {
        UserSession.getInstance().setActiveTab("Reviews");
        loadView("PlaceholderDashboard");
    }

    @FXML
    private void navigateToFinance(MouseEvent event) {
        UserSession.getInstance().setActiveTab("Finance");
        loadView("PlaceholderDashboard");
    }
}