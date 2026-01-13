package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import util.SceneSwitcher;

public class AdminLoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    // Default admin credentials (in production, store in Firestore securely)
    private static final String ADMIN_EMAIL = "admin@railway.com";
    private static final String ADMIN_PASSWORD = "admin123";

    @FXML
    public void handleAdminLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please fill all fields!");
            return;
        }

        if (email.equals(ADMIN_EMAIL) && password.equals(ADMIN_PASSWORD)) {
            messageLabel.setText("Login successful!");
            messageLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            SceneSwitcher.switchScene("admin_dashboard.fxml", "Railway Management System - Admin Dashboard");
        } else {
            messageLabel.setText("Invalid admin credentials!");
            messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        }
    }

    @FXML
    public void goToUserLogin() {
        SceneSwitcher.switchScene("login.fxml", "Railway Management System - Login");
    }
}