package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import service.FirebaseAuthService;
import util.SceneSwitcher;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    @FXML
    public void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please fill all fields!");
            return;
        }

        try {
            String userId = FirebaseAuthService.login(email, password);
            messageLabel.setText("Login successful!");
            messageLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");

            // Navigate to user dashboard
            SceneSwitcher.switchScene("dashboard.fxml", "Railway Management System - Dashboard");
        } catch (Exception e) {
            messageLabel.setText("Login failed: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        }
    }

    @FXML
    public void goToRegister() {
        SceneSwitcher.switchScene("register.fxml", "Railway Management System - Register");
    }

    @FXML
    public void goToAdminLogin() {
        SceneSwitcher.switchScene("admin_login.fxml", "Railway Management System - Admin Login");
    }
}