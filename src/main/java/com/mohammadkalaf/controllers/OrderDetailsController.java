package com.mohammadkalaf.controllers;

import com.mohammadkalaf.App;
import com.mohammadkalaf.dao.OrderDAO;
import com.mohammadkalaf.models.Order;
import com.mohammadkalaf.models.OrderDetails;
import com.mohammadkalaf.utils.AlertHelper;
import com.mohammadkalaf.utils.UserSession;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.shape.SVGPath;

import java.io.IOException;
import java.util.List;

public class OrderDetailsController {

    @FXML private TextField searchField;
    @FXML private Label lblOrderNumber;
    @FXML private Label lblOrderStatus;

    @FXML private TableView<OrderDetailRow> orderDetailsTable;
    @FXML private TableColumn<OrderDetailRow, Integer> colNo;
    @FXML private TableColumn<OrderDetailRow, String> colProductId;
    @FXML private TableColumn<OrderDetailRow, String> colProductName;
    @FXML private TableColumn<OrderDetailRow, Integer> colQuantity;
    @FXML private TableColumn<OrderDetailRow, String> colTotalPrice;
    @FXML private TableColumn<OrderDetailRow, Void> colAction;

    @FXML private HBox prevButtonContainer;
    @FXML private HBox nextButtonContainer;
    @FXML private HBox pageNumbersContainer;
    @FXML private Label prevButtonLabel;
    @FXML private Label nextButtonLabel;
    @FXML private SVGPath prevButtonIcon;

    @FXML private BreadcrumbsController breadcrumbsController;

    private final ObservableList<OrderDetailRow> masterDataList = FXCollections.observableArrayList();
    private FilteredList<OrderDetailRow> filteredData;

    private int currentPage = 1;
    private int totalPages = 1;
    private final int ITEMS_PER_PAGE = 8;

    private Order currentOrder;

