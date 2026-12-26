package ClientClasses;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import sharedClasses.Request;
import sharedClasses.Response;

public class FriendClient {

    private final ClientConnection connection;

    public FriendClient(ClientConnection connection) {
        this.connection = connection;
    }

    private CompletableFuture<Response> send(String type, Object data) {

        if (connection == null || !connection.isConnected()) {
            return CompletableFuture.failedFuture(
                    new IllegalStateException("No active server connection")
            );
        }

        return connection.sendRequest(type, data);
    }

    public CompletableFuture<Response> searchUsers(String username) throws IOException, ClassNotFoundException {
        return send("SearchUsers", username);
    }

    public CompletableFuture<Response> sendFriendRequest(int receiverId) throws IOException, ClassNotFoundException {
        return send("SendFriendRequest", receiverId);
    }

    public CompletableFuture<Response> getFriends() throws IOException, ClassNotFoundException {
        return send("GetFriends", null);
    }

    public CompletableFuture<Response> getReceivedRequests() throws IOException, ClassNotFoundException {
        return send("GetReceivedRequests", null);
    }

    public CompletableFuture<Response> getSentRequests() throws IOException, ClassNotFoundException {
        return send("GetSentRequests", null);
    }

    public CompletableFuture<Response> acceptFriendRequest(int requestId) throws IOException, ClassNotFoundException {
        return send("AcceptFriendRequest", requestId);
    }

    public CompletableFuture<Response> declineFriendRequest(int requestId) throws IOException, ClassNotFoundException {
        return send("DeclineFriendRequest", requestId);
    }

    public CompletableFuture<Response> cancelFriendRequest(int requestId) throws IOException, ClassNotFoundException {
        return send("CancelFriendRequest", requestId);
    }

    public CompletableFuture<Response> removeFriend(int friendId) throws IOException, ClassNotFoundException {
        return send("RemoveFriend", friendId);
    }

    public CompletableFuture<Response> getFriendNotifications() throws IOException, ClassNotFoundException {
        return send("GetFriendNotifications", null);
    }

    public CompletableFuture<Response> getUnreadFriendCount() throws IOException, ClassNotFoundException {
        return send("GetUnreadFriendCount", null);
    }

    public CompletableFuture<Response> markAllFriendNotificationsRead() throws IOException, ClassNotFoundException {
        return send("MarkAllFriendNotificationsRead", null);
    }

    public CompletableFuture<Response> openFriendNotification(int notificationId) throws IOException, ClassNotFoundException {
        return send("OpenFriendNotification", notificationId);
    }
}
