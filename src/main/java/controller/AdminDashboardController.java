package controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import model.Train;
import service.FirestoreService;
import util.SceneSwitcher;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Optional;

public class AdminDashboardController implements Initializable {

    @FXML private TextField trainNameField;
    @FXML private TextField departureTimeField;
    @FXML private ComboBox<String> fromCombo;
    @FXML private ComboBox<String> toCombo;
    @FXML private Label addMessageLabel;
    @FXML private VBox trainsContainer;

    private static final String[] PLACES = {"Dhaka", "Chattogram", "Rajshahi", "Khulna",
            "Sylhet", "Barisal", "Rangpur"};

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        fromCombo.getItems().addAll(PLACES);
        toCombo.getItems().addAll(PLACES);
        loadTrains();
    }

    @FXML
    public void handleAddTrain() {
        String name = trainNameField.getText().trim();
        String from = fromCombo.getValue();
        String to = toCombo.getValue();
        String time = departureTimeField.getText().trim();

        if (name.isEmpty() || from == null || to == null || time.isEmpty()) {
            addMessageLabel.setText("Please fill all fields!");
            addMessageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        if (from.equals(to)) {
            addMessageLabel.setText("Departure and destination cannot be the same!");
            addMessageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        try {
            Train train = new Train();
            train.setTrainId("TR" + System.currentTimeMillis());
            train.setName(name);
            train.setFrom(from);
            train.setTo(to);
            train.setDepartureTime(time);

            FirestoreService.saveTrain(train);

            addMessageLabel.setText("Train added successfully!");
            addMessageLabel.setStyle("-fx-text-fill: green;");

            // Clear fields
            trainNameField.clear();
            departureTimeField.clear();
            fromCombo.setValue(null);
            toCombo.setValue(null);

            // Reload trains
            loadTrains();

        } catch (Exception e) {
            addMessageLabel.setText("Failed to add train: " + e.getMessage());
            addMessageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    public void loadTrains() {
        trainsContainer.getChildren().clear();

        try {
            List<Train> trains = FirestoreService.getAllTrains();

            if (trains.isEmpty()) {
                Label noTrains = new Label("No trains available.");
                noTrains.setStyle("-fx-font-size: 16; -fx-text-fill: #757575;");
                trainsContainer.getChildren().add(noTrains);
            } else {
                for (Train train : trains) {
                    trainsContainer.getChildren().add(createTrainCard(train));
                }
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to load trains: " + e.getMessage());
        }
    }

    private HBox createTrainCard(Train train) {
        HBox card = new HBox(20);
        card.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
        card.setPrefHeight(100);

        VBox trainInfo = new VBox(8);
        trainInfo.setStyle("-fx-alignment: center-left;");
        HBox.setHgrow(trainInfo, Priority.ALWAYS);

        Label trainName = new Label(train.getName());
        trainName.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #FF5722;");

        Label route = new Label(train.getFrom() + " → " + train.getTo());
        route.setStyle("-fx-font-size: 14; -fx-text-fill: #555;");

        Label time = new Label("Departure: " + train.getDepartureTime());
        time.setStyle("-fx-font-size: 14; -fx-text-fill: #555;");

        Label id = new Label("ID: " + train.getTrainId());
        id.setStyle("-fx-font-size: 12; -fx-text-fill: #999;");

        trainInfo.getChildren().addAll(trainName, route, time, id);

        // Buttons container
        VBox buttonsBox = new VBox(10);
        buttonsBox.setStyle("-fx-alignment: center;");

        Button viewSeatsBtn = new Button("View Seats");
        viewSeatsBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-pref-width: 120; -fx-pref-height: 40;");
        viewSeatsBtn.setOnAction(e -> viewTrainSeats(train));

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #F44336; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-pref-width: 120; -fx-pref-height: 40;");
        deleteBtn.setOnAction(e -> deleteTrain(train));

        buttonsBox.getChildren().addAll(viewSeatsBtn, deleteBtn);

        card.getChildren().addAll(trainInfo, buttonsBox);
        return card;
    }

    private void viewTrainSeats(Train train) {
        try {
            TrainSeatsViewController.setSelectedTrain(train);
            SceneSwitcher.switchScene("train_seats_view.fxml", "Railway Management System - View Seats");
        } catch (Exception e) {
            showAlert("Error", "Failed to load seat view: " + e.getMessage());
        }
    }

    private void deleteTrain(Train train) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete Train");
        confirmAlert.setHeaderText("Delete " + train.getName() + "?");
        confirmAlert.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                FirestoreService.deleteTrain(train.getTrainId());
                showAlert("Success", "Train deleted successfully!");
                loadTrains();
            } catch (Exception e) {
                showAlert("Error", "Failed to delete train: " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleLogout() {
        SceneSwitcher.switchScene("admin_login.fxml", "Railway Management System - Admin Login");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}