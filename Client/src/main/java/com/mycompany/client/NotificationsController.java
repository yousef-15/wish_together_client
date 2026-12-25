package com.mycompany.client;

import ClientClasses.ClientConnection;
import Session.ClientSession;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import sharedClasses.Request;
import sharedClasses.Response;
import sharedClasses.User;

public class NotificationsController {

    @FXML private VBox root;
    @FXML private Label subtitleLabel;
    @FXML private Button markAllButton;
    @FXML private VBox activityList;

    private Consumer<Integer> onOwnGift;
    private BiConsumer<User, Integer> onContribution;
    private Consumer<HashMap<?, ?>> onCelebrate;
    private Runnable onRequests;
    private Runnable onFriends;
    private Runnable onChanged;

    public void setNavigation(Consumer<Integer> onOwnGift,
            BiConsumer<User, Integer> onContribution,
            Consumer<HashMap<?, ?>> onCelebrate,
            Runnable onRequests, Runnable onFriends, Runnable onChanged) {
        this.onOwnGift = onOwnGift;
        this.onContribution = onContribution;
        this.onCelebrate = onCelebrate;
        this.onRequests = onRequests;
        this.onFriends = onFriends;
        this.onChanged = onChanged;
    }

    @FXML
    private void initialize() {
        markAllButton.setOnAction(e -> send("MarkAllFriendNotificationsRead", null, response -> {
            load();
            onChanged.run();
        }));
        load();
    }

    private void load() {
        subtitleLabel.setText("Loading...");
        send("GetFriendNotifications", null, this::display);
    }

    private void display(Response response) {
        if (!"GET_FRIEND_NOTIFICATIONS_SUCCESS".equals(response.getStatus())) {
            subtitleLabel.setText("Could not load your notifications.");
            return;
        }
        activityList.getChildren().clear();
        int unread = 0;

        for (Object entry : (ArrayList<?>) response.getData()) {
            HashMap<?, ?> n = (HashMap<?, ?>) entry;
            Label text = new Label((String) n.get("content"));
            text.setWrapText(true);
            Label date = new Label(n.get("createdAt") == null ? ""
                    : new SimpleDateFormat("MMM d, h:mm a").format((Date) n.get("createdAt")));
            date.getStyleClass().add("muted");

            VBox row = new VBox(4, text, date);
            row.getStyleClass().add("row");
            row.setCursor(Cursor.HAND);
            if (!(Boolean) n.get("isRead")) {
                unread++;
                text.getStyleClass().add("bold");
                row.getStyleClass().add("unread");
            }
            row.setOnMouseClicked(e -> open((Integer) n.get("notificationId"),
                    (String) n.get("type")));
            activityList.getChildren().add(row);
        }

        if (activityList.getChildren().isEmpty()) {
            activityList.getChildren().add(new Label("No notifications yet."));
        }
        subtitleLabel.setText(unread + " unread");
    }

    private void open(int id, String type) {
        String request = type.startsWith("friend_")
                ? "OpenFriendNotification" : "OpenGiftNotification";
        root.setDisable(true);
        send(request, id, this::navigate);
    }

    private void navigate(Response response) {
        root.setDisable(false);
        onChanged.run();

        switch (response.getStatus()) {
            case "OPEN_FRIEND_REQUESTS":
                onRequests.run();
                break;
            case "OPEN_MY_FRIENDS":
                onFriends.run();
                break;
            case "OPEN_GIFT_NOTIFICATION":
                HashMap<?, ?> data = (HashMap<?, ?>) response.getData();
                int itemId = (Integer) data.get("itemId");
                String type = (String) data.get("type");
                if ("gift_completed".equals(type)) {
                    onCelebrate.accept(data);
                } else if ("contribution_received".equals(type)) {
                    onOwnGift.accept(itemId);
                } else {
                    onContribution.accept(new User((Integer) data.get("ownerId"),
                            (String) data.get("ownerName"), null, null), itemId);
                }
                break;
            default:
                subtitleLabel.setText("This notification is no longer available.");
        }
    }

    private void send(String type, Object data, Consumer<Response> then) {
        ClientConnection connection = ClientSession.getConnection();
        new Thread(() -> {
            try {
                Response response = connection.sendRequest(new Request(type, data));
                Platform.runLater(() -> {
                    // Ignore late replies if the user already left this page
                    if (root.getScene() != null) {
                        then.accept(response);
                    }
                });
            } catch (IOException | ClassNotFoundException ex) {
                ex.printStackTrace();
                Platform.runLater(() -> {
                    root.setDisable(false);
                    subtitleLabel.setText("Could not connect to the server.");
                });
            }
        }).start();
    }
}