    @FXML
    public void initialize() {
        // Retrieve the selected order from the session to populate the view context
        currentOrder = UserSession.getInstance().getSelectedOrder();

        if (currentOrder != null) {
            lblOrderNumber.setText(currentOrder.getOrderNumber());
            lblOrderStatus.setText(currentOrder.getStatus());

            if (breadcrumbsController != null) {
                breadcrumbsController.setPageTitle("Orders");
                breadcrumbsController.showDetailsBreadcrumb(currentOrder.getOrderNumber(), () -> {
                    try {
                        App.setRoot("fxml/AdminOrdersDashboard");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
            }
        }

        setupTableColumns();
        loadOrderData();
        setupSearchFilter();
    }

    private void setupTableColumns() {
        colNo.setCellValueFactory(d -> d.getValue().indexProperty().asObject());
        colProductId.setCellValueFactory(d -> d.getValue().productIdProperty());
        colProductName.setCellValueFactory(d -> d.getValue().productNameProperty());
        colQuantity.setCellValueFactory(d -> d.getValue().quantityProperty().asObject());
        colTotalPrice.setCellValueFactory(d -> d.getValue().totalPriceProperty());

        colAction.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Button deleteBtn = new Button();
                    SVGPath trashIcon = new SVGPath();
                    trashIcon.setContent("M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2M10 11v6M14 11v6");
                    trashIcon.setFill(javafx.scene.paint.Color.TRANSPARENT);
                    trashIcon.setStroke(javafx.scene.paint.Color.valueOf("#FF3A37"));
                    trashIcon.setStrokeWidth(2.0);

                    deleteBtn.setGraphic(trashIcon);
                    deleteBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");

                    deleteBtn.setOnAction(e -> {
                        OrderDetailRow selected = getTableView().getItems().get(getIndex());

                        // Execute the deletion from the database via OrderDAO
                        OrderDAO orderDAO = new OrderDAO();
                        boolean isDeleted = orderDAO.deleteOrderLineItem(selected.getOrderDetailId());

                        if (isDeleted) {
                            // If database deletion succeeds, remove the item from the observable list
                            masterDataList.remove(selected);
                            updatePaginationEngine();
                        } else {
                            AlertHelper.showCustomAlert(Alert.AlertType.ERROR, "Database Error", "The item could not be removed from the database.");
                        }
                    });

                    setGraphic(deleteBtn);
                    setAlignment(javafx.geometry.Pos.CENTER);
                }
            }
        });
    }

    private void loadOrderData() {
        if (currentOrder == null) return;

        // Clear existing data and load actual order details from the database
        masterDataList.clear();
        OrderDAO orderDAO = new OrderDAO();
        List<OrderDetails> lineItems = orderDAO.getOrderLineItems(currentOrder.getOrderId());

        int index = 1;
        for (OrderDetails item : lineItems) {
            String formattedId = String.format("%04d", item.getProductId());

            masterDataList.add(new OrderDetailRow(
                    index++,
                    item.getOrderDetailId(), // Database primary key required for deletion logic
                    formattedId,
                    item.getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice()
            ));
        }
    }

    private void setupSearchFilter() {
        filteredData = new FilteredList<>(masterDataList, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(row -> {
                if (newValue == null || newValue.trim().isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();
                return row.getProductName().toLowerCase().contains(lowerCaseFilter) ||
                        row.getProductId().toLowerCase().contains(lowerCaseFilter);
            });
            updatePaginationEngine();
        });

        orderDetailsTable.setItems(filteredData);
        updatePaginationEngine();
    }

    private void updatePaginationEngine() {
        totalPages = (int) Math.ceil((double) filteredData.size() / ITEMS_PER_PAGE);
        if (totalPages == 0) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        pageNumbersContainer.getChildren().clear();
        Label pageLabel = new Label(String.valueOf(currentPage));
        pageLabel.getStyleClass().add("pagination-page-active");
        pageNumbersContainer.getChildren().add(pageLabel);

        updateNavigationButtonStates();
    }

    private void updateNavigationButtonStates() {
        boolean hasPrev = currentPage > 1;
        boolean hasNext = currentPage < totalPages;

        prevButtonContainer.getStyleClass().setAll(hasPrev ? "pagination-button" : "pagination-button-disabled");
        prevButtonLabel.getStyleClass().setAll(hasPrev ? "pagination-label" : "pagination-label-disabled");
        prevButtonIcon.setOpacity(hasPrev ? 1.0 : 0.5);

        nextButtonContainer.getStyleClass().setAll(hasNext ? "pagination-button" : "pagination-button-disabled");
        nextButtonLabel.getStyleClass().setAll(hasNext ? "pagination-label" : "pagination-label-disabled");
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

    @FXML
    private void handleMessageCustomer(ActionEvent event) {
        String customerName = currentOrder != null ? currentOrder.getCustomerName() : "the customer";
        AlertHelper.showCustomAlert(Alert.AlertType.INFORMATION, "Message Customer", "Opening communication portal for " + customerName + ".");
    }

    @FXML
    private void handleReturnOrder(ActionEvent event) {
        AlertHelper.showCustomAlert(Alert.AlertType.WARNING, "Return Order", "Initiating Return Merchandise Authorization (RMA) process.");
    }

    @FXML
    private void handleCancelOrder(ActionEvent event) {
        String orderNum = currentOrder != null ? currentOrder.getOrderNumber() : "this order";
        AlertHelper.showCustomAlert(Alert.AlertType.INFORMATION, "Order Cancelled", "Order " + orderNum + " has been successfully cancelled and inventory restocked.");
        try {
            App.setRoot("fxml/AdminOrdersDashboard");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static class OrderDetailRow {
        private final SimpleIntegerProperty index;
        private final int orderDetailId; // Maps to order_details database primary key
        private final SimpleStringProperty productId;
        private final SimpleStringProperty productName;
        private final SimpleIntegerProperty quantity;
        private final SimpleStringProperty totalPrice;

        public OrderDetailRow(int index, int orderDetailId, String productId, String productName, int quantity, double unitPrice) {
            this.index = new SimpleIntegerProperty(index);
            this.orderDetailId = orderDetailId;
            this.productId = new SimpleStringProperty(productId);
            this.productName = new SimpleStringProperty(productName);
            this.quantity = new SimpleIntegerProperty(quantity);
            this.totalPrice = new SimpleStringProperty(String.format("£%.2f", unitPrice * quantity));
        }

        public SimpleIntegerProperty indexProperty() { return index; }
        public int getOrderDetailId() { return orderDetailId; }
        public String getProductId() { return productId.get(); }
        public SimpleStringProperty productIdProperty() { return productId; }
        public String getProductName() { return productName.get(); }
        public SimpleStringProperty productNameProperty() { return productName; }
        public SimpleIntegerProperty quantityProperty() { return quantity; }
        public SimpleStringProperty totalPriceProperty() { return totalPrice; }
    }
}