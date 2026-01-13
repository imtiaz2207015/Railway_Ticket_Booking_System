package controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import model.Booking;
import model.Train;
import model.User;
import service.FirebaseAuthService;
import service.FirestoreService;
import service.PdfService;
import util.SceneSwitcher;
import java.io.File;
import java.net.URL;
import java.util.*;

public class SeatSelectionController implements Initializable {

    @FXML private Label trainLabel;
    @FXML private ToggleButton classAACBtn, classANonACBtn, classBBtn, classCBtn;
    @FXML private GridPane seatsGrid;
    @FXML private Label selectedClassLabel, seatCountLabel, seatsListLabel, pricePerSeatLabel, totalPriceLabel;
    @FXML private Button confirmBtn;

    private static Train selectedTrain;
    private static String travelDate;

    private String currentClass = "Class C";
    private Set<String> selectedSeats = new HashSet<>();
    private List<String> bookedSeats = new ArrayList<>();
    private Map<String, Double> classPrices = new HashMap<>();

    public static void setSelectedTrain(Train train) {
        selectedTrain = train;
    }

    public static void setTravelDate(String date) {
        travelDate = date;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (selectedTrain != null) {
            trainLabel.setText(selectedTrain.getName() + " | " + selectedTrain.getFrom() + " → " + selectedTrain.getTo());
        }

        // Set class prices
        classPrices.put("Class A (AC)", 1500.0);
        classPrices.put("Class A (Non-AC)", 1200.0);
        classPrices.put("Class B", 800.0);
        classPrices.put("Class C", 500.0);

        filterSeats();
    }

    @FXML
    public void filterSeats() {
        selectedSeats.clear();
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

        try {
            bookedSeats = FirestoreService.getBookedSeats(selectedTrain.getTrainId(), travelDate, currentClass);
        } catch (Exception e) {
            bookedSeats = new ArrayList<>();
        }

        generateSeats();
        updateSummary();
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
                    seatBtn.setStyle("-fx-background-color: #F44336; -fx-text-fill: white; -fx-font-weight: bold;");
                    seatBtn.setDisable(true);
                } else {
                    seatBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
                    seatBtn.setOnAction(e -> toggleSeat(seatNumber, seatBtn));
                }

                seatsGrid.add(seatBtn, gridCol, rowIndex);
                gridCol++;
            }
            rowIndex++;
        }
    }

    private void toggleSeat(String seatNumber, Button btn) {
        if (selectedSeats.contains(seatNumber)) {
            selectedSeats.remove(seatNumber);
            btn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        } else {
            selectedSeats.add(seatNumber);
            btn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        }
        updateSummary();
    }

    private void updateSummary() {
        selectedClassLabel.setText("Class: " + currentClass);
        seatCountLabel.setText("Seats: " + selectedSeats.size());

        if (selectedSeats.isEmpty()) {
            seatsListLabel.setText("Seat Numbers: -");
            confirmBtn.setDisable(true);
        } else {
            List<String> seatList = new ArrayList<>(selectedSeats);
            Collections.sort(seatList);
            seatsListLabel.setText("Seat Numbers: " + String.join(", ", seatList));
            confirmBtn.setDisable(false);
        }

        double pricePerSeat = classPrices.get(currentClass);
        pricePerSeatLabel.setText("Price per Seat: ৳" + pricePerSeat);

        double total = pricePerSeat * selectedSeats.size();
        totalPriceLabel.setText("Total: ৳" + total);
    }

    @FXML
    public void handleConfirmBooking() {
        if (selectedSeats.isEmpty()) {
            showAlert("Error", "Please select at least one seat!");
            return;
        }

        try {
            String userId = FirebaseAuthService.getCurrentUserId();
            User user = FirestoreService.getUser(userId);

            Booking booking = new Booking();
            booking.setBookingId("BK" + System.currentTimeMillis());
            booking.setUserId(userId);
            booking.setUserName(user.getName());
            booking.setTrainId(selectedTrain.getTrainId());
            booking.setTrainName(selectedTrain.getName());
            booking.setFrom(selectedTrain.getFrom());
            booking.setTo(selectedTrain.getTo());
            booking.setSeats(new ArrayList<>(selectedSeats));
            booking.setSeatClass(currentClass);
            booking.setTotalPrice(classPrices.get(currentClass) * selectedSeats.size());
            booking.setDate(travelDate);
            booking.setDepartureTime(selectedTrain.getDepartureTime());

            // Save booking to Firestore
            FirestoreService.saveBooking(booking);

            // Generate PDF
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Ticket");
            fileChooser.setInitialFileName("Ticket_" + booking.getBookingId() + ".pdf");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            File file = fileChooser.showSaveDialog(SceneSwitcher.getPrimaryStage());

            if (file != null) {
                PdfService.generateTicket(booking, file.getAbsolutePath());
                showAlert("Success", "Booking confirmed! Ticket saved successfully.");
                goBack();
            }

        } catch (Exception e) {
            showAlert("Error", "Booking failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void goBack() {
        SceneSwitcher.switchScene("dashboard.fxml", "Railway Management System - Dashboard");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}