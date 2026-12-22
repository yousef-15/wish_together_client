package Session;

import ClientClasses.ClientConnection;
import sharedClasses.User;
import java.io.IOException;

public class ClientSession {

    private static ClientConnection connection;
    private static User currentUser;

    // Start a session after successful login
    public static void startSession(User user, ClientConnection clientConnection) {
        currentUser = user;
        connection = clientConnection;
    }

    // Get the logged-in user
    public static User getCurrentUser() {
        return currentUser;
    }

    // Get the existing server connection
    public static ClientConnection getConnection() {
        return connection;
    }

    // Check whether a user is logged in
    public static boolean isLoggedIn() {
        return currentUser != null && connection != null
                && connection.isConnected();
    }

    // End the session
    public static void logout() {
        if (connection != null) {
            try {
                connection.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }

        connection = null;
        currentUser = null;
    }
}