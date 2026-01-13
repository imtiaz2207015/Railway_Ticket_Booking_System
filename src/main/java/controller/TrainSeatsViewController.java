package controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.Train;
import service.FirestoreService;
import util.SceneSwitcher;
import java.net.URL;
import java.util.*;

public class TrainSeatsViewController implements Initializable {

    @FXML private Label trainLabel;
    @FXML private ToggleButton classAACBtn, classANonACBtn, classBBtn, classCBtn;
    @FXML private GridPane seatsGrid;
    @FXML private Label totalSeatsLabel, availableSeatsLabel, bookedSeatsLabel, occupancyLabel;

    private static Train selectedTrain;
    private String currentClass = "Class C";
    private List<String> bookedSeats = new ArrayList<>();

    public static void setSelectedTrain(Train train) {
        selectedTrain = train;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (selectedTrain != null) {
            trainLabel.setText(selectedTrain.getName() + " | " + selectedTrain.getFrom() + " → " + selectedTrain.getTo());
        }
        filterSeats();
    }

    @FXML
    public void filterSeats() {
        seatsGrid.getChildren().clear();

        if (classAACBtn.isSelected()) {
            currentClass = "Class A (AC)";
        } else if (classANonACBtn.isSelected()) {
            currentClass = "Class A (Non-AC)";
        } else if (classBBtn.isSelected()) {
            currentClass = "Class B";
        } else {
            currentClass = "Class C";
        }

        loadSeatsFromDatabase();
    }

    private void loadSeatsFromDatabase() {
        try {
            // Fetch all booked seats from Firestore database (across all dates for admin view)
            bookedSeats = FirestoreService.getAllBookedSeats(selectedTrain.getTrainId(), currentClass);
        } catch (Exception e) {
            bookedSeats = new ArrayList<>();
            showAlert("Error", "Failed to load booking data from database: " + e.getMessage());
        }

        generateSeats();
        updateStatistics();
    }
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR); // Or AlertType.INFORMATION
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    public void refreshView() {
        // Reload current class from database
        loadSeatsFromDatabase();
    }

    private void generateSeats() {
        String[] rows = {"A", "B", "C", "D", "E", "F", "G"};
        int seatsPerRow = 4;
        int seatsPerSide = 2; // Seats on each side of aisle

        if (currentClass.contains("Class B")) {
            seatsPerRow = 6;
            seatsPerSide = 3;
        } else if (currentClass.contains("Class C")) {
            seatsPerRow = 6;
            seatsPerSide = 3;
        }

        int rowIndex = 0;
        for (String row : rows) {
            int gridCol = 0;
            for (int col = 1; col <= seatsPerRow; col++) {
                // Add aisle gap after half the seats
                if (col == seatsPerSide + 1) {
                    // Create aisle spacer
                    Label aisleLabel = new Label("  ");
                    aisleLabel.setPrefSize(40, 60);
                    aisleLabel.setStyle("-fx-background-color: transparent;");
                    seatsGrid.add(aisleLabel, gridCol, rowIndex);
                    gridCol++;
                }

                String seatNumber = row + col;
                Button seatBtn = new Button(seatNumber);
                seatBtn.setPrefSize(60, 60);

                boolean isBooked = bookedSeats.contains(seatNumber);

                if (isBooked) {
                    // Red for booked
                    seatBtn.setStyle("-fx-background-color: #F44336; -fx-text-fill: white; -fx-font-weight: bold;");
                } else {
                    // Green for available
                    seatBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
                }

                // Disable interaction (view only)
                seatBtn.setDisable(true);
                seatBtn.setOpacity(1.0); // Keep full opacity even when disabled

                seatsGrid.add(seatBtn, gridCol, rowIndex);
                gridCol++;
            }
            rowIndex++;
        }
    }

    private void updateStatistics() {
        int totalSeats = 28; // 7 rows × 4 seats for Class A, or adjust based on class

        if (currentClass.contains("Class B") || currentClass.contains("Class C")) {
            totalSeats = 42; // 7 rows × 6 seats
        }

        int booked = bookedSeats.size();
        int available = totalSeats - booked;
        double occupancy = totalSeats > 0 ? (booked * 100.0 / totalSeats) : 0;

        totalSeatsLabel.setText(String.valueOf(totalSeats));
        availableSeatsLabel.setText(String.valueOf(available));
        bookedSeatsLabel.setText(String.valueOf(booked));
        occupancyLabel.setText(String.format("%.1f%%", occupancy));
    }

    @FXML
    public void goBack() {
        SceneSwitcher.switchScene("admin_dashboard.fxml", "Railway Management System - Admin Dashboard");
    }
}