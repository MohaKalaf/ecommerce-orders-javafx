package com.mohammadkalaf.controllers;

import com.mohammadkalaf.dao.ProductDAO;
import com.mohammadkalaf.models.Product;
import com.mohammadkalaf.utils.UserSession;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;

import java.io.IOException;
import java.util.List;

public class ProductsDashboardController {

    @FXML private FlowPane productsGrid;
    @FXML private TextField searchField;
    @FXML private Label categoryFilterLabel;
    @FXML private SVGPath categoryArrow;
    @FXML private Slider priceSlider;
    @FXML private Label priceValueLabel;

    // This ID must match the Button added to the HBox in your AnchorPane
    @FXML private Button btnViewDraft;

    // Injected Controllers
    @FXML private BreadcrumbsController breadcrumbsController;
    @FXML private SidebarController sidebarController;

    private ProductDAO productDAO;
    private ObservableList<Product> masterProductList;
    private FilteredList<Product> filteredData;

    // Tracks products added to the current session's order
    private final ObservableList<Product> draftOrderItems = FXCollections.observableArrayList();

    private String currentCategoryFilter = "All Categories";
    private double maxPrice = 1000.0;
    private ContextMenu activeCategoryMenu;

    private final String ARROW_DOWN = "M 0 0 L 4 4 L 8 0";
    private final String ARROW_UP = "M 0 4 L 4 0 L 8 4";

    public ProductsDashboardController() {
        this.productDAO = new ProductDAO();
    }

    @FXML
    public void initialize() {
        // Initialize Breadcrumbs title
        if (breadcrumbsController != null) {
            breadcrumbsController.setPageTitle("Products");
        }

        // Setup the listener for the draft order checkout button
        setupDraftOrderListener();

        loadProductsFromDatabase();
        setupFilters();
        renderProductCards();
    }

    /**
     * Listens for changes in selected products to update the header button.
     */
    private void setupDraftOrderListener() {
        draftOrderItems.addListener((ListChangeListener<Product>) change -> {
            if (btnViewDraft != null) {
                int count = draftOrderItems.size();
                btnViewDraft.setText("Draft Order (" + count + ")");
                btnViewDraft.setVisible(count > 0);
                btnViewDraft.setManaged(count > 0);
            }
        });
    }

    private void loadProductsFromDatabase() {
        List<Product> products = productDAO.getAllProducts();
        masterProductList = FXCollections.observableArrayList(products);
        filteredData = new FilteredList<>(masterProductList, p -> true);
    }

    private void setupFilters() {
        // Search listener
        searchField.textProperty().addListener((obs, old, newVal) -> applyFilters());

        // Price slider listener
        if (priceSlider != null) {
            priceSlider.valueProperty().addListener((obs, old, newVal) -> {
                maxPrice = newVal.doubleValue();
                priceValueLabel.setText(String.format("Max: £%.0f", maxPrice));
                applyFilters();
            });
        }
    }

    private void applyFilters() {
        filteredData.setPredicate(product -> {
            String searchText = (searchField.getText() == null) ? "" : searchField.getText().toLowerCase();
            boolean matchesSearch = searchText.isEmpty() || product.getName().toLowerCase().contains(searchText);
            boolean matchesCategory = currentCategoryFilter.equals("All Categories") ||
                    product.getCategory().equalsIgnoreCase(currentCategoryFilter);
            boolean matchesPrice = product.getPrice() <= maxPrice;

            return matchesSearch && matchesCategory && matchesPrice;
        });
        renderProductCards();
    }

    private void renderProductCards() {
        productsGrid.getChildren().clear();
        for (Product product : filteredData) {
            productsGrid.getChildren().add(createProductCard(product));
        }
    }

    private VBox createProductCard(Product product) {
        VBox card = new VBox(12);
        card.getStyleClass().add("product-card");
        card.setPrefWidth(240);
        card.setAlignment(Pos.TOP_LEFT);

        Rectangle img = new Rectangle(210, 150);
        img.getStyleClass().add("product-image-placeholder");
        img.setArcWidth(15);
        img.setArcHeight(15);

        Label name = new Label(product.getName());
        name.getStyleClass().add("product-title");

        Label cat = new Label(product.getCategory());
        cat.getStyleClass().add("product-category");

        Label price = new Label(String.format("£%.2f", product.getPrice()));
        price.getStyleClass().add("product-price");

        Button actionBtn = new Button("Add to Order");
        actionBtn.getStyleClass().add("primary-button");
        actionBtn.setMaxWidth(Double.MAX_VALUE);
        actionBtn.setStyle("-fx-cursor: hand;");

        // Set action to add product to the draft list
        actionBtn.setOnAction(e -> {
            draftOrderItems.add(product);
            System.out.println("Added to draft: " + product.getName());
        });

        card.getChildren().addAll(img, name, cat, price, actionBtn);
        return card;
    }

    @FXML
    private void handleCategoryFilter(MouseEvent event) {
        if (activeCategoryMenu != null && activeCategoryMenu.isShowing()) {
            activeCategoryMenu.hide();
            return;
        }

        activeCategoryMenu = new ContextMenu();
        activeCategoryMenu.setOnShowing(e -> updateFilterVisuals(categoryFilterLabel, categoryArrow, true, currentCategoryFilter, "All Categories"));
        activeCategoryMenu.setOnHidden(e -> updateFilterVisuals(categoryFilterLabel, categoryArrow, false, currentCategoryFilter, "All Categories"));

        // Add Categories dynamically (could be pulled from DAO)
        String[] categories = {"All Categories", "Electronics", "Apparel", "Home Goods", "Accessories"};
        for (String cat : categories) {
            MenuItem item = new MenuItem(cat);
            item.setOnAction(e -> {
                currentCategoryFilter = cat;
                categoryFilterLabel.setText(cat);
                applyFilters();
            });
            activeCategoryMenu.getItems().add(item);
        }

        HBox source = (HBox) event.getSource();
        activeCategoryMenu.show(source, Side.BOTTOM, 0, 0);
    }

    /**
     * Logic to handle arrow flipping and active text styling.
     */
    private void updateFilterVisuals(Label label, SVGPath arrow, boolean isOpen, String current, String def) {
        label.getStyleClass().removeAll("dropdown-label-active", "dropdown-label-default");
        if (isOpen) {
            if (arrow != null) arrow.setContent(ARROW_UP);
            label.getStyleClass().add("dropdown-label-active");
        } else {
            if (arrow != null) arrow.setContent(ARROW_DOWN);
            label.getStyleClass().add(current.equals(def) ? "dropdown-label-default" : "dropdown-label-active");
        }
    }

    /**
     * Navigates to the final order confirmation page.
     */
    @FXML
    private void handleViewDraft(ActionEvent event) {
        // Save the list to session so the next page can see it
        UserSession.getInstance().setDraftOrderItems(draftOrderItems);

        try {
            com.mohammadkalaf.App.setRoot("fxml/FinalizeOrder");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}