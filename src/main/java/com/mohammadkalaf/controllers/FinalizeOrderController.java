package com.mohammadkalaf.controllers;

import com.mohammadkalaf.App;
import com.mohammadkalaf.dao.OrderDAO;
import com.mohammadkalaf.dao.ProductDAO;
import com.mohammadkalaf.dao.UserDAO;
import com.mohammadkalaf.models.Customer;
import com.mohammadkalaf.models.Order;
import com.mohammadkalaf.models.OrderDetails;
import com.mohammadkalaf.models.Product;
import com.mohammadkalaf.utils.AlertHelper;
import com.mohammadkalaf.utils.UserSession;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FinalizeOrderController {

    @FXML private TableView<CartItem> orderItemsTable;
    @FXML private TableColumn<CartItem, String> colItemName;
    @FXML private TableColumn<CartItem, Double> colItemPrice;
    @FXML private TableColumn<CartItem, Integer> colItemQty;
    @FXML private TableColumn<CartItem, Double> colItemTotal;
    @FXML private TableColumn<CartItem, Void> colItemAction;

    @FXML private Label lblSubtotal, lblTotal;
    @FXML private BreadcrumbsController breadcrumbsController;

    @FXML private TextField customerSearchField;
    @FXML private VBox selectedCustomerBox;
    @FXML private Label lblCustomerName;
    @FXML private Label lblCustomerEmail;

    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
    private final double SHIPPING_FEE = 5.00;

    private final UserDAO userDAO = new UserDAO();
    private final ContextMenu customerSearchMenu = new ContextMenu();
    private int selectedCustomerId = -1;

    @FXML
    public void initialize() {
        if (breadcrumbsController != null) {
            breadcrumbsController.setPageTitle("Create Order");
            breadcrumbsController.showDetailsBreadcrumb("Finalize Details", () -> {
                try { App.setRoot("fxml/ProductsDashboard"); } catch (IOException e) { e.printStackTrace(); }
            });
        }

        setupTableColumns();
        loadItemsFromSession();
        calculateTotals();
        setupCustomerSearch();
    }

    private void setupCustomerSearch() {
        customerSearchField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused && customerSearchMenu.isShowing()) {
                customerSearchMenu.hide();
            }
        });

        customerSearchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().length() < 2) {
                customerSearchMenu.hide();
                return;
            }

            List<Customer> matchingCustomers = userDAO.searchCustomers(newValue.trim());
            customerSearchMenu.getItems().clear();

            if (!matchingCustomers.isEmpty()) {
                for (Customer customer : matchingCustomers) {
                    MenuItem item = new MenuItem(customer.getFirstName() + " " + customer.getLastName() + " (" + customer.getEmail() + ")");
                    item.setOnAction(e -> selectCustomer(customer));
                    customerSearchMenu.getItems().add(item);
                }

                if (customerSearchField.getScene() != null && customerSearchField.getScene().getWindow() != null) {
                    customerSearchMenu.show(customerSearchField, Side.BOTTOM, 0, 0);

                    customerSearchField.requestFocus();
                    customerSearchField.positionCaret(customerSearchField.getText().length());
                }
            } else {
                customerSearchMenu.hide();
            }
        });
    }

    private void selectCustomer(Customer customer) {
        selectedCustomerId = customer.getSpecificRoleId();
        lblCustomerName.setText(customer.getFirstName() + " " + customer.getLastName());
        lblCustomerEmail.setText(customer.getEmail());

        selectedCustomerBox.setVisible(true);
        selectedCustomerBox.setManaged(true);

        customerSearchField.clear();
        customerSearchField.setPromptText("Change customer...");
    }

    private void setupTableColumns() {
        colItemName.setCellValueFactory(d -> d.getValue().nameProperty());
        colItemPrice.setCellValueFactory(d -> d.getValue().priceProperty().asObject());
        colItemQty.setCellValueFactory(d -> d.getValue().quantityProperty().asObject());
        colItemTotal.setCellValueFactory(d -> d.getValue().totalProperty().asObject());

        colItemQty.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer qty, boolean empty) {
                super.updateItem(qty, empty);
                if (empty) setGraphic(null);
                else {
                    CartItem item = getTableView().getItems().get(getIndex());
                    HBox box = new HBox(10);
                    box.setAlignment(javafx.geometry.Pos.CENTER);

                    Button minus = new Button("-");
                    minus.setOnAction(e -> {
                        if (item.getQuantity() > 1) {
                            item.setQuantity(item.getQuantity() - 1);
                            calculateTotals();
                            getTableView().refresh();
                        }
                    });

                    Label lblQty = new Label(String.valueOf(qty));

                    Button plus = new Button("+");
                    plus.setOnAction(e -> {
                        item.setQuantity(item.getQuantity() + 1);
                        calculateTotals();
                        getTableView().refresh();
                    });

                    box.getChildren().addAll(minus, lblQty, plus);
                    setGraphic(box);
                }
            }
        });

        colItemPrice.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Double p, boolean e) {
                super.updateItem(p, e);
                setText(e ? null : String.format("£%.2f", p));
            }
        });

        colItemTotal.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Double p, boolean e) {
                super.updateItem(p, e);
                setText(e ? null : String.format("£%.2f", p));
            }
        });
    }

    private void loadItemsFromSession() {
        if (UserSession.getInstance().getDraftOrderItems() != null) {
            for (Product p : UserSession.getInstance().getDraftOrderItems()) {
                cartItems.add(new CartItem(p));
            }
        }
        orderItemsTable.setItems(cartItems);
    }

    private void calculateTotals() {
        double subtotal = cartItems.stream().mapToDouble(CartItem::getTotal).sum();
        lblSubtotal.setText(String.format("£%.2f", subtotal));
        lblTotal.setText(String.format("£%.2f", subtotal + SHIPPING_FEE));
    }

    @FXML
    private void handlePlaceOrder(ActionEvent event) {
        if (cartItems.isEmpty()) {
            AlertHelper.showCustomAlert(Alert.AlertType.WARNING, "Empty Order", "Cannot place an empty order. Please add products first.");
            return;
        }

        if (selectedCustomerId == -1) {
            AlertHelper.showCustomAlert(Alert.AlertType.WARNING, "Customer Selection Required", "Please select a customer before finalizing the order.");
            return;
        }

        try {
            String orderNum = "ORD-" + (System.currentTimeMillis() % 100000);
            String customerName = lblCustomerName.getText();
            String date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
            String status = "Pending";

            double subtotal = cartItems.stream().mapToDouble(CartItem::getTotal).sum();
            double totalOrderPrice = subtotal + SHIPPING_FEE;

            Order newOrder = new Order(orderNum, customerName, selectedCustomerId, date, status, totalOrderPrice);

            for (CartItem item : cartItems) {
                Product product = item.getProduct();
                OrderDetails detail = new OrderDetails(
                        product.getProductId(),
                        product.getName(),
                        product.getPrice(),
                        item.getQuantity()
                );
                newOrder.addLineItem(detail);
            }

            OrderDAO orderDAO = new OrderDAO();
            boolean isSuccessful = orderDAO.placeOrder(newOrder);

            if (isSuccessful) {
                ProductDAO productDAO = new ProductDAO();
                for (CartItem item : cartItems) {
                    productDAO.updateInventoryAfterSale(item.getProduct().getProductId(), item.getQuantity());
                }

                AlertHelper.showCustomAlert(Alert.AlertType.INFORMATION, "Order Placed", "Order successful!\nGenerating invoice...");

                UserSession.getInstance().getDraftOrderItems().clear();
                App.setRoot("fxml/AdminOrdersDashboard");

            } else {
                AlertHelper.showCustomAlert(Alert.AlertType.ERROR, "Order Failed", "Order placement failed due to a database error.");
            }

        } catch (Exception e) {
            System.err.println("CRITICAL ERROR: Failed during order placement pipeline.");
            e.printStackTrace();
            AlertHelper.showCustomAlert(Alert.AlertType.ERROR, "Critical Error", "Failed during order placement. Please check the console logs.");
        }
    }

    public static class CartItem {
        private final Product product;
        private final SimpleIntegerProperty quantity = new SimpleIntegerProperty(1);

        public CartItem(Product product) {
            this.product = product;
        }

        public Product getProduct() {
            return product;
        }

        public String getName() { return product.getName(); }
        public javafx.beans.property.StringProperty nameProperty() { return new javafx.beans.property.SimpleStringProperty(product.getName()); }

        public double getPrice() { return product.getPrice(); }
        public javafx.beans.property.DoubleProperty priceProperty() { return new javafx.beans.property.SimpleDoubleProperty(product.getPrice()); }

        public int getQuantity() { return quantity.get(); }
        public void setQuantity(int q) { this.quantity.set(q); }
        public SimpleIntegerProperty quantityProperty() { return quantity; }

        public double getTotal() { return getPrice() * getQuantity(); }
        public javafx.beans.property.DoubleProperty totalProperty() { return new javafx.beans.property.SimpleDoubleProperty(getTotal()); }
    }
}