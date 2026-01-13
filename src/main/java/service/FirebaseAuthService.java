package service;

import config.FirebaseConfig;
import org.json.JSONObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class FirebaseAuthService {

    private static String currentUserId;
    private static String currentUserEmail;

    // Register new user
    public static String register(String email, String password) throws Exception {
        JSONObject json = new JSONObject();
        json.put("email", email);
        json.put("password", password);
        json.put("returnSecureToken", true);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(FirebaseConfig.AUTH_URL + "signUp?key=" + FirebaseConfig.API_KEY))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JSONObject responseJson = new JSONObject(response.body());
            return responseJson.getString("localId");
        } else {
            JSONObject errorJson = new JSONObject(response.body());
            throw new Exception(errorJson.getJSONObject("error").getString("message"));
        }
    }

    // Login user
    public static String login(String email, String password) throws Exception {
        JSONObject json = new JSONObject();
        json.put("email", email);
        json.put("password", password);
        json.put("returnSecureToken", true);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(FirebaseConfig.AUTH_URL + "signInWithPassword?key=" + FirebaseConfig.API_KEY))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JSONObject responseJson = new JSONObject(response.body());
            currentUserId = responseJson.getString("localId");
            currentUserEmail = email;
            return currentUserId;
        } else {
            JSONObject errorJson = new JSONObject(response.body());
            throw new Exception(errorJson.getJSONObject("error").getString("message"));
        }
    }

    public static String getCurrentUserId() {
        return currentUserId;
    }

    public static String getCurrentUserEmail() {
        return currentUserEmail;
    }

    public static void logout() {
        currentUserId = null;
        currentUserEmail = null;
    }
}