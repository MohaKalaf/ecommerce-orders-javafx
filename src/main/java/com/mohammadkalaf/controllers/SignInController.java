package com.mohammadkalaf.controllers;

import com.mohammadkalaf.App;
import com.mohammadkalaf.dao.UserDAO;
import com.mohammadkalaf.models.User;
import com.mohammadkalaf.utils.AlertHelper;
import com.mohammadkalaf.utils.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class SignInController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button signInButton;

    private final UserDAO userDAO;

    public SignInController() {
        this.userDAO = new UserDAO();
    }

    @FXML
    private void handleSignIn(ActionEvent event) {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            AlertHelper.showCustomAlert(Alert.AlertType.ERROR, "Validation Error", "Please enter both an email and a password.");
            return;
        }

        User authenticatedUser = userDAO.authenticateUser(email, password);

        if (authenticatedUser != null) {
            UserSession.getInstance().setCurrentUser(authenticatedUser);

            try {
                App.setRoot("fxml/" + authenticatedUser.getDashboardView().replace(".fxml", ""));
            } catch (IOException e) {
                AlertHelper.showCustomAlert(Alert.AlertType.ERROR, "Loading Error", "Failed to load the dashboard.");
                e.printStackTrace();
            } catch (IllegalStateException e) {
                AlertHelper.showCustomAlert(Alert.AlertType.ERROR, "Not found Error", "Could not locate the dashboard fxml.\nFile doesn't exist?");
                e.printStackTrace();
            }

        } else {
            AlertHelper.showCustomAlert(Alert.AlertType.ERROR, "Authentication Failed", "Invalid email or password. Please try again.");
            passwordField.clear();
        }
    }
}