package controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import model.Train;
import model.User;
import service.FirebaseAuthService;
import service.FirestoreService;
import util.SceneSwitcher;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class UserDashboardController implements Initializable {

    @FXML private Label userLabel;
    @FXML private ComboBox<String> fromCombo;
    @FXML private ComboBox<String> toCombo;
    @FXML private DatePicker datePicker;
    @FXML private VBox trainsContainer;

    private static final String[] PLACES = {"Dhaka", "Chattogram", "Rajshahi", "Khulna",
            "Sylhet", "Barisal", "Rangpur"};

    private String selectedDate;
    private String selectedFrom;
    private String selectedTo;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Populate combo boxes
        fromCombo.getItems().addAll(PLACES);
        toCombo.getItems().addAll(PLACES);

        // Load user info
        try {
            String userId = FirebaseAuthService.getCurrentUserId();
            User user = FirestoreService.getUser(userId);
            if (user != null) {
                userLabel.setText("Welcome, " + user.getName());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleSearch() {
        selectedFrom = fromCombo.getValue();
        selectedTo = toCombo.getValue();
        LocalDate date = datePicker.getValue();

        if (selectedFrom == null || selectedTo == null || date == null) {
            showAlert("Error", "Please fill all search fields!");
            return;
        }

        if (selectedFrom.equals(selectedTo)) {
            showAlert("Error", "Departure and destination cannot be the same!");
            return;
        }

        selectedDate = date.toString();

        try {
            List<Train> trains = FirestoreService.getAllTrains();
            trainsContainer.getChildren().clear();

            for (Train train : trains) {
                if (train.getFrom().equals(selectedFrom) && train.getTo().equals(selectedTo)) {
                    trainsContainer.getChildren().add(createTrainCard(train));
                }
            }

            if (trainsContainer.getChildren().isEmpty()) {
                Label noTrains = new Label("No trains available for this route.");
                noTrains.setStyle("-fx-font-size: 16; -fx-text-fill: #757575;");
                trainsContainer.getChildren().add(noTrains);
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to load trains: " + e.getMessage());
        }
    }

    private HBox createTrainCard(Train train) {
        HBox card = new HBox(20);
        card.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
        card.setPrefHeight(100);

        VBox trainInfo = new VBox(10);
        trainInfo.setStyle("-fx-alignment: center-left;");
        HBox.setHgrow(trainInfo, Priority.ALWAYS);

        Label trainName = new Label(train.getName());
        trainName.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #2196F3;");

        Label route = new Label(train.getFrom() + " → " + train.getTo());
        route.setStyle("-fx-font-size: 14; -fx-text-fill: #555;");

        Label time = new Label("Departure: " + train.getDepartureTime());
        time.setStyle("-fx-font-size: 14; -fx-text-fill: #555;");

        trainInfo.getChildren().addAll(trainName, route, time);

        Button selectBtn = new Button("Select");
        selectBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-pref-width: 120; -fx-pref-height: 40;");
        selectBtn.setOnAction(e -> goToSeatSelection(train));

        card.getChildren().addAll(trainInfo, selectBtn);
        return card;
    }

    private void goToSeatSelection(Train train) {
        try {
            SeatSelectionController.setSelectedTrain(train);
            SeatSelectionController.setTravelDate(selectedDate);
            SceneSwitcher.switchScene("seat_selection.fxml", "Railway Management System - Seat Selection");
        } catch (Exception e) {
            showAlert("Error", "Failed to load seat selection: " + e.getMessage());
        }
    }

    @FXML
    public void handleLogout() {
        FirebaseAuthService.logout();
        SceneSwitcher.switchScene("login.fxml", "Railway Management System - Login");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}