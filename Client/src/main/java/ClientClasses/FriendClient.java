package ClientClasses;

import java.io.IOException;
import sharedClasses.Request;
import sharedClasses.Response;

public class FriendClient {

    private final ClientConnection connection;

    public FriendClient(ClientConnection connection) {
        this.connection = connection;
    }

    private Response send(String type, Object data) throws IOException, ClassNotFoundException {
        if (connection == null || !connection.isConnected()) {
            throw new IOException("No active server connection");
        }

        return connection.sendRequest(new Request(type, data));
    }

    public Response searchUsers(String username) throws IOException, ClassNotFoundException {
        return send("SearchUsers", username);
    }

    public Response sendFriendRequest(int receiverId) throws IOException, ClassNotFoundException {
        return send("SendFriendRequest", receiverId);
    }

    public Response getFriends() throws IOException, ClassNotFoundException {
        return send("GetFriends", null);
    }

    public Response getReceivedRequests() throws IOException, ClassNotFoundException {
        return send("GetReceivedRequests", null);
    }

    public Response getSentRequests() throws IOException, ClassNotFoundException {
        return send("GetSentRequests", null);
    }

    public Response acceptFriendRequest(int requestId) throws IOException, ClassNotFoundException {
        return send("AcceptFriendRequest", requestId);
    }

    public Response declineFriendRequest(int requestId) throws IOException, ClassNotFoundException {
        return send("DeclineFriendRequest", requestId);
    }

    public Response cancelFriendRequest(int requestId) throws IOException, ClassNotFoundException {
        return send("CancelFriendRequest", requestId);
    }

    public Response removeFriend(int friendId) throws IOException, ClassNotFoundException {
        return send("RemoveFriend", friendId);
    }

    public Response getFriendNotifications() throws IOException, ClassNotFoundException {
        return send("GetFriendNotifications", null);
    }

    public Response getUnreadFriendCount() throws IOException, ClassNotFoundException {
        return send("GetUnreadFriendCount", null);
    }

    public Response markAllFriendNotificationsRead() throws IOException, ClassNotFoundException {
        return send("MarkAllFriendNotificationsRead", null);
    }

    public Response openFriendNotification(int notificationId) throws IOException, ClassNotFoundException {
        return send("OpenFriendNotification", notificationId);
    }
}
