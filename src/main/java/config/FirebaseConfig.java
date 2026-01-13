package config;

public class FirebaseConfig {

    // Replace with your Firebase project credentials
    public static final String API_KEY = "AIzaSyCSrQc5YdNyVhDJFqNOkPpXYrguWw06W70";
    public static final String PROJECT_ID = "railway-management-syste-fd472";
    public static final String AUTH_URL = "https://identitytoolkit.googleapis.com/v1/accounts:";
    public static final String FIRESTORE_URL = "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID + "/databases/(default)/documents/";
    public static final String STORAGE_BUCKET = "YOUR_PROJECT_ID.appspot.com";

    // Admin credentials (stored in Firestore for security)
    public static final String ADMIN_COLLECTION = "admin";
}