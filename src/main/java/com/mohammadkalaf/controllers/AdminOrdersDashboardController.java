package com.mohammadkalaf.controllers;

import com.mohammadkalaf.App;
import com.mohammadkalaf.dao.OrderDAO;
import com.mohammadkalaf.models.Order;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdminOrdersDashboardController {

    @FXML
    private TableView<Order> ordersTable;

    @FXML
    private TableColumn<Order, Void> colId;

    @FXML
    private TableColumn<Order, String> colOrderId;

    @FXML
    private TableColumn<Order, String> colCustomer;

    @FXML
    private TableColumn<Order, String> colDate;

    @FXML
    private TableColumn<Order, String> colStatus;

    @FXML
    private TableColumn<Order, Void> colAction;

    @FXML
    private TextField searchField;

    @FXML
    private Label dateFilterLabel;

    @FXML
    private Label statusFilterLabel;

    @FXML
    private SVGPath dateArrow;

    @FXML
    private SVGPath statusArrow;

    @FXML
    private BreadcrumbsController breadcrumbsController;

    @FXML
    private VBox tableViewWrapper;

    @FXML
    private VBox orderDetailsWrapper;

    @FXML
    private Label orderDetailsPlaceholderText;

    // Pagination specific FXML bindings
    @FXML private HBox prevButtonContainer;
    @FXML private HBox nextButtonContainer;
    @FXML private HBox pageNumbersContainer;
    @FXML private Label prevButtonLabel;
    @FXML private Label nextButtonLabel;
    @FXML private SVGPath prevButtonIcon;
    @FXML private SVGPath nextButtonIcon;

    private OrderDAO orderDAO;
    private ObservableList<Order> masterOrderList;
    private FilteredList<Order> filteredData;
    private SortedList<Order> sortedData;
    private ObservableList<Order> currentPageData;

    // Constants for arrow path orientation
    private final String ARROW_DOWN = "M 0 0 L 4 4 L 8 0";
    private final String ARROW_UP = "M 0 4 L 4 0 L 8 4";

    // Internal state tracking for filters and pagination
    private String currentStatusFilter = "All Statuses";
    private String currentDateFilter = "All Time";
    private final int ITEMS_PER_PAGE = 10;
    private int currentPage = 1;
    private int totalPages = 1;

    // References to active menus to prevent redundant spawning
    private ContextMenu activeDateMenu;
    private ContextMenu activeStatusMenu;

    public AdminOrdersDashboardController() {
        this.orderDAO = new OrderDAO();
    }

    @FXML
    public void initialize() {
        currentPageData = FXCollections.observableArrayList();
        setupTableColumns();
        loadOrdersFromDatabase();
        setupSearchFilter();

        if (breadcrumbsController != null) {
            breadcrumbsController.setPageTitle("Orders");
        }
    }

    private void setupTableColumns() {
        // Generates the sequence number based on the item's index in the current page
        colId.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else {
                    int globalIndex = ((currentPage - 1) * ITEMS_PER_PAGE) + getIndex() + 1;
                    setText(String.valueOf(globalIndex));
                }
            }
        });

        colOrderId.setCellValueFactory(new PropertyValueFactory<>("orderNumber"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(status);
                    badge.getStyleClass().add("status-badge");
                    badge.getStyleClass().add("status-" + status.toLowerCase());
                    setGraphic(badge);
                }
            }
        });

        colAction.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    SVGPath icon = new SVGPath();
                    icon.setContent("M 20 13.333 L 20 21.333 C 20 22.040 19.719 22.718 19.218 23.218 C 18.718 23.719 18.040 24 17.333 24 L 2.666 24 C 1.959 24 1.281 23.719 0.781 23.218 C 0.280 22.718 0 22.040 0 21.333 L 0 6.666 C 0 5.959 0.280 5.281 0.781 4.781 C 1.281 4.280 1.959 4 2.666 4 L 10.666 4 M 16 0 L 24 0 L 24 8 M 24 0 L 9.333 14.666");
                    icon.setStroke(Color.web("#FFFFFF"));
                    icon.setStrokeWidth(3);
                    icon.setFill(Color.TRANSPARENT);
                    icon.setOpacity(0.7);

                    StackPane container = getStackPane(icon);

                    setGraphic(container);
                }
            }

            private StackPane getStackPane(SVGPath icon) {
                StackPane container = new StackPane(icon);
                container.setStyle("-fx-cursor: hand;");

                container.setOnMouseClicked(e -> {
                    // 1. Get the order from the current row
                    Order selectedOrder = getTableView().getItems().get(getIndex());

                    // 2. Save it to your UserSession
                    com.mohammadkalaf.utils.UserSession.getInstance().setSelectedOrder(selectedOrder);

                    // 3. Navigate to the details page
                    try {
                        App.setRoot("fxml/OrderDetails");
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                });
                return container;
            }
        });
    }

    private void loadOrdersFromDatabase() {
        List<Order> orders = orderDAO.getAllOrders();
        masterOrderList = FXCollections.observableArrayList(orders);
    }

    private void setupSearchFilter() {
        if (searchField == null) return;

        filteredData = new FilteredList<>(masterOrderList, p -> true);
        sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(ordersTable.comparatorProperty());

        // Binds the active page data exclusively to the table view
        ordersTable.setItems(currentPageData);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            applyFilters();
        });

        // Re-slice the data whenever the user sorts by a column header
        ordersTable.comparatorProperty().addListener((observable, oldValue, newValue) -> {
            updatePageView();
        });

        // Initial render
        applyFilters();
    }

    // Synchronizes the table view with text search, status filters, and date range constraints
    private void applyFilters() {
        if (filteredData == null) return;

        filteredData.setPredicate(order -> {
            String searchText = searchField.getText() == null ? "" : searchField.getText().toLowerCase();
            boolean matchesSearch = searchText.isEmpty() ||
                    String.valueOf(order.getOrderId()).contains(searchText) ||
                    order.getOrderNumber().toLowerCase().contains(searchText) ||
                    order.getCustomerName().toLowerCase().contains(searchText) ||
                    String.valueOf(order.getCustomerId()).contains(searchText) ||
                    order.getStatus().toLowerCase().contains(searchText) ||
                    order.getDate().toLowerCase().contains(searchText);

            if (!matchesSearch) return false;

            boolean matchesStatus = currentStatusFilter.equals("All Statuses") ||
                    order.getStatus().equalsIgnoreCase(currentStatusFilter);

            if (!matchesStatus) return false;

            if (currentDateFilter.equals("All Time")) return true;

            try {
                LocalDate orderDate = LocalDate.parse(order.getDate(), DateTimeFormatter.ISO_LOCAL_DATE);
                LocalDate today = LocalDate.now();

                switch (currentDateFilter) {
                    case "Last 7 Days":
                        return !orderDate.isBefore(today.minusDays(7));
                    case "Last 30 Days":
                        return !orderDate.isBefore(today.minusDays(30));
                    case "This Month":
                        return orderDate.getMonth() == today.getMonth() && orderDate.getYear() == today.getYear();
                    default:
                        return true;
                }
            } catch (Exception e) {
                return true;
            }
        });

        // Reset to page 1 whenever search criteria significantly change the dataset
        currentPage = 1;
        updatePaginationEngine();
    }

    // Calculates boundaries, renders page labels, and triggers data extraction
    private void updatePaginationEngine() {
        totalPages = (int) Math.ceil((double) filteredData.size() / ITEMS_PER_PAGE);
        if (totalPages == 0) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        renderPageNumbers();
        updatePageView();
    }

    // Slices the master sorted list to fit the bounds of the current page
    private void updatePageView() {
        int fromIndex = (currentPage - 1) * ITEMS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ITEMS_PER_PAGE, sortedData.size());

        if (fromIndex <= toIndex && fromIndex < sortedData.size()) {
            currentPageData.setAll(sortedData.subList(fromIndex, toIndex));
        } else {
            currentPageData.clear();
        }

        updateNavigationButtonStates();
    }

    // Generates the physical labels for the pagination controls natively, supporting ellipses logic
    private void renderPageNumbers() {
        pageNumbersContainer.getChildren().clear();
        int maxPagesToShow = 5;

        if (totalPages <= maxPagesToShow) {
            for (int i = 1; i <= totalPages; i++) {
                pageNumbersContainer.getChildren().add(createPageLabel(i));
            }
        } else {
            if (currentPage <= 3) {
                for (int i = 1; i <= 4; i++) pageNumbersContainer.getChildren().add(createPageLabel(i));
                pageNumbersContainer.getChildren().add(createEllipsis());
                pageNumbersContainer.getChildren().add(createPageLabel(totalPages));
            } else if (currentPage >= totalPages - 2) {
                pageNumbersContainer.getChildren().add(createPageLabel(1));
                pageNumbersContainer.getChildren().add(createEllipsis());
                for (int i = totalPages - 3; i <= totalPages; i++) pageNumbersContainer.getChildren().add(createPageLabel(i));
            } else {
                pageNumbersContainer.getChildren().add(createPageLabel(1));
                pageNumbersContainer.getChildren().add(createEllipsis());
                pageNumbersContainer.getChildren().add(createPageLabel(currentPage - 1));
                pageNumbersContainer.getChildren().add(createPageLabel(currentPage));
                pageNumbersContainer.getChildren().add(createPageLabel(currentPage + 1));
                pageNumbersContainer.getChildren().add(createEllipsis());
                pageNumbersContainer.getChildren().add(createPageLabel(totalPages));
            }
        }
    }

    private Label createPageLabel(int pageNumber) {
        Label label = new Label(String.valueOf(pageNumber));
        if (pageNumber == currentPage) {
            label.getStyleClass().add("pagination-page-active");
        } else {
            label.getStyleClass().add("pagination-page");
        }
        label.setOnMouseClicked(e -> {
            currentPage = pageNumber;
            updatePaginationEngine();
        });
        return label;
    }

    private Label createEllipsis() {
        Label label = new Label("...");
        label.getStyleClass().add("pagination-gap");
        return label;
    }

    // Handles the opacity and stylings of the navigation limits
    private void updateNavigationButtonStates() {
        if (currentPage == 1) {
            prevButtonContainer.getStyleClass().setAll("pagination-button-disabled");
            prevButtonLabel.getStyleClass().setAll("pagination-label-disabled");
            prevButtonIcon.setOpacity(0.5);
        } else {
            prevButtonContainer.getStyleClass().setAll("pagination-button");
            prevButtonLabel.getStyleClass().setAll("pagination-label");
            prevButtonIcon.setOpacity(1.0);
        }

        if (currentPage == totalPages) {
            nextButtonContainer.getStyleClass().setAll("pagination-button-disabled");
            nextButtonLabel.getStyleClass().setAll("pagination-label-disabled");
            nextButtonIcon.setOpacity(0.5);
        } else {
            nextButtonContainer.getStyleClass().setAll("pagination-button");
            nextButtonLabel.getStyleClass().setAll("pagination-label");
            nextButtonIcon.setOpacity(1.0);
        }
    }

    // Adjusts label color and arrow orientation based on menu state and active selection
    private void updateFilterVisuals(Label label, SVGPath arrow, boolean isMenuOpen, String currentValue, String defaultValue) {

        // Strip away any leftover inline styles
        label.setStyle("");

        // Remove active state classes to ensure a clean slate
        label.getStyleClass().removeAll("dropdown-label-active", "dropdown-label-default");

        if (isMenuOpen) {
            arrow.setContent(ARROW_UP);
            label.getStyleClass().add("dropdown-label-active");
        } else {
            arrow.setContent(ARROW_DOWN);
            if (currentValue.equals(defaultValue)) {
                label.getStyleClass().add("dropdown-label-default");
            } else {
                label.getStyleClass().add("dropdown-label-active");
            }
        }
    }

    private void showOrderDetails(Order order) {
        if (breadcrumbsController != null) {
            breadcrumbsController.showDetailsBreadcrumb("Order " + order.getOrderNumber(), () -> returnToMainOrders());
        }

        tableViewWrapper.setVisible(false);
        tableViewWrapper.setManaged(false);

        orderDetailsPlaceholderText.setText("Displaying detailed breakdown for " + order.getOrderNumber());
        orderDetailsWrapper.setVisible(true);
        orderDetailsWrapper.setManaged(true);
    }

    private void returnToMainOrders() {
        orderDetailsWrapper.setVisible(false);
        orderDetailsWrapper.setManaged(false);

        tableViewWrapper.setVisible(true);
        tableViewWrapper.setManaged(true);
    }

    @FXML
    private void handleCreateOrder(ActionEvent event) {
        try {
            com.mohammadkalaf.utils.UserSession.getInstance().setActiveTab("Products");

            App.setRoot("fxml/ProductsDashboard");

        } catch (IOException e) {
            System.err.println("Failed to navigate to Products Dashboard:");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDateRangeFilter(MouseEvent event) {
        if (activeDateMenu != null && activeDateMenu.isShowing()) {
            activeDateMenu.hide();
            return;
        }

        activeDateMenu = new ContextMenu();
        activeDateMenu.setOnShowing(e -> updateFilterVisuals(dateFilterLabel, dateArrow, true, currentDateFilter, "All Time"));
        activeDateMenu.setOnHidden(e -> updateFilterVisuals(dateFilterLabel, dateArrow, false, currentDateFilter, "All Time"));

        String[] ranges = {"Last 7 Days", "Last 30 Days", "This Month", "All Time"};
        for (String range : ranges) {
            MenuItem item = new MenuItem(range);
            item.setOnAction(e -> {
                currentDateFilter = range;
                if (dateFilterLabel != null) dateFilterLabel.setText(range);
                applyFilters();
            });
            activeDateMenu.getItems().add(item);
        }

        HBox source = (HBox) event.getSource();
        activeDateMenu.show(source, Side.BOTTOM, 0, 0);
    }

    @FXML
    private void handleStatusFilter(MouseEvent event) {
        if (activeStatusMenu != null && activeStatusMenu.isShowing()) {
            activeStatusMenu.hide();
            return;
        }

        activeStatusMenu = new ContextMenu();
        activeStatusMenu.setOnShowing(e -> updateFilterVisuals(statusFilterLabel, statusArrow, true, currentStatusFilter, "All Statuses"));
        activeStatusMenu.setOnHidden(e -> updateFilterVisuals(statusFilterLabel, statusArrow, false, currentStatusFilter, "All Statuses"));

        String[] statuses = {"All Statuses", "Pending", "Processing", "Shipped", "Delivered", "Returned", "Cancelled"};
        for (String status : statuses) {
            MenuItem item = new MenuItem(status);
            item.setOnAction(e -> {
                currentStatusFilter = status;
                if (statusFilterLabel != null) statusFilterLabel.setText(status);
                applyFilters();
            });
            activeStatusMenu.getItems().add(item);
        }

        HBox source = (HBox) event.getSource();
        activeStatusMenu.show(source, Side.BOTTOM, 0, 0);
    }

    @FXML
    private void handlePreviousPage(MouseEvent event) {
        if (currentPage > 1) {
            currentPage--;
            updatePaginationEngine();
        }
    }

    @FXML
    private void handleNextPage(MouseEvent event) {
        if (currentPage < totalPages) {
            currentPage++;
            updatePaginationEngine();
        }
    }
}