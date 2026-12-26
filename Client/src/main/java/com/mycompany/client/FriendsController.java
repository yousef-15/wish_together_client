package com.mycompany.client;

import ClientClasses.ClientConnection;
import ClientClasses.FriendClient;
import Session.ClientSession;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sharedClasses.FriendUser;
import sharedClasses.Response;
import sharedClasses.User;

public class FriendsController implements Initializable {

    @FXML
    private VBox root;
    @FXML
    private TabPane friendTabs;
    @FXML
    private Tab myFriendsTab;
    @FXML
    private Tab requestsTab;
    @FXML
    private Tab findPeopleTab;
    @FXML
    private TextField friendSearchField;
    @FXML
    private TextField peopleSearchField;
    @FXML
    private VBox friendsList;
    @FXML
    private VBox receivedList;
    @FXML
    private VBox sentList;
    @FXML
    private VBox peopleList;
    @FXML
    private Label peopleCountLabel;
    @FXML
    private Label messageLabel;

    private ClientConnection connection;
    private FriendClient client;
    private final ArrayList<User> friends = new ArrayList<>();

    private Consumer<User> onOpenWishlist;
    private Runnable onOpenMessages;

    public void setNavigation(Consumer<User> onOpenWishlist, Runnable onOpenMessages) {
        this.onOpenWishlist = onOpenWishlist;
        this.onOpenMessages = onOpenMessages;
    }

    public void showRequestsTab() {
        friendTabs.getSelectionModel().select(requestsTab);
    }

