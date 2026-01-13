package service;

import config.FirebaseConfig;
import model.User;
import model.Train;
import model.Booking;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class FirestoreService {

    // Save user to Firestore
    public static void saveUser(User user) throws Exception {
        JSONObject fields = new JSONObject();
        fields.put("name", createStringValue(user.getName()));
        fields.put("email", createStringValue(user.getEmail()));
        fields.put("mobile", createStringValue(user.getMobile()));
        fields.put("nid", createStringValue(user.getNid()));

        JSONObject document = new JSONObject();
        document.put("fields", fields);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(FirebaseConfig.FIRESTORE_URL + "users/" + user.getUserId()))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(document.toString()))
                .build();

        client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    // Get user by ID
    public static User getUser(String userId) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(FirebaseConfig.FIRESTORE_URL + "users/" + userId))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JSONObject doc = new JSONObject(response.body());
            JSONObject fields = doc.getJSONObject("fields");

            User user = new User();
            user.setUserId(userId);
            user.setName(getStringValue(fields, "name"));
            user.setEmail(getStringValue(fields, "email"));
            user.setMobile(getStringValue(fields, "mobile"));
            user.setNid(getStringValue(fields, "nid"));
            return user;
        }
        return null;
    }

    // Save train
    public static void saveTrain(Train train) throws Exception {
        JSONObject fields = new JSONObject();
        fields.put("name", createStringValue(train.getName()));
        fields.put("from", createStringValue(train.getFrom()));
        fields.put("to", createStringValue(train.getTo()));
        fields.put("departureTime", createStringValue(train.getDepartureTime()));

        JSONObject document = new JSONObject();
        document.put("fields", fields);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(FirebaseConfig.FIRESTORE_URL + "trains/" + train.getTrainId()))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(document.toString()))
                .build();

        client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    // Get all trains
    public static List<Train> getAllTrains() throws Exception {
        List<Train> trains = new ArrayList<>();

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(FirebaseConfig.FIRESTORE_URL + "trains"))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JSONObject result = new JSONObject(response.body());
            if (result.has("documents")) {
                JSONArray docs = result.getJSONArray("documents");
                for (int i = 0; i < docs.length(); i++) {
                    JSONObject doc = docs.getJSONObject(i);
                    String name = doc.getString("name");
                    String trainId = name.substring(name.lastIndexOf("/") + 1);

                    JSONObject fields = doc.getJSONObject("fields");
                    Train train = new Train();
                    train.setTrainId(trainId);
                    train.setName(getStringValue(fields, "name"));
                    train.setFrom(getStringValue(fields, "from"));
                    train.setTo(getStringValue(fields, "to"));
                    train.setDepartureTime(getStringValue(fields, "departureTime"));
                    trains.add(train);
                }
            }
        }
        return trains;
    }

    // Delete train
    public static void deleteTrain(String trainId) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(FirebaseConfig.FIRESTORE_URL + "trains/" + trainId))
                .DELETE()
                .build();

        client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    // Save booking
    public static void saveBooking(Booking booking) throws Exception {
        JSONObject fields = new JSONObject();
        fields.put("userId", createStringValue(booking.getUserId()));
        fields.put("userName", createStringValue(booking.getUserName()));
        fields.put("trainId", createStringValue(booking.getTrainId()));
        fields.put("trainName", createStringValue(booking.getTrainName()));
        fields.put("from", createStringValue(booking.getFrom()));
        fields.put("to", createStringValue(booking.getTo()));
        fields.put("seats", createArrayValue(booking.getSeats()));
        fields.put("seatClass", createStringValue(booking.getSeatClass()));
        fields.put("totalPrice", createDoubleValue(booking.getTotalPrice()));
        fields.put("date", createStringValue(booking.getDate()));
        fields.put("departureTime", createStringValue(booking.getDepartureTime()));

        JSONObject document = new JSONObject();
        document.put("fields", fields);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(FirebaseConfig.FIRESTORE_URL + "bookings/" + booking.getBookingId()))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(document.toString()))
                .build();

        client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    // Get bookings for a train on a specific date
    public static List<String> getBookedSeats(String trainId, String date, String seatClass) throws Exception {
        List<String> bookedSeats = new ArrayList<>();

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(FirebaseConfig.FIRESTORE_URL + "bookings"))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JSONObject result = new JSONObject(response.body());
            if (result.has("documents")) {
                JSONArray docs = result.getJSONArray("documents");
                for (int i = 0; i < docs.length(); i++) {
                    JSONObject doc = docs.getJSONObject(i);
                    JSONObject fields = doc.getJSONObject("fields");

                    String docTrainId = getStringValue(fields, "trainId");
                    String docDate = getStringValue(fields, "date");
                    String docClass = getStringValue(fields, "seatClass");

                    if (docTrainId.equals(trainId) && docDate.equals(date) && docClass.equals(seatClass)) {
                        JSONObject arrayValue = fields
                                .getJSONObject("seats")
                                .getJSONObject("arrayValue");

                        if (!arrayValue.has("values")) {
                            continue; // no seats booked yet
                        }

                        JSONArray seatsArray = arrayValue.getJSONArray("values");

                        for (int j = 0; j < seatsArray.length(); j++) {
                            bookedSeats.add(seatsArray.getJSONObject(j).getString("stringValue"));
                        }
                    }
                }
            }
        }
        return bookedSeats;
    }

    // Get all booked seats for a train (all dates) - for admin view
    public static List<String> getAllBookedSeats(String trainId, String seatClass) throws Exception {
        List<String> bookedSeats = new ArrayList<>();

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(FirebaseConfig.FIRESTORE_URL + "bookings"))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JSONObject result = new JSONObject(response.body());
            if (result.has("documents")) {
                JSONArray docs = result.getJSONArray("documents");
                for (int i = 0; i < docs.length(); i++) {
                    JSONObject doc = docs.getJSONObject(i);
                    JSONObject fields = doc.getJSONObject("fields");

                    String docTrainId = getStringValue(fields, "trainId");
                    String docClass = getStringValue(fields, "seatClass");

                    // Match trainId and seatClass only (ignore date for admin view)
                    if (docTrainId.equals(trainId) && docClass.equals(seatClass)) {
                        JSONObject arrayValue = fields
                                .getJSONObject("seats")
                                .getJSONObject("arrayValue");

                        if (!arrayValue.has("values")) {
                            continue; // no seats booked yet
                        }

                        JSONArray seatsArray = arrayValue.getJSONArray("values");

                        for (int j = 0; j < seatsArray.length(); j++) {
                            String seat = seatsArray.getJSONObject(j).getString("stringValue");
                            // Avoid duplicates if same seat is booked for multiple dates
                            if (!bookedSeats.contains(seat)) {
                                bookedSeats.add(seat);
                            }
                        }
                    }
                }
            }
        }
        return bookedSeats;
    }

    // Helper methods
    private static JSONObject createStringValue(String value) {
        JSONObject obj = new JSONObject();
        obj.put("stringValue", value);
        return obj;
    }

    private static JSONObject createDoubleValue(double value) {
        JSONObject obj = new JSONObject();
        obj.put("doubleValue", value);
        return obj;
    }

    private static JSONObject createArrayValue(List<String> values) {
        JSONObject obj = new JSONObject();
        JSONArray array = new JSONArray();
        for (String value : values) {
            JSONObject item = new JSONObject();
            item.put("stringValue", value);
            array.put(item);
        }
        JSONObject arrayValue = new JSONObject();
        arrayValue.put("values", array);
        obj.put("arrayValue", arrayValue);
        return obj;
    }

    private static String getStringValue(JSONObject fields, String key) {
        if (fields.has(key)) {
            return fields.getJSONObject(key).getString("stringValue");
        }
        return "";
    }
}