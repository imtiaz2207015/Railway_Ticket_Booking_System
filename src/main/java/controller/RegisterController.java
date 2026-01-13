package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.User;
import service.FirebaseAuthService;
import service.FirestoreService;
import util.SceneSwitcher;

public class RegisterController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField mobileField;
    @FXML private TextField nidField;
    @FXML private Label messageLabel;

    @FXML
    public void handleRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String mobile = mobileField.getText().trim();
        String nid = nidField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() ||
                mobile.isEmpty() || nid.isEmpty()) {
            messageLabel.setText("Please fill all fields!");
            return;
        }

        try {
            // Register with Firebase Auth
            String userId = FirebaseAuthService.register(email, password);

            // Save user data to Firestore
            User user = new User(userId, name, email, mobile, nid);
            FirestoreService.saveUser(user);

            messageLabel.setText("Registration successful! Redirecting to login...");
            messageLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");

            // Redirect to login after 2 seconds
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    javafx.application.Platform.runLater(this::goToLogin);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

        } catch (Exception e) {
            messageLabel.setText("Registration failed: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        }
    }

    @FXML
    public void goToLogin() {
        SceneSwitcher.switchScene("login.fxml", "Railway Management System - Login");
    }
}