    public void showFindPeople(String text) {
        friendTabs.getSelectionModel().select(findPeopleTab);
        message(text);
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        connection = ClientSession.getConnection();
        client = new FriendClient(connection);

        friendTabs.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldTab, newTab) -> refresh());
        friendSearchField.textProperty().addListener(
                (obs, oldText, newText) -> showFriends());
        peopleSearchField.setOnAction(event -> refresh());
        peopleSearchField.textProperty().addListener((obs, oldText, newText) -> {
            peopleList.getChildren().clear();
            peopleCountLabel.setText("");
            message("");
        });
        refresh();
    }

    private void message(String text) {
        messageLabel.setText(text);
        messageLabel.setManaged(!text.isEmpty());
        messageLabel.setVisible(!text.isEmpty());
    }

    @FXML
    private void refresh() {
        load("");
    }

    private void load(String feedback) {
        Tab tab = friendTabs.getSelectionModel().getSelectedItem();
        String username = peopleSearchField.getText().trim();

        if (tab == myFriendsTab) {
            friends.clear();
            friendsList.getChildren().clear();
        } else if (tab == requestsTab) {
            receivedList.getChildren().clear();
            sentList.getChildren().clear();
        } else {
            peopleList.getChildren().clear();
            peopleCountLabel.setText("");
            if (username.isEmpty()) {
                message(feedback);
                return;
            }
        }

        if (!ClientSession.isLoggedIn() || connection != ClientSession.getConnection()) {
            message("Please sign in again.");
            return;
        }

        root.setDisable(true);
        message("Loading...");
        if (tab == requestsTab) {

            try {
                client.getReceivedRequests()
                        .thenCombine(
                                client.getSentRequests(),
                                (received, sent) -> new Response[]{received, sent}
                        )
                        .thenAccept(responses -> Platform.runLater(()
                                -> display(tab, responses[0], responses[1], feedback)
                        ))
                        .exceptionally(ex -> {
                            connectionError((Exception) ex);
                            return null;
                        });
            } catch (IOException ex) {
                System.getLogger(FriendsController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            } catch (ClassNotFoundException ex) {
                System.getLogger(FriendsController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }

        } else {

            CompletableFuture<Response> future = null;

            if (tab == myFriendsTab) {
                try {
                    future = client.getFriends();
                } catch (IOException ex) {
                    System.getLogger(FriendsController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                } catch (ClassNotFoundException ex) {
                    System.getLogger(FriendsController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                }
            } else {
                try {
                    future = client.searchUsers(username);
                } catch (IOException ex) {
                    System.getLogger(FriendsController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                } catch (ClassNotFoundException ex) {
                    System.getLogger(FriendsController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                }
            }

            future.thenAccept(result -> Platform.runLater(()
                    -> display(tab, result, null, feedback)
            )).exceptionally(ex -> {
                connectionError((Exception) ex);
                return null;
            });
        }
    }

    private void display(Tab tab, Response result, Response sent, String feedback) {
        root.setDisable(false);
        if (connection != ClientSession.getConnection()) {
            message("Please sign in again.");
            return;
        }

        // A late reply for a tab we already left must not replace the message
        if (tab == friendTabs.getSelectionModel().getSelectedItem()) {
            message(feedback);
        }
        try {
            if (tab == requestsTab && "GET_REQUESTS_SUCCESS".equals(result.getStatus())
                    && "GET_REQUESTS_SUCCESS".equals(sent.getStatus())) {
                showRequests(receivedList, result, true);
                showRequests(sentList, sent, false);
            } else if (tab == myFriendsTab && "GET_FRIENDS_SUCCESS".equals(result.getStatus())) {
                for (Object item : (ArrayList<?>) result.getData()) {
                    friends.add((User) item);
                }
                friends.sort((first, second) -> first.getUsername().compareToIgnoreCase(second.getUsername()));
                showFriends();
            } else if (tab == findPeopleTab && "SEARCH_USERS_SUCCESS".equals(result.getStatus())) {
                for (Object item : (ArrayList<?>) result.getData()) {
                    addUser(peopleList, (User) item, false);
                }
                int count = peopleList.getChildren().size();
                peopleCountLabel.setText(count == 0 ? "No matching users" : "Results: " + count);
            } else {
                message("Could not load this tab. Try Refresh.");
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            message("Could not display this list.");
        }
    }

    private void showFriends() {
        friendsList.getChildren().clear();
        String text = friendSearchField.getText().trim().toLowerCase();
        ArrayList<User> matches = new ArrayList<>();
        ArrayList<User> startsWith = new ArrayList<>();
        ArrayList<User> contains = new ArrayList<>();
        ArrayList<User> partial = new ArrayList<>();

        for (User user : friends) {
            String name = user.getUsername().toLowerCase();
            if (name.equals(text)) {
                matches.add(user);
            } else if (name.startsWith(text)) {
                startsWith.add(user);
            } else if (name.contains(text)) {
                contains.add(user);
            } else if (text.length() >= 3) {
                int index = 0;
                for (int i = 0; i < name.length() && index < text.length(); i++) {
                    if (name.charAt(i) == text.charAt(index)) {
                        index++;
                    }
                }
                if (index == text.length()) {
                    partial.add(user);
                }
            }
        }

        matches.addAll(startsWith);
        matches.addAll(contains);
        matches.addAll(partial);
        try {
            for (User user : matches) {
                addUser(friendsList, user, true);
            }
            if (friendsList.getChildren().isEmpty()) {
                friendsList.getChildren().add(new Label(
                        text.isEmpty() ? "No friends yet." : "No matching friends."));
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            message("Could not display your friends.");
        }
    }

    private void showAvatar(FXMLLoader loader, String username, byte[] picture) {
        ImageView avatar = (ImageView) loader.getNamespace().get("avatarImage");
        double size = avatar.getFitWidth();
        if (picture != null) {
            Image image = new Image(new ByteArrayInputStream(picture), size, size, false, true);
            if (!image.isError()) {
                avatar.setImage(image);
                return;
            }
        }

        Label initials = new Label(username.substring(0, Math.min(2, username.length())).toUpperCase());
        initials.getStyleClass().add("h2");
        StackPane fallback = new StackPane(initials);
        fallback.getStylesheets().add(getClass().getResource("Styles/Profile.css").toExternalForm());
        fallback.getStyleClass().add("avatar");
        fallback.setStyle("-fx-min-width:" + size + "; -fx-max-width:" + size
                + "; -fx-min-height:" + size + "; -fx-max-height:" + size + ";");
        HBox row = (HBox) avatar.getParent();
        row.getChildren().set(row.getChildren().indexOf(avatar), fallback);
    }

    private void addUser(VBox list, User user, boolean friend) throws IOException {
        String file = friend ? "FriendCard.fxml" : "PersonCard.fxml";
        FXMLLoader loader = new FXMLLoader(getClass().getResource("fxml/" + file));
        Parent card = loader.load();
        Label name = (Label) loader.getNamespace().get("nameLabel");
        name.setText(user.getUsername());
        byte[] picture = user instanceof FriendUser ? ((FriendUser) user).getPicture() : null;
        showAvatar(loader, user.getUsername(), picture);

        if (friend) {
            Button remove = (Button) loader.getNamespace().get("removeButton");
            remove.setOnAction(event -> confirmRemove(user));
            Button wishlist = (Button) loader.getNamespace().get("wishlistButton");
            wishlist.setOnAction(event -> onOpenWishlist.accept(user));
            Button chat = (Button) loader.getNamespace().get("chatButton");
            chat.setOnAction(event -> onOpenMessages.run());
        } else {
            Button send = (Button) loader.getNamespace().get("sendFriendRequest");
            send.setOnAction(event -> change("send", user.getUserId()));
        }
        list.getChildren().add(card);
    }

    private void showRequests(VBox list, Response response, boolean received) throws IOException {
        for (Object item : (ArrayList<?>) response.getData()) {
            HashMap<?, ?> request = (HashMap<?, ?>) item;
            int id = (Integer) request.get("requestId");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("fxml/RequestRow.fxml"));
            Parent row = loader.load();
            Label name = (Label) loader.getNamespace().get("nameLabel");
            name.setText((String) request.get("username"));
            showAvatar(loader, name.getText(), (byte[]) request.get("picture"));
            Button accept = (Button) loader.getNamespace().get("acceptButton");
            Button decline = (Button) loader.getNamespace().get("declineButton");

            if (received) {
                accept.setOnAction(event -> change("accept", id));
                decline.setOnAction(event -> change("decline", id));
            } else {
                accept.setVisible(false);
                accept.setManaged(false);
                decline.setText("Cancel");
                decline.setOnAction(event -> change("cancel", id));
            }
            list.getChildren().add(row);
        }
        if (list.getChildren().isEmpty()) {
            list.getChildren().add(new Label("No pending requests."));
        }
    }

    private void confirmRemove(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("fxml/ConfirmDialog.fxml"));
            Parent pane = loader.load();
            Stage dialog = new Stage();
            dialog.initOwner(root.getScene().getWindow());
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setTitle("Remove friend");
            Scene scene = new Scene(pane);
            scene.getStylesheets().addAll(root.getScene().getStylesheets());
            dialog.setScene(scene);

            Label title = (Label) loader.getNamespace().get("titleLabel");
            Label body = (Label) loader.getNamespace().get("messageLabel");
            Button cancel = (Button) loader.getNamespace().get("cancelButton");
            Button confirm = (Button) loader.getNamespace().get("confirmButton");
            title.setText("Remove friend?");
            body.setText("Remove " + user.getUsername() + " from your friends?");
            cancel.setOnAction(event -> dialog.close());
            confirm.setText("Remove friend");
            confirm.setOnAction(event -> {
                dialog.close();
                change("remove", user.getUserId());
            });
            dialog.show();
        } catch (IOException ex) {
            ex.printStackTrace();
            message("Could not open the confirmation dialog.");
        }
    }

    private void change(String action, int id) {
        try {
            if (connection != ClientSession.getConnection() || !ClientSession.isLoggedIn()) {
                message("Please sign in again.");
                return;
            }
            root.setDisable(true);
            message("Saving...");
            CompletableFuture<Response> future;

            switch (action) {
                case "send":
                    future = client.sendFriendRequest(id);
                    break;
                case "accept":
                    future = client.acceptFriendRequest(id);
                    break;
                case "decline":
                    future = client.declineFriendRequest(id);
                    break;
                case "cancel":
                    future = client.cancelFriendRequest(id);
                    break;
                case "remove":
                    future = client.removeFriend(id);
                    break;
                default:
                    root.setDisable(false);
                    return;
            }

            future.thenAccept(result -> Platform.runLater(() -> {
                root.setDisable(false);
                load(feedback(result.getStatus()));
            })).exceptionally(ex -> {
                connectionError((Exception) ex);
                return null;
            });
        } catch (IOException ex) {
            System.getLogger(FriendsController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        } catch (ClassNotFoundException ex) {
            System.getLogger(FriendsController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    private String feedback(String status) {
        switch (status) {
            case "FRIEND_REQUEST_SENT":
                return "Friend request sent.";
            case "FRIEND_REQUEST_ACCEPTED":
                return "Friend request accepted.";
            case "FRIEND_REQUEST_DECLINED":
                return "Friend request declined.";
            case "FRIEND_REQUEST_CANCELLED":
                return "Friend request cancelled.";
            case "FRIEND_REMOVED":
                return "Friend removed.";
            case "INCOMING_FRIEND_REQUEST":
                return "Check your received requests.";
            case "FRIEND_REQUEST_PENDING":
                return "Request already sent.";
            case "ALREADY_FRIENDS":
                return "You are already friends.";
            case "REQUEST_UNAVAILABLE":
                return "This request is no longer pending.";
            case "NOT_FRIENDS":
                return "This friendship has already ended.";
            default:
                return "Could not complete this action. Check the updated list.";
        }
    }

    private void connectionError(Exception ex) {
        ex.printStackTrace();
        Platform.runLater(() -> {
            root.setDisable(false);
            message("Connection error. Refresh to check the latest changes.");
        });
    }
}
