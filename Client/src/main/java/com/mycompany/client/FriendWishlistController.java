package com.mycompany.client;

import ClientClasses.ClientConnection;
import Session.ClientSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Vector;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import sharedClasses.Request;
import sharedClasses.Response;
import sharedClasses.User;
import sharedClasses.WishlistItem;

public class FriendWishlistController {

    @FXML
    private Button backButton;
    @FXML
    private ImageView friendAvatar;
    @FXML
    private Label friendNameLabel;
    @FXML
    private Label friendStatusLabel;
    @FXML
    private Button messageButton;
    @FXML
    private FlowPane wishlistPane;

    public void show(User friend, Runnable onBack, Runnable onMessage,
            Consumer<WishlistItem> onContribute) {
        backButton.setOnAction(e -> onBack.run());
        messageButton.setOnAction(e -> onMessage.run());
        friendNameLabel.setText(friend.getUsername() + "'s wishlist");
        friendStatusLabel.setText("Loading...");
        Avatar.show(friendAvatar, null, friend.getUsername());

        ClientConnection connection = ClientSession.getConnection();
        connection.sendRequest("GetFriendWishlist", friend.getUserId())
                .thenAccept(response -> Platform.runLater(()
                        -> display(friend, response, onContribute)
                ))
                .exceptionally(ex -> {
                    ex.printStackTrace();

                    Platform.runLater(()
                            -> friendStatusLabel.setText("Could not connect to the server.")
                    );

                    return null;
                });
    }

    @SuppressWarnings("unchecked")
    private void display(User friend, Response response, Consumer<WishlistItem> onContribute) {
        if (!"SUCCESS".equals(response.getStatus())) {
            friendStatusLabel.setText("NOT_FRIENDS".equals(response.getStatus())
                    ? "You are no longer friends." : "Could not load this wishlist.");
            return;
        }
        HashMap<String, Object> data = (HashMap<String, Object>) response.getData();
        Vector<WishlistItem> items = (Vector<WishlistItem>) data.get("items");
        Avatar.show(friendAvatar, (byte[]) data.get("picture"), friend.getUsername());
        friendStatusLabel.setText(items.isEmpty() ? "No wishes yet"
                : items.size() + (items.size() == 1 ? " wish" : " wishes"));

        for (WishlistItem item : items) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "fxml/FriendWishlistProductCard.fxml"));
                Parent card = loader.load();
                FriendWishlistProductCardController controller = loader.getController();
                controller.setItem(item, friend.getUsername(), () -> onContribute.accept(item));
                wishlistPane.getChildren().add(card);
            } catch (IOException ex) {
                ex.printStackTrace();
                friendStatusLabel.setText("Could not display this wishlist.");
            }
        }
    }
}
